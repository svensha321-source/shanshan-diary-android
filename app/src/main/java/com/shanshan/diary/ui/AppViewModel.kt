package com.shanshan.diary.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.shanshan.diary.ShanshanApplication
import com.shanshan.diary.data.ProfileEntity
import com.shanshan.diary.data.RecordEntity
import com.shanshan.diary.data.SupplementEntity
import com.shanshan.diary.data.SupplementToday
import com.shanshan.diary.data.toStringList
import com.shanshan.diary.storage.ImportPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.time.LocalDate

data class UiMessage(val text: String, val id: Long = System.nanoTime())

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as ShanshanApplication
    private val repository = app.repository

    val profile = repository.profile.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    val records = repository.records.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val supplements = repository.supplements.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val todaySupplements: StateFlow<List<SupplementToday>> = repository.todaySupplements()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _message = MutableStateFlow<UiMessage?>(null)
    val message = _message.asStateFlow()
    private val _importPreview = MutableStateFlow<ImportPreview?>(null)
    val importPreview = _importPreview.asStateFlow()
    private val _busy = MutableStateFlow(false)
    val busy = _busy.asStateFlow()

    fun clearMessage() { _message.value = null }
    fun clearImportPreview() { _importPreview.value = null }

    fun saveProfile(
        motherName: String,
        babyName: String,
        selectedDate: LocalDate,
        useLastPeriod: Boolean,
        onDone: (() -> Unit)? = null,
    ) {
        viewModelScope.launch {
            val dueDate = if (useLastPeriod) selectedDate.plusDays(280) else selectedDate
            repository.saveProfile(
                ProfileEntity(
                    motherName = motherName.ifBlank { "准妈妈" },
                    babyName = babyName.ifBlank { "宝宝" },
                    dueDateEpochDay = dueDate.toEpochDay(),
                    lastPeriodEpochDay = if (useLastPeriod) selectedDate.toEpochDay() else null,
                    setupMode = if (useLastPeriod) "last_period" else "due_date",
                ),
            )
            _message.value = UiMessage("孕期资料已保存")
            onDone?.invoke()
        }
    }

    fun saveRecord(record: RecordEntity, onSaved: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val id = repository.saveRecord(record)
            _message.value = UiMessage("记录已保存")
            onSaved(if (record.id == 0L) id else record.id)
        }
    }

    fun deleteRecord(id: Long, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.getRecord(id)?.photoPathsJson?.let { json ->
                json.toStringList().forEach(app.photoStore::remove)
            }
            repository.deleteRecord(id)
            _message.value = UiMessage("记录已删除")
            onDone()
        }
    }

    suspend fun getRecord(id: Long): RecordEntity? = repository.getRecord(id)
    suspend fun getSupplement(id: Long): SupplementEntity? = repository.getSupplement(id)

    fun saveSupplement(supplement: SupplementEntity, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val id = repository.saveSupplement(supplement)
            val saved = supplement.copy(id = if (supplement.id == 0L) id else supplement.id)
            app.reminderScheduler.schedule(saved)
            _message.value = UiMessage("补剂已保存")
            onDone()
        }
    }

    fun deleteSupplement(id: Long, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            app.reminderScheduler.cancel(id)
            repository.deleteSupplement(id)
            _message.value = UiMessage("补剂已删除")
            onDone()
        }
    }

    fun toggleSupplement(supplement: SupplementEntity) {
        saveSupplement(supplement.copy(enabled = !supplement.enabled))
    }

    fun toggleSupplementCompleted(item: SupplementToday) {
        viewModelScope.launch {
            repository.setSupplementCompleted(
                item.supplement.id,
                LocalDate.now().toEpochDay(),
                item.doseIndex,
                !item.completed,
            )
        }
    }

    fun importPhotos(uris: List<Uri>, existing: List<String>, onDone: (List<String>) -> Unit) {
        viewModelScope.launch {
            _busy.value = true
            val imported = runCatching {
                uris.take((9 - existing.size).coerceAtLeast(0)).map(app.photoStore::import)
            }.onFailure { _message.value = UiMessage(it.message ?: "照片导入失败") }
                .getOrDefault(emptyList())
            _busy.value = false
            onDone(existing + imported)
        }
    }

    fun importCameraPhoto(file: File, existing: List<String>, onDone: (List<String>) -> Unit) {
        viewModelScope.launch {
            val imported = runCatching { app.photoStore.import(file) }
                .onFailure { _message.value = UiMessage("照片保存失败") }
                .getOrNull()
            onDone(if (imported != null && existing.size < 9) existing + imported else existing)
        }
    }

    fun removePhoto(path: String) {
        app.photoStore.remove(path)
    }

    fun newCameraFile(): File = app.photoStore.newCameraFile()

    fun export(uri: Uri) {
        viewModelScope.launch {
            _busy.value = true
            runCatching { app.backupManager.exportTo(uri) }
                .onSuccess { _message.value = UiMessage("备份导出成功") }
                .onFailure { _message.value = UiMessage(it.message ?: "导出失败") }
            _busy.value = false
        }
    }

    fun previewImport(uri: Uri) {
        viewModelScope.launch {
            _busy.value = true
            runCatching { app.backupManager.preview(uri) }
                .onSuccess { _importPreview.value = it }
                .onFailure { _message.value = UiMessage(it.message ?: "无法读取备份") }
            _busy.value = false
        }
    }

    fun confirmImport(overwrite: Boolean) {
        val preview = _importPreview.value ?: return
        viewModelScope.launch {
            _busy.value = true
            runCatching {
                if (overwrite) {
                    app.repository.allSupplements()
                        .forEach { app.reminderScheduler.cancel(it.id) }
                }
                app.backupManager.import(preview, overwrite)
            }
                .onSuccess {
                    _message.value = UiMessage(if (overwrite) "备份已覆盖导入" else "备份已合并导入")
                    _importPreview.value = null
                    app.repository.allSupplements().filter { it.enabled }.forEach(app.reminderScheduler::schedule)
                }
                .onFailure { _message.value = UiMessage(it.message ?: "导入失败") }
            _busy.value = false
        }
    }
}
