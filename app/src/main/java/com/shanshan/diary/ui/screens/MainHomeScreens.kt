package com.shanshan.diary.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Scale
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shanshan.diary.data.RecordEntity
import com.shanshan.diary.data.RecordType
import com.shanshan.diary.data.SupplementToday
import com.shanshan.diary.ui.AppViewModel
import com.shanshan.diary.ui.components.BottomTabs
import com.shanshan.diary.ui.components.FetusImage
import com.shanshan.diary.ui.components.MainTab
import com.shanshan.diary.ui.components.RecordTypeIcon
import com.shanshan.diary.ui.components.SectionTitle
import com.shanshan.diary.ui.components.SupplementIcon
import com.shanshan.diary.ui.components.softCard
import com.shanshan.diary.ui.theme.BluePale
import com.shanshan.diary.ui.theme.CardWhite
import com.shanshan.diary.ui.theme.Cocoa
import com.shanshan.diary.ui.theme.CocoaSoft
import com.shanshan.diary.ui.theme.Green
import com.shanshan.diary.ui.theme.Muted
import com.shanshan.diary.ui.theme.Orange
import com.shanshan.diary.ui.theme.Pink
import com.shanshan.diary.ui.theme.PinkPale
import com.shanshan.diary.ui.theme.YellowPale
import com.shanshan.diary.util.PregnancyWeekInfo
import com.shanshan.diary.util.pregnancyWeekInfo
import com.shanshan.diary.util.progress
import com.shanshan.diary.util.toLocalDateTime
import kotlinx.coroutines.delay
import java.time.Duration
import java.time.LocalDate
import java.time.ZonedDateTime

@Composable
fun MainShell(
    viewModel: AppViewModel,
    onDailyPlan: () -> Unit,
    onSupplements: () -> Unit,
    onDate: (Long) -> Unit,
    onDiaryList: () -> Unit,
    onDiaryEdit: (Long) -> Unit,
    onDiaryDetail: (Long) -> Unit,
    onRecordEdit: (String, Long) -> Unit,
    onEditProfile: () -> Unit,
) {
    var tab by rememberSaveable { mutableStateOf(MainTab.HOME) }
    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = { BottomTabs(tab) { tab = it } },
    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            when (tab) {
                MainTab.HOME -> HomeScreen(
                    viewModel,
                    onDailyPlan,
                    onSupplements,
                    onDiaryEdit,
                    onRecordEdit,
                )
                MainTab.CALENDAR -> CalendarScreen(viewModel, onDate)
                MainTab.RECORDS -> RecordsScreen(
                    viewModel,
                    onDiaryList,
                    onDiaryEdit,
                    onDiaryDetail,
                    onRecordEdit,
                )
                MainTab.BABY -> BabySettingsScreen(viewModel, onEditProfile)
            }
        }
    }
}

@Composable
private fun HomeScreen(
    viewModel: AppViewModel,
    onDailyPlan: () -> Unit,
    onSupplements: () -> Unit,
    onDiaryEdit: (Long) -> Unit,
    onRecordEdit: (String, Long) -> Unit,
) {
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val records by viewModel.records.collectAsStateWithLifecycle()
    val supplements by viewModel.todaySupplements.collectAsStateWithLifecycle()
    val today = rememberToday()
    val progress = profile?.progress(today)
    val weekInfo = progress?.let { pregnancyWeekInfo(it.weeks) }
    var showWeekDetails by rememberSaveable { mutableStateOf(false) }
    val todaysRecords = records.filter { it.timestamp.toLocalDateTime().toLocalDate() == today }
    val weight = todaysRecords.firstOrNull { it.type == RecordType.WEIGHT }?.let {
        "${it.value ?: ""}${it.unit ?: "kg"}"
    } ?: "未记录"
    val mood = todaysRecords.firstOrNull { it.type == RecordType.MOOD }?.title ?: "未记录"
    val symptom = todaysRecords.firstOrNull { it.type == RecordType.SYMPTOM }?.title ?: "未记录"

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(
                        "您好，${profile?.motherName ?: "准妈妈"} 💗",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Cocoa,
                    )
                    Text("今天也是爱宝宝的一天", fontSize = 16.sp, color = Muted)
                }
                Box(
                    Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(CardWhite),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Notifications, contentDescription = "提醒", tint = Cocoa)
                    Box(
                        Modifier
                            .align(Alignment.TopEnd)
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(Pink),
                    )
                }
            }
        }

        item {
            Row(
                Modifier
                    .fillMaxWidth()
                    .softCard(30)
                    .background(PinkPale)
                    .clickable(enabled = weekInfo != null) { showWeekDetails = true }
                    .padding(22.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1.25f)) {
                    Text("♥  宝宝成长", color = Pink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Spacer(Modifier.height(24.dp))
                    Text(
                        progress?.label ?: "完善孕期资料",
                        fontSize = 27.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text("距离预产期 ", fontSize = 16.sp, color = CocoaSoft)
                        Text("${progress?.remainingDays ?: "--"}", color = Pink, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                        Text(" 天", color = CocoaSoft)
                    }
                    Spacer(Modifier.height(18.dp))
                    Text(
                        "本周：${weekInfo?.title ?: "宝宝正在努力成长中"}",
                        color = Cocoa,
                        fontSize = 15.sp,
                        maxLines = 2,
                    )
                    if (weekInfo != null) {
                        Text(
                            "点击查看本周介绍 ›",
                            color = Pink,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                }
                FetusImage(
                    Modifier
                        .size(135.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop,
                    resource = weekInfo?.imageRes ?: com.shanshan.diary.R.drawable.fetus_growth,
                )
            }
        }

        item {
            Column(
                Modifier
                    .fillMaxWidth()
                    .softCard()
                    .padding(18.dp),
            ) {
                SectionTitle("今日计划", "管理 ›", onSupplements)
                Spacer(Modifier.height(12.dp))
                if (supplements.isEmpty()) {
                    EmptyInline("还没有补剂计划", "去添加", onSupplements)
                } else {
                    supplements.take(3).forEachIndexed { index, item ->
                        SupplementTodayRow(item) { viewModel.toggleSupplementCompleted(item) }
                        if (index < supplements.take(3).lastIndex) {
                            Box(Modifier.fillMaxWidth().height(1.dp).background(PinkPale))
                        }
                    }
                }
                Text(
                    "查看今日全部计划",
                    color = Pink,
                    modifier = Modifier
                        .align(Alignment.End)
                        .clickable(onClick = onDailyPlan)
                        .padding(top = 10.dp),
                )
            }
        }

        item {
            Column(
                Modifier
                    .fillMaxWidth()
                    .softCard()
                    .padding(18.dp),
            ) {
                SectionTitle("今日状态")
                Spacer(Modifier.height(16.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    StatusItem("⚖", "体重", weight, PinkPale) { onRecordEdit(RecordType.WEIGHT, 0) }
                    StatusItem("🙂", "心情", mood, YellowPale) { onRecordEdit(RecordType.MOOD, 0) }
                    StatusItem("♡", "症状", symptom, BluePale) { onRecordEdit(RecordType.SYMPTOM, 0) }
                }
            }
        }

        item {
            Column(
                Modifier
                    .fillMaxWidth()
                    .softCard()
                    .padding(18.dp),
            ) {
                SectionTitle("快速记录")
                Spacer(Modifier.height(14.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    QuickAction(Icons.Rounded.EditNote, "写日记") { onDiaryEdit(0) }
                    QuickAction(Icons.Rounded.Scale, "记体重") { onRecordEdit(RecordType.WEIGHT, 0) }
                    QuickAction(Icons.Rounded.Add, "记心情") { onRecordEdit(RecordType.MOOD, 0) }
                    QuickAction(Icons.Rounded.Add, "记饮食") { onRecordEdit(RecordType.FOOD, 0) }
                }
            }
        }
    }

    if (showWeekDetails && weekInfo != null) {
        PregnancyWeekDialog(
            progressLabel = progress?.label.orEmpty(),
            info = weekInfo,
            onDismiss = { showWeekDetails = false },
        )
    }
}

@Composable
private fun rememberToday(): LocalDate {
    var today by remember { mutableStateOf(LocalDate.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            val now = ZonedDateTime.now()
            val nextDay = now.toLocalDate().plusDays(1).atStartOfDay(now.zone)
            delay(Duration.between(now, nextDay).toMillis().coerceAtLeast(1_000L))
            today = LocalDate.now()
        }
    }
    return today
}

@Composable
private fun PregnancyWeekDialog(
    progressLabel: String,
    info: PregnancyWeekInfo,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(30.dp),
        containerColor = CardWhite,
        title = {
            Column {
                Text(progressLabel, color = Pink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(info.title, color = Cocoa, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(top = 2.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                FetusImage(
                    Modifier
                        .fillMaxWidth()
                        .height(230.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(PinkPale),
                    contentScale = ContentScale.Crop,
                    resource = info.imageRes,
                )
                Text(
                    "大小参考：${info.sizeReference}",
                    color = Pink,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                )
                Text(info.summary, color = Cocoa, fontSize = 15.sp)
                WeekDetailCard("宝宝发育", info.babyDevelopment)
                WeekDetailCard("妈妈变化", info.motherChanges)
                WeekDetailCard("本周提示", info.weeklyTip)
                Text(
                    "孕周与发育存在个体差异，内容仅供健康记录参考，不能代替医生诊断。",
                    color = Muted,
                    fontSize = 12.sp,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("知道了", color = Pink, fontWeight = FontWeight.Bold)
            }
        },
    )
}

@Composable
private fun WeekDetailCard(title: String, content: String) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(PinkPale)
            .padding(14.dp),
    ) {
        Text(title, color = Pink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Text(
            content,
            color = Cocoa,
            fontSize = 14.sp,
            modifier = Modifier.padding(top = 5.dp),
        )
    }
}

@Composable
private fun SupplementTodayRow(item: SupplementToday, onToggle: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SupplementIcon()
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(item.supplement.name, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Text(
                "%02d:%02d · 第 ${item.doseIndex + 1} 次".format(item.hour, item.minute),
                color = Muted,
            )
        }
        Text(
            if (item.completed) "已完成" else "待完成",
            color = if (item.completed) Green else Orange,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.width(10.dp))
        Box(
            Modifier
                .size(30.dp)
                .border(2.dp, if (item.completed) Green else Orange, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (item.completed) Text("✓", color = Green, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun StatusItem(icon: String, label: String, value: String, color: Color, onClick: () -> Unit) {
    Column(
        Modifier
            .width(95.dp)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.size(58.dp).clip(RoundedCornerShape(18.dp)).background(color), contentAlignment = Alignment.Center) {
            Text(icon, fontSize = 28.sp)
        }
        Text(label, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
        Text(value, color = Pink, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun QuickAction(icon: ImageVector, label: String, onClick: () -> Unit) {
    Column(
        Modifier
            .width(75.dp)
            .clip(RoundedCornerShape(20.dp))
            .border(1.dp, Color(0xFFF7DCD8), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 13.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(icon, null, tint = Pink, modifier = Modifier.size(30.dp))
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 7.dp))
    }
}

@Composable
private fun EmptyInline(text: String, action: String, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(PinkPale)
            .padding(18.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text, color = CocoaSoft)
        Text(action, color = Pink, fontWeight = FontWeight.Bold, modifier = Modifier.clickable(onClick = onClick))
    }
}
