package com.shanshan.diary.ui.screens

import android.Manifest
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PhotoLibrary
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shanshan.diary.data.RecordEntity
import com.shanshan.diary.data.RecordType
import com.shanshan.diary.data.toJsonString
import com.shanshan.diary.data.toStringList
import com.shanshan.diary.ui.AppViewModel
import com.shanshan.diary.ui.components.AppTopBar
import com.shanshan.diary.ui.components.GradientButton
import com.shanshan.diary.ui.components.FileImage
import com.shanshan.diary.ui.components.SelectionPill
import com.shanshan.diary.ui.theme.CocoaSoft
import com.shanshan.diary.ui.theme.Pink
import com.shanshan.diary.ui.theme.PinkPale
import com.shanshan.diary.util.FullDateFormatter
import com.shanshan.diary.util.TimeFormatter
import com.shanshan.diary.util.toEpochMillis
import com.shanshan.diary.util.toLocalDateTime
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneOffset
import java.io.File

@Composable
fun RecordEditorScreen(
    viewModel: AppViewModel,
    type: String,
    id: Long,
    onBack: () -> Unit,
) {
    var loaded by remember { mutableStateOf(id == 0L) }
    var original by remember { mutableStateOf<RecordEntity?>(null) }
    var title by rememberSaveable { mutableStateOf(defaultTitle(type)) }
    var content by rememberSaveable { mutableStateOf("") }
    var number by rememberSaveable { mutableStateOf("") }
    var date by remember { mutableStateOf(LocalDate.now()) }
    var time by remember { mutableStateOf(LocalTime.now().withSecond(0).withNano(0)) }
    var showDatePicker by remember { mutableStateOf(false) }
    var photos by remember { mutableStateOf<List<String>>(emptyList()) }
    var pendingCameraFile by remember { mutableStateOf<File?>(null) }
    val context = LocalContext.current

    LaunchedEffect(id) {
        if (id != 0L) {
            viewModel.getRecord(id)?.let {
                original = it
                title = it.title
                content = it.content
                number = it.value?.toString().orEmpty()
                date = it.timestamp.toLocalDateTime().toLocalDate()
                time = it.timestamp.toLocalDateTime().toLocalTime()
                photos = it.photoPathsJson.toStringList()
            }
            loaded = true
        }
    }

    val gallery = rememberLauncherForActivityResult(
        ActivityResultContracts.GetMultipleContents(),
    ) { uris ->
        viewModel.importPhotos(uris, photos) { photos = it }
    }
    val camera = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture(),
    ) { success ->
        val file = pendingCameraFile
        if (success && file != null) {
            viewModel.importCameraPhoto(file, photos) { photos = it }
        }
    }
    val cameraPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            val file = viewModel.newCameraFile()
            pendingCameraFile = file
            camera.launch(
                FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.files",
                    file,
                ),
            )
        }
    }

    fun launchCamera() {
        if (
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            val file = viewModel.newCameraFile()
            pendingCameraFile = file
            camera.launch(
                FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.files",
                    file,
                ),
            )
        } else {
            cameraPermission.launch(Manifest.permission.CAMERA)
        }
    }
    if (!loaded) return

    val screenTitle = when (type) {
        RecordType.WEIGHT -> "记录体重"
        RecordType.MOOD -> "记录心情"
        RecordType.SYMPTOM -> "记录症状"
        RecordType.CHECKUP -> "记录检查"
        RecordType.FOOD -> "饮食记录"
        else -> if (id == 0L) "添加事件" else "编辑事件"
    }

    Column(Modifier.fillMaxSize()) {
        AppTopBar(
            title = screenTitle,
            onBack = onBack,
            action = {
                Text(
                    "保存",
                    color = Pink,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable {
                        val finalTitle = when (type) {
                            RecordType.WEIGHT -> "体重记录"
                            else -> title.ifBlank { defaultTitle(type) }
                        }
                        viewModel.saveRecord(
                            RecordEntity(
                                id = id,
                                type = type,
                                timestamp = LocalDateTime.of(date, time).toEpochMillis(),
                                title = finalTitle,
                                content = content,
                                value = if (type == RecordType.WEIGHT) number.toDoubleOrNull() else original?.value,
                                unit = if (type == RecordType.WEIGHT) "kg" else original?.unit,
                                photoPathsJson = photos.toJsonString(),
                                tagsJson = original?.tagsJson ?: "[]",
                                createdAt = original?.createdAt ?: System.currentTimeMillis(),
                                updatedAt = System.currentTimeMillis(),
                            ),
                        ) { onBack() }
                    },
                )
            },
        )
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    FormClickRow("日期", date.format(FullDateFormatter)) { showDatePicker = true }
                }
            }
            item {
                FormClickRow("时间", time.format(TimeFormatter)) {
                    TimePickerDialog(context, { _, h, m -> time = LocalTime.of(h, m) }, time.hour, time.minute, true).show()
                }
            }
            when (type) {
                RecordType.WEIGHT -> {
                    item {
                        OutlinedTextField(
                            value = number,
                            onValueChange = { number = it.filter { char -> char.isDigit() || char == '.' } },
                            label = { Text("体重（kg）") },
                            placeholder = { Text("例如 51.8") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(22.dp),
                        )
                    }
                    item {
                        Text("坚持在相近时间记录，趋势会更准确。", color = CocoaSoft)
                    }
                }
                RecordType.MOOD -> {
                    item {
                        Text("今天心情怎么样？", fontSize = 19.sp, fontWeight = FontWeight.Bold)
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(top = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            listOf("开心 😊", "良好 🙂", "平静 😌", "疲惫 😴", "低落 😔").forEach {
                                SelectionPill(it, title == it) { title = it }
                            }
                        }
                    }
                    item { NotesField(content, { content = it }, "写下今天的心情（可选）") }
                }
                RecordType.SYMPTOM -> {
                    item {
                        Text("症状", fontSize = 19.sp, fontWeight = FontWeight.Bold)
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(top = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            listOf("轻微孕吐", "腰酸", "嗜睡", "腹胀", "无不适").forEach {
                                SelectionPill(it, title == it) { title = it }
                            }
                        }
                    }
                    item { NotesField(content, { content = it }, "补充症状说明（可选）") }
                }
                RecordType.CHECKUP -> {
                    item { TitleField(title, { title = it }, "检查名称", "例如：常规产检") }
                    item { NotesField(content, { content = it }, "检查结果与医生建议") }
                }
                RecordType.FOOD -> {
                    item {
                        Text("餐次", fontSize = 19.sp, fontWeight = FontWeight.Bold)
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(top = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            listOf("早餐", "午餐", "晚餐", "加餐").forEach {
                                SelectionPill(it, title == it) { title = it }
                            }
                        }
                    }
                    item {
                        NotesField(
                            content,
                            { content = it },
                            "记录吃了什么、份量或今天的饮食感受（可选）",
                        )
                    }
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "饮食照片 · ${photos.size}/9",
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(
                                onClick = { gallery.launch("image/*") },
                                enabled = photos.size < 9,
                            ) {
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
                                    FileImage(
                                        path,
                                        Modifier
                                            .size(116.dp)
                                            .clip(RoundedCornerShape(22.dp)),
                                    )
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
                                    ) {
                                        Text("×", color = Color.White)
                                    }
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
                                ) {
                                    Icon(
                                        Icons.Rounded.Add,
                                        "添加图片",
                                        tint = Pink,
                                        modifier = Modifier.size(36.dp),
                                    )
                                }
                            }
                        }
                    }
                }
                else -> {
                    item { TitleField(title, { title = it }, "事件名称", "例如：散步、纪念日") }
                    item { NotesField(content, { content = it }, "记录详情（可选）") }
                }
            }
            item {
                GradientButton(
                    "保存记录",
                    onClick = {
                        val finalTitle = if (type == RecordType.WEIGHT) "体重记录" else title.ifBlank { defaultTitle(type) }
                        viewModel.saveRecord(
                            RecordEntity(
                                id = id,
                                type = type,
                                timestamp = LocalDateTime.of(date, time).toEpochMillis(),
                                title = finalTitle,
                                content = content,
                                value = if (type == RecordType.WEIGHT) number.toDoubleOrNull() else original?.value,
                                unit = if (type == RecordType.WEIGHT) "kg" else original?.unit,
                                photoPathsJson = photos.toJsonString(),
                                tagsJson = original?.tagsJson ?: "[]",
                                createdAt = original?.createdAt ?: System.currentTimeMillis(),
                                updatedAt = System.currentTimeMillis(),
                            ),
                        ) { onBack() }
                    },
                    enabled = type != RecordType.WEIGHT || number.toDoubleOrNull() != null,
                )
            }
            if (id != 0L) {
                item {
                    TextButton(
                        onClick = { viewModel.deleteRecord(id, onBack) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Rounded.DeleteOutline, null, tint = Pink)
                        Text(" 删除记录", color = Pink)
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

@Composable
private fun TitleField(value: String, onValueChange: (String) -> Unit, label: String, placeholder: String) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { Text(placeholder) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        shape = RoundedCornerShape(22.dp),
    )
}

@Composable
private fun NotesField(value: String, onValueChange: (String) -> Unit, placeholder: String) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text("备注") },
        placeholder = { Text(placeholder) },
        modifier = Modifier.fillMaxWidth(),
        minLines = 5,
        shape = RoundedCornerShape(22.dp),
    )
}

private fun defaultTitle(type: String): String = when (type) {
    RecordType.WEIGHT -> "体重记录"
    RecordType.MOOD -> "良好 🙂"
    RecordType.SYMPTOM -> "轻微孕吐"
    RecordType.CHECKUP -> "常规产检"
    RecordType.FOOD -> when (LocalTime.now().hour) {
        in 5..10 -> "早餐"
        in 11..14 -> "午餐"
        in 17..21 -> "晚餐"
        else -> "加餐"
    }
    else -> "新事件"
}
