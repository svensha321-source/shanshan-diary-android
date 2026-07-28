package com.shanshan.diary.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shanshan.diary.data.RecordEntity
import com.shanshan.diary.data.RecordType
import com.shanshan.diary.data.toJsonString
import com.shanshan.diary.data.toStringList
import com.shanshan.diary.ui.AppViewModel
import com.shanshan.diary.ui.components.AppTopBar
import com.shanshan.diary.ui.components.FileImage
import com.shanshan.diary.ui.components.GradientButton
import com.shanshan.diary.ui.components.MascotImage
import com.shanshan.diary.ui.components.SelectionPill
import com.shanshan.diary.ui.components.softCard
import com.shanshan.diary.ui.theme.Cocoa
import com.shanshan.diary.ui.theme.CocoaSoft
import com.shanshan.diary.ui.theme.Muted
import com.shanshan.diary.ui.theme.Pink
import com.shanshan.diary.ui.theme.PinkPale
import com.shanshan.diary.util.DateFormatter
import com.shanshan.diary.util.DateTimeTextFormatter
import com.shanshan.diary.util.TimeFormatter
import com.shanshan.diary.util.progress
import com.shanshan.diary.util.toEpochMillis
import com.shanshan.diary.util.toLocalDateTime
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneOffset

@Composable
fun DiaryListScreen(
    viewModel: AppViewModel,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onOpen: (Long) -> Unit,
) {
    val records by viewModel.records.collectAsStateWithLifecycle()
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val diaries = records.filter { it.type == RecordType.DIARY }

    Column(Modifier.fillMaxSize()) {
        AppTopBar(
            title = "孕期日记",
            onBack = onBack,
            action = {
                Box(
                    Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(PinkPale)
                        .clickable(onClick = onAdd),
                    contentAlignment = Alignment.Center,
                ) { Icon(Icons.Rounded.Add, contentDescription = "新增日记", tint = Pink) }
            },
        )
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (diaries.isEmpty()) {
                item {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .softCard(30)
                            .padding(30.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        MascotImage(Modifier.size(130.dp).clip(RoundedCornerShape(36.dp)))
                        Text("写下第一篇孕期日记", fontSize = 21.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 18.dp))
                        Text("可以保存文字、标签和最多 9 张照片", color = CocoaSoft)
                    }
                }
            } else {
                items(diaries, key = { it.id }) { diary ->
                    DiaryCard(diary, profile?.progress(diary.timestamp.toLocalDateTime().toLocalDate())?.label) {
                        onOpen(diary.id)
                    }
                }
            }
        }
    }
}

@Composable
private fun DiaryCard(diary: RecordEntity, pregnancyLabel: String?, onClick: () -> Unit) {
    val photos = diary.photoPathsJson.toStringList()
    Row(
        Modifier
            .fillMaxWidth()
            .height(164.dp)
            .softCard(28)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (photos.isNotEmpty()) {
            FileImage(
                photos.first(),
                Modifier
                    .size(116.dp)
                    .clip(RoundedCornerShape(24.dp)),
            )
        } else {
            MascotImage(Modifier.size(116.dp).clip(RoundedCornerShape(24.dp)))
        }
        Column(
            Modifier
                .weight(1f)
                .padding(start = 18.dp),
        ) {
            Text(
                diary.timestamp.toLocalDateTime().toLocalDate().format(DateFormatter),
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
            )
            pregnancyLabel?.let { Text(it, color = Pink, fontWeight = FontWeight.SemiBold) }
            Text(
                diary.title,
                color = Muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
        Text("›", color = Pink, fontSize = 34.sp)
    }
}

@Composable
fun DiaryEditorScreen(
    viewModel: AppViewModel,
    id: Long,
    onBack: () -> Unit,
    onSaved: (Long) -> Unit,
) {
    val context = LocalContext.current
    var loaded by remember { mutableStateOf(id == 0L) }
    var original by remember { mutableStateOf<RecordEntity?>(null) }
    var title by rememberSaveable { mutableStateOf("") }
    var content by rememberSaveable { mutableStateOf("") }
    var date by remember { mutableStateOf(LocalDate.now()) }
    var time by remember { mutableStateOf(LocalTime.now().withSecond(0).withNano(0)) }
    var photos by remember { mutableStateOf<List<String>>(emptyList()) }
    var tags by remember { mutableStateOf<List<String>>(emptyList()) }
    var customTag by rememberSaveable { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }
    var pendingCameraFile by remember { mutableStateOf<File?>(null) }

    LaunchedEffect(id) {
        if (id != 0L) {
            viewModel.getRecord(id)?.let {
                original = it
                title = it.title
                content = it.content
                date = it.timestamp.toLocalDateTime().toLocalDate()
                time = it.timestamp.toLocalDateTime().toLocalTime()
                photos = it.photoPathsJson.toStringList()
                tags = it.tagsJson.toStringList()
            }
            loaded = true
        }
    }

    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
        viewModel.importPhotos(uris, photos) { photos = it }
    }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        val file = pendingCameraFile
        if (success && file != null) {
            viewModel.importCameraPhoto(file, photos) { photos = it }
        }
    }
    val cameraPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            val file = viewModel.newCameraFile()
            pendingCameraFile = file
            camera.launch(FileProvider.getUriForFile(context, "${context.packageName}.files", file))
        }
    }

    fun launchCamera() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            val file = viewModel.newCameraFile()
            pendingCameraFile = file
            camera.launch(FileProvider.getUriForFile(context, "${context.packageName}.files", file))
        } else {
            cameraPermission.launch(Manifest.permission.CAMERA)
        }
    }

    if (!loaded) return

    Column(Modifier.fillMaxSize()) {
        AppTopBar(
            title = if (id == 0L) "写日记" else "编辑日记",
            subtitle = date.format(DateFormatter),
            onBack = onBack,
            action = {
                Text(
                    "保存",
                    color = Pink,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable(enabled = title.isNotBlank()) {
                        saveDiary(viewModel, id, original, title, content, date, time, photos, tags, onSaved)
                    },
                )
            },
        )
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("标题") },
                    placeholder = { Text("今天发生了什么值得记录的事？") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(22.dp),
                )
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(Modifier.weight(1f)) {
                        FormClickRow("日期", date.format(DateFormatter)) { showDatePicker = true }
                    }
                    Box(Modifier.weight(1f)) {
                        FormClickRow("时间", time.format(TimeFormatter)) {
                            android.app.TimePickerDialog(context, { _, h, m -> time = LocalTime.of(h, m) }, time.hour, time.minute, true).show()
                        }
                    }
                }
            }
            item {
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("正文") },
                    placeholder = { Text("记录今天的感受、检查结果或想对宝宝说的话…") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    shape = RoundedCornerShape(22.dp),
                )
            }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("图片 · ${photos.size}/9", fontSize = 19.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    IconButton(onClick = { gallery.launch("image/*") }, enabled = photos.size < 9) {
                        Icon(Icons.Rounded.PhotoLibrary, "从相册选择", tint = Pink)
                    }
                    IconButton(onClick = ::launchCamera, enabled = photos.size < 9) {
                        Icon(Icons.Rounded.CameraAlt, "拍照", tint = Pink)
                    }
                }
                Row(
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(top = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    photos.forEach { path ->
                        Box {
                            FileImage(path, Modifier.size(116.dp).clip(RoundedCornerShape(22.dp)))
                            Box(
                                Modifier
                                    .align(Alignment.TopEnd)
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = .55f))
                                    .clickable {
                                        viewModel.removePhoto(path)
                                        photos = photos - path
                                    },
                                contentAlignment = Alignment.Center,
                            ) { Text("×", color = Color.White) }
                        }
                    }
                    if (photos.size < 9) {
                        Box(
                            Modifier
                                .size(116.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .background(PinkPale)
                                .clickable { gallery.launch("image/*") },
                            contentAlignment = Alignment.Center,
                        ) { Icon(Icons.Rounded.Add, "添加图片", tint = Pink, modifier = Modifier.size(36.dp)) }
                    }
                }
            }
            item {
                Text("标签", fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Row(
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(top = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    listOf("B超", "纪念", "开心", "产检", "成长").forEach { tag ->
                        SelectionPill(tag, tag in tags) {
                            tags = if (tag in tags) tags - tag else tags + tag
                        }
                    }
                }
            }
            item {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = customTag,
                        onValueChange = { customTag = it },
                        label = { Text("自定义标签") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(20.dp),
                    )
                    TextButton(onClick = {
                        if (customTag.isNotBlank() && customTag !in tags) tags = tags + customTag.trim()
                        customTag = ""
                    }) { Text("添加") }
                }
            }
            item {
                GradientButton(
                    "保存日记",
                    onClick = { saveDiary(viewModel, id, original, title, content, date, time, photos, tags, onSaved) },
                    enabled = title.isNotBlank(),
                )
            }
            if (id != 0L) {
                item {
                    TextButton(onClick = { viewModel.deleteRecord(id, onBack) }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Rounded.DeleteOutline, null, tint = Pink)
                        Text(" 删除日记", color = Pink)
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = date.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli(),
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let {
                        date = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()
                    }
                    showDatePicker = false
                }) { Text("确定") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("取消") } },
        ) { DatePicker(state) }
    }
}

private fun saveDiary(
    viewModel: AppViewModel,
    id: Long,
    original: RecordEntity?,
    title: String,
    content: String,
    date: LocalDate,
    time: LocalTime,
    photos: List<String>,
    tags: List<String>,
    onSaved: (Long) -> Unit,
) {
    viewModel.saveRecord(
        RecordEntity(
            id = id,
            type = RecordType.DIARY,
            timestamp = LocalDateTime.of(date, time).toEpochMillis(),
            title = title.trim(),
            content = content.trim(),
            photoPathsJson = photos.toJsonString(),
            tagsJson = tags.toJsonString(),
            createdAt = original?.createdAt ?: System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis(),
        ),
        onSaved,
    )
}

@Composable
fun DiaryDetailScreen(
    viewModel: AppViewModel,
    id: Long,
    onBack: () -> Unit,
    onEdit: () -> Unit,
) {
    var diary by remember { mutableStateOf<RecordEntity?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    LaunchedEffect(id) { diary = viewModel.getRecord(id) }
    val record = diary ?: return
    val dateTime = record.timestamp.toLocalDateTime()
    val photos = record.photoPathsJson.toStringList()
    val tags = record.tagsJson.toStringList()

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            AppTopBar(
                title = "孕期日记",
                subtitle = profile?.progress(dateTime.toLocalDate())?.label,
                onBack = onBack,
                action = {
                    Row {
                        Icon(Icons.Rounded.Edit, "编辑", modifier = Modifier.size(27.dp).clickable(onClick = onEdit))
                        Spacer(Modifier.width(14.dp))
                        Icon(Icons.Rounded.MoreVert, "更多", modifier = Modifier.size(27.dp).clickable { confirmDelete = true })
                    }
                },
            )
        }
        item {
            Text(record.title, fontSize = 31.sp, fontWeight = FontWeight.Bold, color = Cocoa)
            Text(
                "▣  ${dateTime.format(DateTimeTextFormatter)}  ·  ${profile?.progress(dateTime.toLocalDate())?.label.orEmpty()}",
                color = Muted,
                modifier = Modifier.padding(top = 12.dp),
            )
        }
        item {
            Text(
                record.content.ifBlank { "这一天没有写正文。" },
                fontSize = 18.sp,
                lineHeight = 31.sp,
                color = Cocoa,
            )
        }
        item {
            Text("图片 · ${photos.size}", fontSize = 21.sp, fontWeight = FontWeight.Bold)
            if (photos.isEmpty()) {
                Text("没有添加图片", color = CocoaSoft, modifier = Modifier.padding(top = 12.dp))
            } else {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(top = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    photos.forEach {
                        FileImage(it, Modifier.size(180.dp).clip(RoundedCornerShape(24.dp)), ContentScale.Crop)
                    }
                }
            }
        }
        item {
            Text("标签", fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Row(
                Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (tags.isEmpty()) Text("暂无标签", color = CocoaSoft)
                else tags.forEach { SelectionPill(it, true) {} }
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("删除这篇日记？") },
            text = { Text("文字和应用私有目录中的照片都会删除，此操作无法撤销。") },
            confirmButton = {
                TextButton(onClick = { viewModel.deleteRecord(id, onBack) }) { Text("删除", color = Pink) }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("取消") } },
        )
    }
}
