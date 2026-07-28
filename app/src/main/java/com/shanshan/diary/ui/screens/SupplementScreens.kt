package com.shanshan.diary.ui.screens

import android.app.TimePickerDialog
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.core.content.ContextCompat
import com.shanshan.diary.data.RecordType
import com.shanshan.diary.data.DoseTime
import com.shanshan.diary.data.SupplementEntity
import com.shanshan.diary.data.SupplementToday
import com.shanshan.diary.data.doseTimes
import com.shanshan.diary.data.toDoseTimesJson
import com.shanshan.diary.ui.AppViewModel
import com.shanshan.diary.ui.components.AppTopBar
import com.shanshan.diary.ui.components.FetusImage
import com.shanshan.diary.ui.components.GradientButton
import com.shanshan.diary.ui.components.SelectionPill
import com.shanshan.diary.ui.components.SupplementIcon
import com.shanshan.diary.ui.components.softCard
import com.shanshan.diary.ui.theme.Border
import com.shanshan.diary.ui.theme.CardWhite
import com.shanshan.diary.ui.theme.Cocoa
import com.shanshan.diary.ui.theme.CocoaSoft
import com.shanshan.diary.ui.theme.Green
import com.shanshan.diary.ui.theme.Muted
import com.shanshan.diary.ui.theme.Orange
import com.shanshan.diary.ui.theme.Pink
import com.shanshan.diary.ui.theme.PinkPale
import com.shanshan.diary.ui.theme.PinkSoft
import com.shanshan.diary.util.DateTimeTextFormatter
import com.shanshan.diary.util.toLocalDateTime
import java.time.LocalDate

@Composable
fun SupplementListScreen(
    viewModel: AppViewModel,
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
) {
    val supplements by viewModel.supplements.collectAsStateWithLifecycle()
    val today by viewModel.todaySupplements.collectAsStateWithLifecycle()
    val completed = today.count { it.completed }
    val next = today.filterNot { it.completed }.minByOrNull { it.hour * 60 + it.minute }

    Column(Modifier.fillMaxSize()) {
        AppTopBar(
            title = "补剂管理",
            onBack = onBack,
            action = {
                Icon(
                    Icons.Rounded.Add,
                    contentDescription = "添加补剂",
                    tint = Pink,
                    modifier = Modifier
                        .size(34.dp)
                        .clickable { onEdit(0) },
                )
            },
        )
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .softCard(28)
                        .padding(22.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CompletionRing(completed, today.size, Modifier.size(132.dp))
                    Box(Modifier.padding(horizontal = 18.dp).width(1.dp).height(100.dp).background(Border))
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("◷  下次提醒", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        Text(
                            next?.let { "%02d:%02d".format(it.hour, it.minute) } ?: "--:--",
                            fontSize = 34.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 8.dp),
                        )
                        Text(next?.supplement?.name ?: "暂无待完成", color = Muted)
                    }
                }
            }
            if (supplements.isEmpty()) {
                item {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .softCard(28)
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text("💊", fontSize = 54.sp)
                        Text("还没有补剂计划", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text("添加后可按时提醒并记录完成状态", color = CocoaSoft)
                    }
                }
            } else {
                items(supplements, key = { it.id }) { item ->
                    SupplementManagementCard(
                        item,
                        onEdit = { onEdit(item.id) },
                        onToggle = { viewModel.toggleSupplement(item) },
                    )
                }
            }
            item {
                GradientButton("＋ 添加补剂", onClick = { onEdit(0) }, modifier = Modifier.padding(vertical = 6.dp))
            }
        }
    }
}

@Composable
private fun CompletionRing(done: Int, total: Int, modifier: Modifier = Modifier) {
    Box(modifier, contentAlignment = Alignment.Center) {
        androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
            drawArc(
                color = PinkSoft,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = androidx.compose.ui.graphics.drawscope.Stroke(12.dp.toPx()),
            )
            drawArc(
                color = Pink,
                startAngle = -90f,
                sweepAngle = if (total == 0) 0f else 360f * done / total,
                useCenter = false,
                style = androidx.compose.ui.graphics.drawscope.Stroke(12.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("今日已完成", fontSize = 13.sp)
            Text("$done/${total.coerceAtLeast(0)}", color = Pink, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SupplementManagementCard(
    item: SupplementEntity,
    onEdit: () -> Unit,
    onToggle: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .softCard(26)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SupplementIcon(Modifier.size(68.dp), item.icon)
        Column(
            Modifier
                .weight(1f)
                .padding(horizontal = 16.dp),
        ) {
            Text(item.name, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            val times = item.doseTimes()
            Text("◷ ${item.cycle}  ${times.joinToString("、") { it.label }}", color = Pink, fontSize = 14.sp)
            if (times.size > 1) {
                Text(
                    "每日 ${times.size} 次 · ${intervalSummary(times)}",
                    color = CocoaSoft,
                    fontSize = 12.sp,
                )
            }
            if (item.note.isNotBlank()) Text("备注：${item.note}", color = Muted, fontSize = 13.sp)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                Icons.Rounded.Edit,
                contentDescription = "编辑",
                modifier = Modifier
                    .size(25.dp)
                    .clickable(onClick = onEdit),
            )
            Switch(
                checked = item.enabled,
                onCheckedChange = { onToggle() },
                colors = SwitchDefaults.colors(
                    checkedTrackColor = Pink,
                    checkedThumbColor = Color.White,
                ),
            )
        }
    }
}

@Composable
fun SupplementEditorScreen(
    viewModel: AppViewModel,
    id: Long,
    onBack: () -> Unit,
) {
    var loaded by remember { mutableStateOf(id == 0L) }
    var name by rememberSaveable { mutableStateOf("") }
    var doseTimes by remember { mutableStateOf(listOf(DoseTime(7, 30))) }
    var cycle by rememberSaveable { mutableStateOf("每天") }
    var note by rememberSaveable { mutableStateOf("") }
    var enabled by rememberSaveable { mutableStateOf(true) }
    var icon by rememberSaveable { mutableStateOf("💊") }
    var createdEpochDay by remember {
        mutableStateOf(LocalDate.now().toEpochDay())
    }
    val context = LocalContext.current
    val notificationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) {}

    LaunchedEffect(id) {
        if (id != 0L) {
            viewModel.getSupplement(id)?.let {
                name = it.name
                doseTimes = it.doseTimes()
                cycle = it.cycle
                note = it.note
                enabled = it.enabled
                icon = it.icon
                createdEpochDay = it.createdEpochDay
            }
            loaded = true
        }
        if (
            Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    if (!loaded) return

    Column(Modifier.fillMaxSize()) {
        AppTopBar(
            title = if (id == 0L) "添加补剂" else "编辑补剂",
            onBack = onBack,
            action = {
                Text(
                    "保存",
                    color = Pink,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    modifier = Modifier.clickable(enabled = name.isNotBlank()) {
                        val times = doseTimes.distinct().sorted()
                        val first = times.first()
                        viewModel.saveSupplement(
                            SupplementEntity(
                                id = id,
                                name = name.trim(),
                                hour = first.hour,
                                minute = first.minute,
                                cycle = cycle,
                                note = note.trim(),
                                enabled = enabled,
                                icon = icon,
                                timesJson = times.toDoseTimesJson(),
                                createdEpochDay = createdEpochDay,
                            ),
                            onBack,
                        )
                    },
                )
            },
        )
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item { Text("信息图", fontSize = 20.sp, fontWeight = FontWeight.Bold) }
            item {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                        .softCard(28)
                        .background(Brush.linearGradient(listOf(CardWhite, PinkPale)))
                        .border(1.dp, PinkSoft, RoundedCornerShape(28.dp))
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(icon, fontSize = 70.sp)
                    Text("点击选择图标", color = Pink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Row(
                        Modifier
                            .padding(top = 14.dp)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        listOf("💊", "💉", "🧴", "🍬", "🌿").forEach {
                            Box(
                                Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(if (icon == it) PinkSoft else CardWhite)
                                    .clickable { icon = it },
                                contentAlignment = Alignment.Center,
                            ) { Text(it, fontSize = 22.sp) }
                        }
                    }
                }
            }
            item {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("名称") },
                    placeholder = { Text("请输入补剂名称") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(22.dp),
                )
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text("每日服用时间", fontWeight = FontWeight.Bold)
                            Text("每个时间都会单独提醒和记录", color = Muted, fontSize = 12.sp)
                        }
                        Text("共 ${doseTimes.size} 次", color = Pink, fontWeight = FontWeight.Bold)
                    }
                    doseTimes.forEachIndexed { index, dose ->
                        DoseTimeEditorRow(
                            index = index,
                            dose = dose,
                            previous = doseTimes.getOrNull(index - 1),
                            canDelete = doseTimes.size > 1,
                            onTime = {
                                TimePickerDialog(
                                    context,
                                    { _, h, m ->
                                        doseTimes = doseTimes
                                            .mapIndexed { itemIndex, item ->
                                                if (itemIndex == index) DoseTime(h, m) else item
                                            }
                                            .distinct()
                                            .sorted()
                                    },
                                    dose.hour,
                                    dose.minute,
                                    true,
                                ).show()
                            },
                            onDelete = {
                                doseTimes = doseTimes.filterIndexed { itemIndex, _ -> itemIndex != index }
                            },
                        )
                    }
                    if (doseTimes.size < 8) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(PinkPale)
                                .clickable {
                                    val last = doseTimes.last()
                                    val nextMinutes = (last.minutesOfDay + 4 * 60) % (24 * 60)
                                    doseTimes = (doseTimes + DoseTime(nextMinutes / 60, nextMinutes % 60))
                                        .distinct()
                                        .sorted()
                                }
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.Add, null, tint = Pink)
                            Text(" 添加服用时间", color = Pink, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            item {
                Column {
                    Text("提醒周期", fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf("每天", "工作日", "周末").forEach { option ->
                            SelectionPill(option, cycle == option) { cycle = option }
                        }
                    }
                }
            }
            item {
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("备注") },
                    placeholder = { Text("请输入备注（可选）") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    shape = RoundedCornerShape(22.dp),
                )
            }
            item {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .softCard(22)
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text("启用提醒", fontWeight = FontWeight.Bold)
                        Text("关闭后保留数据但不再通知", color = Muted, fontSize = 12.sp)
                    }
                    Switch(checked = enabled, onCheckedChange = { enabled = it }, colors = SwitchDefaults.colors(checkedTrackColor = Pink))
                }
            }
            if (id != 0L) {
                item {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(PinkPale)
                            .border(1.dp, Pink, RoundedCornerShape(22.dp))
                            .clickable { viewModel.deleteSupplement(id, onBack) },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(Icons.Rounded.DeleteOutline, null, tint = Pink)
                        Text(" 删除补剂", color = Pink, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun DoseTimeEditorRow(
    index: Int,
    dose: DoseTime,
    previous: DoseTime?,
    canDelete: Boolean,
    onTime: () -> Unit,
    onDelete: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .softCard(20)
            .clickable(onClick = onTime)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(PinkPale),
            contentAlignment = Alignment.Center,
        ) {
            Text("${index + 1}", color = Pink, fontWeight = FontWeight.Bold)
        }
        Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
            Text("第 ${index + 1} 次", fontWeight = FontWeight.Bold)
            previous?.let {
                Text(
                    "与上次间隔 ${formatInterval(dose.minutesOfDay - it.minutesOfDay)}",
                    color = Muted,
                    fontSize = 12.sp,
                )
            }
        }
        Text(dose.label, color = Pink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        if (canDelete) {
            Icon(
                Icons.Rounded.DeleteOutline,
                contentDescription = "删除该时间",
                tint = CocoaSoft,
                modifier = Modifier
                    .padding(start = 8.dp)
                    .size(24.dp)
                    .clickable(onClick = onDelete),
            )
        }
    }
}

private fun intervalSummary(times: List<DoseTime>): String =
    times.zipWithNext()
        .joinToString("、") { (first, second) ->
            formatInterval(second.minutesOfDay - first.minutesOfDay)
        }

private fun formatInterval(minutes: Int): String {
    val safe = minutes.coerceAtLeast(0)
    val hours = safe / 60
    val remainder = safe % 60
    return when {
        hours > 0 && remainder > 0 -> "${hours}小时${remainder}分钟"
        hours > 0 -> "${hours}小时"
        else -> "${remainder}分钟"
    }
}

@Composable
fun FormClickRow(label: String, value: String, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .softCard(22)
            .clickable(onClick = onClick)
            .padding(20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, fontWeight = FontWeight.Bold)
        Text(value, color = Cocoa)
    }
}

@Composable
fun DailyPlanScreen(viewModel: AppViewModel, onBack: () -> Unit, onAdd: () -> Unit) {
    val today by viewModel.todaySupplements.collectAsStateWithLifecycle()
    val records by viewModel.records.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableStateOf("补剂") }
    val date = LocalDate.now()

    Column(Modifier.fillMaxSize()) {
        AppTopBar(
            title = "今日计划",
            onBack = onBack,
            action = { Icon(Icons.Rounded.Add, "添加", tint = Pink, modifier = Modifier.size(34.dp).clickable(onClick = onAdd)) },
        )
        Row(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            listOf("补剂", "产检", "其他").forEach {
                Text(
                    it,
                    color = if (tab == it) Pink else Muted,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable { tab = it }
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                )
            }
        }
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text("今天", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "  ${date.monthValue}月${date.dayOfMonth}日  星期${"一二三四五六日"[date.dayOfWeek.value - 1]}",
                        color = Muted,
                    )
                }
            }
            when (tab) {
                "补剂" -> {
                    if (today.isEmpty()) item { PlanEmpty("今天还没有补剂计划") }
                    else items(today) { item -> DailyPlanSupplement(item) { viewModel.toggleSupplementCompleted(item) } }
                }
                "产检" -> {
                    val list = records.filter { it.type == RecordType.CHECKUP && it.timestamp.toLocalDateTime().toLocalDate() == date }
                    if (list.isEmpty()) item { PlanEmpty("今天没有产检计划") }
                    else items(list) { RecordRow(it) {} }
                }
                else -> {
                    val list = records.filter { it.type == RecordType.OTHER && it.timestamp.toLocalDateTime().toLocalDate() == date }
                    if (list.isEmpty()) item { PlanEmpty("今天没有其他计划") }
                    else items(list) { RecordRow(it) {} }
                }
            }
            item {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .softCard(28)
                        .background(Brush.horizontalGradient(listOf(CardWhite, PinkPale)))
                        .padding(22.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("💡 补剂小贴士", color = Pink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(18.dp))
                        Text("按时服用补剂，\n有助于宝宝健康成长哦～", fontSize = 16.sp, lineHeight = 28.sp)
                    }
                    FetusImage(Modifier.size(110.dp).clip(CircleShape))
                }
            }
        }
    }
}

@Composable
private fun DailyPlanSupplement(item: SupplementToday, onToggle: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .softCard(24)
            .clickable(onClick = onToggle)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SupplementIcon(Modifier.size(64.dp), item.supplement.icon)
        Column(Modifier.weight(1f).padding(start = 16.dp)) {
            Text(item.supplement.name, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text("%02d:%02d · 第 ${item.doseIndex + 1} 次".format(item.hour, item.minute), color = Muted, fontSize = 17.sp)
        }
        Text(if (item.completed) "已完成 ✓" else "待完成 ○", color = if (item.completed) Green else Orange, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun PlanEmpty(text: String) {
    Box(
        Modifier.fillMaxWidth().softCard(24).padding(28.dp),
        contentAlignment = Alignment.Center,
    ) { Text(text, color = CocoaSoft) }
}
