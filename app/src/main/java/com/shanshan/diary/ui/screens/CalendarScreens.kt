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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shanshan.diary.data.RecordEntity
import com.shanshan.diary.data.RecordType
import com.shanshan.diary.data.isScheduledOn
import com.shanshan.diary.ui.AppViewModel
import com.shanshan.diary.ui.components.SectionTitle
import com.shanshan.diary.ui.components.softCard
import com.shanshan.diary.ui.theme.CardWhite
import com.shanshan.diary.ui.theme.Cocoa
import com.shanshan.diary.ui.theme.CocoaSoft
import com.shanshan.diary.ui.theme.Muted
import com.shanshan.diary.ui.theme.Pink
import com.shanshan.diary.ui.theme.PinkPale
import com.shanshan.diary.util.MonthFormatter
import com.shanshan.diary.util.monthGrid
import com.shanshan.diary.util.progress
import com.shanshan.diary.util.toLocalDateTime
import java.time.LocalDate

@Composable
fun CalendarScreen(viewModel: AppViewModel, onDate: (Long) -> Unit) {
    val records by viewModel.records.collectAsStateWithLifecycle()
    val supplements by viewModel.supplements.collectAsStateWithLifecycle()
    var monthEpoch by rememberSaveable { mutableLongStateOf(LocalDate.now().withDayOfMonth(1).toEpochDay()) }
    val month = LocalDate.ofEpochDay(monthEpoch)
    val days = remember(monthEpoch) { month.monthGrid() }
    val recordDates = remember(records) { records.groupBy { it.timestamp.toLocalDateTime().toLocalDate() } }

    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Icon(
                Icons.Rounded.ChevronLeft,
                contentDescription = "上个月",
                tint = Pink,
                modifier = Modifier
                    .size(38.dp)
                    .clickable { monthEpoch = month.minusMonths(1).toEpochDay() },
            )
            Text(month.format(MonthFormatter), fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Cocoa)
            Icon(
                Icons.Rounded.ChevronRight,
                contentDescription = "下个月",
                tint = Pink,
                modifier = Modifier
                    .size(38.dp)
                    .clickable { monthEpoch = month.plusMonths(1).toEpochDay() },
            )
        }

        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .softCard(30)
                .padding(horizontal = 10.dp, vertical = 18.dp),
        ) {
            Row(Modifier.fillMaxWidth()) {
                listOf("日", "一", "二", "三", "四", "五", "六").forEach {
                    Text(
                        it,
                        modifier = Modifier.weight(1f),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(PinkPale)
                    .padding(top = 14.dp),
            )
            LazyVerticalGrid(
                columns = GridCells.Fixed(7),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                userScrollEnabled = false,
                contentPadding = PaddingValues(vertical = 12.dp),
            ) {
                items(days) { date ->
                    CalendarDay(
                        date = date,
                        currentMonth = date.month == month.month,
                        isToday = date == LocalDate.now(),
                        records = recordDates[date].orEmpty(),
                        hasSupplement = supplements.any { it.isScheduledOn(date) },
                        onClick = { onDate(date.toEpochDay()) },
                    )
                }
            }
        }

        Row(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp)
                .softCard(24)
                .padding(horizontal = 14.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            LegendItem("●", "补剂")
            LegendItem("♡", "产检")
            LegendItem("▣", "症状")
            LegendItem("✎", "日记")
            LegendItem("♨", "饮食")
        }
    }
}

@Composable
private fun CalendarDay(
    date: LocalDate,
    currentMonth: Boolean,
    isToday: Boolean,
    records: List<RecordEntity>,
    hasSupplement: Boolean,
    onClick: () -> Unit,
) {
    Column(
        Modifier
            .height(78.dp)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier
                .size(38.dp)
                .then(
                    if (isToday) Modifier.background(Pink.copy(alpha = .18f), CircleShape)
                    else Modifier,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                "${date.dayOfMonth}",
                color = when {
                    isToday -> Pink
                    !currentMonth -> Muted.copy(alpha = .55f)
                    else -> Cocoa
                },
                fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                fontSize = 16.sp,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.height(20.dp)) {
            if (hasSupplement && currentMonth) EventGlyph("●")
            if (records.any { it.type == RecordType.CHECKUP }) EventGlyph("♡")
            if (records.any { it.type == RecordType.SYMPTOM }) EventGlyph("▣")
            if (records.any { it.type == RecordType.DIARY }) EventGlyph("✎")
            if (records.any { it.type == RecordType.FOOD }) EventGlyph("♨")
        }
    }
}

@Composable
private fun EventGlyph(text: String) {
    Text(text, color = Pink, fontSize = 10.sp, lineHeight = 10.sp)
}

@Composable
private fun LegendItem(icon: String, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(icon, color = Pink, fontSize = 20.sp)
        Text(label, color = Cocoa, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun DateDetailScreen(
    viewModel: AppViewModel,
    epochDay: Long,
    onBack: () -> Unit,
    onRecord: (RecordEntity) -> Unit,
    onAdd: () -> Unit,
) {
    val records by viewModel.records.collectAsStateWithLifecycle()
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val date = LocalDate.ofEpochDay(epochDay)
    val dayRecords = records.filter { it.timestamp.toLocalDateTime().toLocalDate() == date }
    val weight = dayRecords.firstOrNull { it.type == RecordType.WEIGHT }
    val mood = dayRecords.firstOrNull { it.type == RecordType.MOOD }
    val symptom = dayRecords.firstOrNull { it.type == RecordType.SYMPTOM }

    androidx.compose.foundation.lazy.LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            com.shanshan.diary.ui.components.AppTopBar(
                title = "${date.monthValue}月${date.dayOfMonth}日",
                subtitle = profile?.progress(date)?.label,
                onBack = onBack,
            )
        }
        item { SectionTitle("今日概览") }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OverviewCard("⚖", "体重", weight?.let { "${it.value ?: ""} ${it.unit ?: "kg"}" } ?: "未记录", Modifier.weight(1f))
                OverviewCard("🙂", "心情", mood?.title ?: "未记录", Modifier.weight(1f))
                OverviewCard("♡", "症状", symptom?.title ?: "未记录", Modifier.weight(1f))
            }
        }
        item { SectionTitle("今日记录", "全部 ›") }
        if (dayRecords.isEmpty()) {
            item {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .softCard(24)
                        .padding(28.dp),
                    contentAlignment = Alignment.Center,
                ) { Text("这一天还没有记录", color = CocoaSoft) }
            }
        } else {
            items(dayRecords.size) { index ->
                val record = dayRecords[index]
                RecordRow(record, onClick = { onRecord(record) })
            }
        }
        item {
            com.shanshan.diary.ui.components.GradientButton(
                "＋ 添加记录",
                onClick = onAdd,
                modifier = Modifier.padding(vertical = 10.dp),
            )
        }
    }
}

@Composable
private fun OverviewCard(icon: String, label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .height(145.dp)
            .softCard(22)
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(icon, fontSize = 28.sp)
        Text(label, color = Muted, fontSize = 13.sp, modifier = Modifier.padding(top = 10.dp))
        Text(value, fontWeight = FontWeight.Bold, fontSize = 15.sp, maxLines = 1)
    }
}
