package com.shanshan.diary.ui.screens

import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shanshan.diary.ui.AppViewModel
import com.shanshan.diary.ui.components.MascotImage
import com.shanshan.diary.ui.components.SectionTitle
import com.shanshan.diary.ui.components.softCard
import com.shanshan.diary.ui.theme.Cocoa
import com.shanshan.diary.ui.theme.CocoaSoft
import com.shanshan.diary.ui.theme.Pink
import com.shanshan.diary.ui.theme.PinkPale
import com.shanshan.diary.data.toStringList
import com.shanshan.diary.util.FullDateFormatter
import com.shanshan.diary.util.progress
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun BabySettingsScreen(viewModel: AppViewModel, onEditProfile: () -> Unit) {
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val records by viewModel.records.collectAsStateWithLifecycle()
    val supplements by viewModel.supplements.collectAsStateWithLifecycle()
    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/zip"),
    ) { uri -> uri?.let(viewModel::export) }
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent(),
    ) { uri -> uri?.let(viewModel::previewImport) }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Text(
                "宝宝",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Cocoa,
                modifier = Modifier.fillMaxWidth(),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
        }
        item {
            Row(
                Modifier
                    .fillMaxWidth()
                    .softCard(30)
                    .background(PinkPale)
                    .clickable(onClick = onEditProfile)
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MascotImage(Modifier.size(94.dp).clip(RoundedCornerShape(28.dp)))
                Column(
                    Modifier
                        .weight(1f)
                        .padding(start = 18.dp),
                ) {
                    Text(profile?.babyName ?: "宝宝", fontSize = 25.sp, fontWeight = FontWeight.Bold)
                    Text(profile?.progress()?.label ?: "尚未设置孕期资料", color = Pink, fontWeight = FontWeight.Bold)
                    profile?.let {
                        Text(
                            "预产期 ${LocalDate.ofEpochDay(it.dueDateEpochDay).format(FullDateFormatter)}",
                            color = CocoaSoft,
                            fontSize = 13.sp,
                        )
                    }
                }
                Icon(Icons.Rounded.Edit, contentDescription = "编辑", tint = Pink)
            }
        }
        item {
            SectionTitle("成长记录")
            Row(
                Modifier
                    .fillMaxWidth()
                    .softCard(26)
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                BabyStat(records.size, "全部记录")
                BabyStat(records.count { it.type == com.shanshan.diary.data.RecordType.DIARY }, "篇日记")
                BabyStat(supplements.size, "个补剂")
                BabyStat(records.sumOf { it.photoPathsJson.toStringList().size }, "张照片")
            }
        }
        item { SectionTitle("数据管理") }
        item {
            Column(Modifier.fillMaxWidth().softCard(26)) {
                SettingRow(Icons.Rounded.FileUpload, "导出全部数据", "生成包含文字和照片的 ZIP 备份") {
                    val date = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE)
                    exportLauncher.launch("珊珊日记备份_$date.zip")
                }
                Divider()
                SettingRow(Icons.Rounded.Download, "导入备份", "导入前可预览，并选择合并或覆盖") {
                    importLauncher.launch("application/zip")
                }
            }
        }
        item { SectionTitle("隐私与提醒") }
        item {
            Column(Modifier.fillMaxWidth().softCard(26)) {
                SettingRow(Icons.Rounded.Storage, "本地存储", "数据库和照片保存在应用私有目录")
                Divider()
                SettingRow(Icons.Rounded.CloudOff, "不使用云端", "应用不会上传你的日记和照片")
                Divider()
                SettingRow(Icons.Rounded.NotificationsActive, "补剂提醒", "提醒由手机本地定时触发")
                Divider()
                SettingRow(Icons.Rounded.Lock, "隐私保护", "卸载应用前请先导出备份")
            }
        }
        item {
            Text(
                "珊珊日记 1.0.0 · Android ${Build.VERSION.RELEASE}",
                color = CocoaSoft,
                fontSize = 12.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 18.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
        }
    }
}

@Composable
private fun BabyStat(value: Int, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("$value", color = Pink, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Text(label, color = CocoaSoft, fontSize = 12.sp)
    }
}

@Composable
private fun SettingRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: (() -> Unit)? = null,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(enabled = onClick != null) { onClick?.invoke() }
            .padding(18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(46.dp).clip(RoundedCornerShape(16.dp)).background(PinkPale), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = Pink)
        }
        Column(
            Modifier
                .weight(1f)
                .padding(horizontal = 14.dp),
        ) {
            Text(title, fontWeight = FontWeight.Bold)
            Text(subtitle, color = CocoaSoft, fontSize = 12.sp)
        }
        if (onClick != null) {
            Icon(
                Icons.AutoMirrored.Rounded.ArrowForwardIos,
                null,
                tint = CocoaSoft,
                modifier = Modifier.size(17.dp),
            )
        }
    }
}

@Composable
private fun Divider() {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp)
            .height(1.dp)
            .background(PinkPale),
    )
}
