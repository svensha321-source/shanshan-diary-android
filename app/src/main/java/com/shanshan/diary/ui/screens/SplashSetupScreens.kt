package com.shanshan.diary.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shanshan.diary.data.ProfileEntity
import com.shanshan.diary.ui.AppViewModel
import com.shanshan.diary.ui.components.AppTopBar
import com.shanshan.diary.ui.components.GradientButton
import com.shanshan.diary.ui.components.MascotImage
import com.shanshan.diary.ui.components.SelectionPill
import com.shanshan.diary.ui.components.softCard
import com.shanshan.diary.ui.theme.Cocoa
import com.shanshan.diary.ui.theme.CocoaSoft
import com.shanshan.diary.ui.theme.Pink
import com.shanshan.diary.ui.theme.PinkSoft
import com.shanshan.diary.util.FullDateFormatter
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@Composable
fun SplashScreen(onStart: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 34.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.weight(.9f))
        MascotImage(
            Modifier
                .size(180.dp)
                .clip(RoundedCornerShape(45.dp)),
        )
        Spacer(Modifier.height(28.dp))
        Text("珊珊日记", fontSize = 42.sp, fontWeight = FontWeight.Bold, color = Cocoa)
        Text("记录我们重要的每一天", fontSize = 21.sp, color = CocoaSoft, modifier = Modifier.padding(top = 14.dp))
        Spacer(Modifier.height(70.dp))
        GradientButton("开始记录", onStart)
        Spacer(Modifier.height(60.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Box(Modifier.size(12.dp).clip(CircleShape).background(Pink))
            Box(Modifier.size(12.dp).clip(CircleShape).background(PinkSoft))
        }
        Spacer(Modifier.weight(1.1f))
        Text(
            "所有内容仅保存在你的手机中",
            color = CocoaSoft,
            fontSize = 13.sp,
            modifier = Modifier.padding(bottom = 26.dp),
        )
    }
}

@Composable
fun ProfileSetupScreen(
    viewModel: AppViewModel,
    existing: ProfileEntity?,
    onDone: () -> Unit,
    onBack: (() -> Unit)?,
) {
    var motherName by rememberSaveable { mutableStateOf(existing?.motherName ?: "") }
    var babyName by rememberSaveable { mutableStateOf(existing?.babyName ?: "") }
    var useLastPeriod by rememberSaveable { mutableStateOf(existing?.setupMode == "last_period") }
    var selectedDate by remember {
        mutableStateOf(
            existing?.let {
                LocalDate.ofEpochDay(if (useLastPeriod) it.lastPeriodEpochDay ?: it.dueDateEpochDay - 280 else it.dueDateEpochDay)
            } ?: LocalDate.now().plusDays(236),
        )
    }
    var showPicker by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        AppTopBar(
            title = if (existing == null) "开始记录" else "孕期资料",
            subtitle = "用日期自动计算孕周",
            onBack = onBack,
        )
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .softCard()
                    .padding(22.dp),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    MascotImage(Modifier.size(105.dp).clip(RoundedCornerShape(30.dp)))
                    Text(
                        "欢迎来到珊珊日记",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Cocoa,
                        modifier = Modifier.padding(top = 14.dp),
                    )
                    Text("这些信息可以随时在“宝宝”页修改", color = CocoaSoft, fontSize = 14.sp)
                }
            }

            OutlinedTextField(
                value = motherName,
                onValueChange = { motherName = it },
                label = { Text("妈妈称呼") },
                placeholder = { Text("例如：珊珊") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
            )
            OutlinedTextField(
                value = babyName,
                onValueChange = { babyName = it },
                label = { Text("宝宝昵称") },
                placeholder = { Text("例如：小星星") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
            )

            Text("孕周计算方式", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SelectionPill("预产期", !useLastPeriod) { useLastPeriod = false }
                SelectionPill("末次月经日期", useLastPeriod) { useLastPeriod = true }
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .softCard(22)
                    .clickable { showPicker = true }
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(if (useLastPeriod) "末次月经日期" else "预产期", color = CocoaSoft)
                    Text(selectedDate.format(FullDateFormatter), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
                Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = Pink)
            }
            Text(
                if (useLastPeriod) "将按 280 天自动推算预产期" else "将从预产期反推当前孕周",
                color = CocoaSoft,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        GradientButton(
            text = "保存并进入",
            onClick = {
                viewModel.saveProfile(motherName, babyName, selectedDate, useLastPeriod, onDone)
            },
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 18.dp),
        )
    }

    if (showPicker) {
        val initial = selectedDate.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()
        val state = rememberDatePickerState(initialSelectedDateMillis = initial)
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let {
                        selectedDate = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()
                    }
                    showPicker = false
                }) { Text("确定") }
            },
            dismissButton = { TextButton(onClick = { showPicker = false }) { Text("取消") } },
        ) {
            DatePicker(state)
        }
    }
}
