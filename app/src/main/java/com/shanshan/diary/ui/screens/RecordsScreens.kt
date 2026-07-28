package com.shanshan.diary.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shanshan.diary.data.RecordEntity
import com.shanshan.diary.data.RecordType
import com.shanshan.diary.ui.AppViewModel
import com.shanshan.diary.ui.components.RecordTypeIcon
import com.shanshan.diary.ui.components.SectionTitle
import com.shanshan.diary.ui.components.SelectionPill
import com.shanshan.diary.ui.components.softCard
import com.shanshan.diary.ui.theme.Cocoa
import com.shanshan.diary.ui.theme.CocoaSoft
import com.shanshan.diary.ui.theme.Muted
import com.shanshan.diary.ui.theme.Pink
import com.shanshan.diary.ui.theme.PinkPale
import com.shanshan.diary.util.DateTimeTextFormatter
import com.shanshan.diary.util.toLocalDateTime

private val RecordTabs = listOf(
    "全部" to null,
    "日记" to RecordType.DIARY,
    "饮食" to RecordType.FOOD,
    "体重" to RecordType.WEIGHT,
    "心情" to RecordType.MOOD,
    "症状" to RecordType.SYMPTOM,
    "检查" to RecordType.CHECKUP,
)

@Composable
fun RecordsScreen(
    viewModel: AppViewModel,
    onDiaryList: () -> Unit,
    onDiaryEdit: (Long) -> Unit,
    onDiaryDetail: (Long) -> Unit,
    onRecordEdit: (String, Long) -> Unit,
) {
    val records by viewModel.records.collectAsStateWithLifecycle()
    var selectedType by rememberSaveable { mutableStateOf<String?>(null) }
    var search by rememberSaveable { mutableStateOf("") }
    var searchVisible by rememberSaveable { mutableStateOf(false) }
    val filtered = records.filter {
        (selectedType == null || it.type == selectedType) &&
            (search.isBlank() || it.title.contains(search, true) || it.content.contains(search, true))
    }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Box(Modifier.fillMaxWidth()) {
                Text(
                    "记录",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = Cocoa,
                    modifier = Modifier.align(Alignment.Center),
                )
                Icon(
                    Icons.Rounded.Search,
                    contentDescription = "搜索",
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(29.dp)
                        .clickable { searchVisible = !searchVisible },
                )
            }
        }
        if (searchVisible) {
            item {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("搜索标题和内容") },
                    singleLine = true,
                    shape = RoundedCornerShape(22.dp),
                )
            }
        }
        item {
            Row(
                Modifier
                    .fillMaxWidth()
                    .softCard(24)
                    .horizontalScroll(rememberScrollState())
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                RecordTabs.forEach { (label, type) ->
                    SelectionPill(label, selectedType == type) { selectedType = type }
                }
            }
        }
        item {
            SectionTitle("快速创建")
            Spacer(Modifier.height(10.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                QuickCreate("✎", "写日记") { onDiaryEdit(0) }
                QuickCreate("🍽", "记饮食") { onRecordEdit(RecordType.FOOD, 0) }
                QuickCreate("⚖", "记录体重") { onRecordEdit(RecordType.WEIGHT, 0) }
                QuickCreate("🙂", "记录心情") { onRecordEdit(RecordType.MOOD, 0) }
                QuickCreate("♥", "记录症状") { onRecordEdit(RecordType.SYMPTOM, 0) }
                QuickCreate("⚕", "记录检查") { onRecordEdit(RecordType.CHECKUP, 0) }
            }
        }
        item { SectionTitle("最近记录", if (selectedType == RecordType.DIARY) "日记列表 ›" else "查看全部 ›", if (selectedType == RecordType.DIARY) onDiaryList else null) }
        if (filtered.isEmpty()) {
            item {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .softCard(24)
                        .padding(32.dp),
                    contentAlignment = Alignment.Center,
                ) { Text(if (search.isBlank()) "还没有记录，写下第一条吧" else "没有找到相关记录", color = CocoaSoft) }
            }
        } else {
            items(filtered.take(12), key = { it.id }) { record ->
                RecordRow(record) {
                    if (record.type == RecordType.DIARY) onDiaryDetail(record.id)
                    else onRecordEdit(record.type, record.id)
                }
            }
        }
        item {
            val days = records.map { it.timestamp.toLocalDateTime().toLocalDate() }.distinct().size
            Column(
                Modifier
                    .fillMaxWidth()
                    .softCard(28)
                    .padding(18.dp),
            ) {
                SectionTitle("记录统计")
                Spacer(Modifier.height(18.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    StatNumber(days, "记录天数")
                    StatNumber(records.size, "记录总数")
                    StatNumber(records.count { it.type == RecordType.DIARY }, "日记")
                    StatNumber(records.count { it.type == RecordType.FOOD }, "饮食")
                    StatNumber(records.count { it.type == RecordType.WEIGHT }, "体重")
                }
            }
        }
    }
}

@Composable
private fun QuickCreate(icon: String, label: String, onClick: () -> Unit) {
    Column(
        Modifier
            .width(104.dp)
            .height(116.dp)
            .softCard(22)
            .clickable(onClick = onClick)
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(icon, fontSize = 30.sp, color = Pink)
        Text(label, fontSize = 13.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 10.dp))
    }
}

@Composable
fun RecordRow(record: RecordEntity, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .softCard(24)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RecordTypeIcon(record.type)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(record.title, fontWeight = FontWeight.Bold, fontSize = 17.sp, maxLines = 1)
            val summary = when {
                record.content.isNotBlank() -> record.content
                record.value != null -> "${record.value} ${record.unit.orEmpty()}"
                else -> typeLabel(record.type)
            }
            Text(summary, color = Muted, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 13.sp)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(record.timestamp.toLocalDateTime().format(DateTimeTextFormatter), color = Muted, fontSize = 12.sp)
            Text("›", color = Pink, fontSize = 26.sp)
        }
    }
}

@Composable
private fun StatNumber(value: Int, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("$value", color = Pink, fontWeight = FontWeight.Bold, fontSize = 23.sp)
        Text(label, color = Cocoa, fontSize = 11.sp)
    }
}

fun typeLabel(type: String): String = when (type) {
    RecordType.DIARY -> "孕期日记"
    RecordType.FOOD -> "饮食记录"
    RecordType.WEIGHT -> "体重记录"
    RecordType.MOOD -> "心情记录"
    RecordType.SYMPTOM -> "症状记录"
    RecordType.CHECKUP -> "产检记录"
    else -> "其他记录"
}
