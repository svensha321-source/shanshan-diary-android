package com.shanshan.diary.storage

import android.content.Context
import android.net.Uri
import com.shanshan.diary.data.ProfileEntity
import com.shanshan.diary.data.RecordEntity
import com.shanshan.diary.data.ShanshanDao
import com.shanshan.diary.data.SupplementEntity
import com.shanshan.diary.data.SupplementLogEntity
import com.shanshan.diary.data.doseTimes
import com.shanshan.diary.data.toDoseTimesJson
import com.shanshan.diary.data.DoseTime
import com.shanshan.diary.data.toStringList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.util.UUID
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

data class ImportPreview(
    val records: Int,
    val supplements: Int,
    val photos: Int,
    val exportedAt: String,
    internal val parsed: ParsedBackup,
)

data class ParsedBackup(
    val profile: ProfileEntity?,
    val records: List<RecordEntity>,
    val supplements: List<SupplementEntity>,
    val logs: List<SupplementLogEntity>,
    val extractedDir: File,
)

class BackupManager(
    private val context: Context,
    private val dao: ShanshanDao,
) {
    suspend fun exportTo(uri: Uri) = withContext(Dispatchers.IO) {
        val profile = dao.getProfile()
        val records = dao.getAllRecords()
        val supplements = dao.getAllSupplements()
        val logs = dao.getAllLogs()
        val photoNames = linkedMapOf<String, String>()

        records.flatMap { it.photoPathsJson.toStringList() }.forEach { path ->
            val file = File(path)
            if (file.exists()) photoNames[path] = "${UUID.randomUUID()}_${file.name}"
        }

        val root = JSONObject()
            .put("schemaVersion", 2)
            .put("app", "珊珊日记")
            .put("exportedAt", Instant.now().toString())
            .put("profile", profile?.toJson() ?: JSONObject.NULL)
            .put("records", JSONArray().apply {
                records.forEach { record ->
                    put(record.toJson(photoNames))
                }
            })
            .put("supplements", JSONArray().apply {
                supplements.forEach { put(it.toJson()) }
            })
            .put("supplementLogs", JSONArray().apply {
                logs.forEach { put(it.toJson()) }
            })

        context.contentResolver.openOutputStream(uri, "w").use { output ->
            requireNotNull(output) { "无法创建导出文件" }
            ZipOutputStream(output.buffered()).use { zip ->
                zip.putNextEntry(ZipEntry("data.json"))
                zip.write(root.toString(2).toByteArray())
                zip.closeEntry()
                photoNames.forEach { (path, name) ->
                    zip.putNextEntry(ZipEntry("photos/$name"))
                    File(path).inputStream().use { it.copyTo(zip) }
                    zip.closeEntry()
                }
            }
        }
    }

    suspend fun preview(uri: Uri): ImportPreview = withContext(Dispatchers.IO) {
        val temp = File(context.cacheDir, "import/${UUID.randomUUID()}").apply { mkdirs() }
        context.contentResolver.openInputStream(uri).use { input ->
            requireNotNull(input) { "无法读取备份文件" }
            ZipInputStream(input.buffered()).use { zip ->
                var entry = zip.nextEntry
                while (entry != null) {
                    val target = File(temp, entry.name)
                    require(target.canonicalPath.startsWith(temp.canonicalPath + File.separator)) {
                        "备份文件包含非法路径"
                    }
                    if (entry.isDirectory) {
                        target.mkdirs()
                    } else {
                        target.parentFile?.mkdirs()
                        target.outputStream().use { zip.copyTo(it) }
                    }
                    zip.closeEntry()
                    entry = zip.nextEntry
                }
            }
        }

        val dataFile = File(temp, "data.json")
        require(dataFile.exists()) { "不是有效的珊珊日记备份" }
        val json = JSONObject(dataFile.readText())
        val schemaVersion = json.optInt("schemaVersion")
        require(schemaVersion in 1..2) { "不支持此备份版本" }

        val profile = json.optJSONObject("profile")?.toProfile()
        val recordsArray = json.getJSONArray("records")
        val records = List(recordsArray.length()) { recordsArray.getJSONObject(it).toRecord(temp) }
        val supplementsArray = json.getJSONArray("supplements")
        val supplements = List(supplementsArray.length()) { supplementsArray.getJSONObject(it).toSupplement() }
        val logsArray = json.optJSONArray("supplementLogs") ?: JSONArray()
        val logs = List(logsArray.length()) { logsArray.getJSONObject(it).toLog() }
        val normalizedSupplements = if (schemaVersion == 1) {
            supplements.map { supplement ->
                val firstLogDay = logs
                    .filter { it.supplementId == supplement.id }
                    .minOfOrNull { it.epochDay }
                supplement.copy(
                    createdEpochDay = firstLogDay ?: LocalDate.now().toEpochDay(),
                )
            }
        } else {
            supplements
        }
        val parsed = ParsedBackup(profile, records, normalizedSupplements, logs, temp)
        ImportPreview(
            records = records.size,
            supplements = normalizedSupplements.size,
            photos = records.sumOf { it.photoPathsJson.toStringList().size },
            exportedAt = json.optString("exportedAt", "未知时间"),
            parsed = parsed,
        )
    }

    suspend fun import(preview: ImportPreview, overwrite: Boolean) = withContext(Dispatchers.IO) {
        val parsed = preview.parsed
        val photoDir = File(context.filesDir, "photos").apply { mkdirs() }

        if (overwrite) {
            photoDir.listFiles()?.forEach { it.delete() }
        }

        fun movePhotos(record: RecordEntity): RecordEntity {
            val moved = record.photoPathsJson.toStringList().mapNotNull { cachedPath ->
                val source = File(cachedPath)
                if (!source.exists()) return@mapNotNull null
                val destination = File(photoDir, "${UUID.randomUUID()}_${source.name}")
                source.copyTo(destination)
                destination.absolutePath
            }
            return record.copy(photoPathsJson = JSONArray(moved).toString())
        }

        if (overwrite) {
            dao.replaceAll(
                profile = parsed.profile,
                records = parsed.records.map(::movePhotos),
                supplements = parsed.supplements,
                logs = parsed.logs,
            )
        } else {
            parsed.profile?.let { if (dao.getProfile() == null) dao.saveProfile(it) }
            parsed.records.forEach { dao.saveRecord(movePhotos(it).copy(id = 0)) }
            val supplementIdMap = mutableMapOf<Long, Long>()
            parsed.supplements.forEach {
                supplementIdMap[it.id] = dao.saveSupplement(it.copy(id = 0))
            }
            parsed.logs.forEach { log ->
                supplementIdMap[log.supplementId]?.let { newId ->
                    dao.saveLog(log.copy(id = 0, supplementId = newId))
                }
            }
        }
        parsed.extractedDir.deleteRecursively()
    }

    private fun ProfileEntity.toJson() = JSONObject()
        .put("motherName", motherName)
        .put("babyName", babyName)
        .put("dueDateEpochDay", dueDateEpochDay)
        .put("lastPeriodEpochDay", lastPeriodEpochDay ?: JSONObject.NULL)
        .put("setupMode", setupMode)

    private fun RecordEntity.toJson(photoNames: Map<String, String>) = JSONObject()
        .put("id", id)
        .put("type", type)
        .put("timestamp", timestamp)
        .put("title", title)
        .put("content", content)
        .put("value", value ?: JSONObject.NULL)
        .put("unit", unit ?: JSONObject.NULL)
        .put("photos", JSONArray(photoPathsJson.toStringList().mapNotNull(photoNames::get)))
        .put("tags", JSONArray(tagsJson.toStringList()))
        .put("createdAt", createdAt)
        .put("updatedAt", updatedAt)

    private fun SupplementEntity.toJson() = JSONObject()
        .put("id", id)
        .put("name", name)
        .put("hour", hour)
        .put("minute", minute)
        .put("cycle", cycle)
        .put("note", note)
        .put("enabled", enabled)
        .put("icon", icon)
        .put("times", JSONArray(doseTimes().map { it.label }))
        .put("createdEpochDay", createdEpochDay)

    private fun SupplementLogEntity.toJson() = JSONObject()
        .put("id", id)
        .put("supplementId", supplementId)
        .put("epochDay", epochDay)
        .put("doseIndex", doseIndex)
        .put("completed", completed)
        .put("completedAt", completedAt ?: JSONObject.NULL)

    private fun JSONObject.toProfile() = ProfileEntity(
        motherName = optString("motherName", "准妈妈"),
        babyName = optString("babyName", "宝宝"),
        dueDateEpochDay = getLong("dueDateEpochDay"),
        lastPeriodEpochDay = if (isNull("lastPeriodEpochDay")) null else getLong("lastPeriodEpochDay"),
        setupMode = optString("setupMode", "due_date"),
    )

    private fun JSONObject.toRecord(temp: File): RecordEntity {
        val photoArray = optJSONArray("photos") ?: JSONArray()
        val cached = List(photoArray.length()) { index ->
            File(temp, "photos/${photoArray.getString(index)}").absolutePath
        }
        val tagsArray = optJSONArray("tags") ?: JSONArray()
        val tags = List(tagsArray.length()) { tagsArray.getString(it) }
        return RecordEntity(
            id = optLong("id"),
            type = getString("type"),
            timestamp = getLong("timestamp"),
            title = getString("title"),
            content = optString("content"),
            value = if (isNull("value")) null else getDouble("value"),
            unit = if (isNull("unit")) null else getString("unit"),
            photoPathsJson = JSONArray(cached).toString(),
            tagsJson = JSONArray(tags).toString(),
            createdAt = optLong("createdAt", System.currentTimeMillis()),
            updatedAt = optLong("updatedAt", System.currentTimeMillis()),
        )
    }

    private fun JSONObject.toSupplement(): SupplementEntity {
        val fallbackHour = optInt("hour", 7)
        val fallbackMinute = optInt("minute", 30)
        val timesArray = optJSONArray("times")
        val times = if (timesArray == null) {
            listOf(DoseTime(fallbackHour, fallbackMinute))
        } else {
            List(timesArray.length()) { index ->
                timesArray.optString(index)
            }.mapNotNull { value ->
                val parts = value.split(":")
                val hour = parts.getOrNull(0)?.toIntOrNull()
                val minute = parts.getOrNull(1)?.toIntOrNull()
                if (hour != null && minute != null && hour in 0..23 && minute in 0..59) {
                    DoseTime(hour, minute)
                } else {
                    null
                }
            }.ifEmpty { listOf(DoseTime(fallbackHour, fallbackMinute)) }
        }
        val first = times.sorted().first()
        return SupplementEntity(
            id = optLong("id"),
            name = getString("name"),
            hour = first.hour,
            minute = first.minute,
            cycle = optString("cycle", "每天"),
            note = optString("note"),
            enabled = optBoolean("enabled", true),
            icon = optString("icon", "pill"),
            timesJson = times.distinct().sorted().toDoseTimesJson(),
            createdEpochDay = optLong("createdEpochDay", LocalDate.now().toEpochDay()),
        )
    }

    private fun JSONObject.toLog() = SupplementLogEntity(
        id = optLong("id"),
        supplementId = getLong("supplementId"),
        epochDay = getLong("epochDay"),
        doseIndex = optInt("doseIndex", 0),
        completed = getBoolean("completed"),
        completedAt = if (isNull("completedAt")) null else getLong("completedAt"),
    )
}
