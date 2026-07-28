package com.shanshan.diary.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.BabyChangingStation
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Scale
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.annotation.DrawableRes
import com.shanshan.diary.R
import com.shanshan.diary.data.RecordType
import com.shanshan.diary.ui.theme.AppBackground
import com.shanshan.diary.ui.theme.Border
import com.shanshan.diary.ui.theme.CardWhite
import com.shanshan.diary.ui.theme.Cocoa
import com.shanshan.diary.ui.theme.CocoaSoft
import com.shanshan.diary.ui.theme.Muted
import com.shanshan.diary.ui.theme.Peach
import com.shanshan.diary.ui.theme.Pink
import com.shanshan.diary.ui.theme.PinkPale
import com.shanshan.diary.ui.theme.PinkSoft

val AppGradient = Brush.verticalGradient(listOf(AppBackground, Color(0xFFFFF4F0), AppBackground))
val PinkGradient = Brush.horizontalGradient(listOf(Color(0xFFFFAAA8), Pink))

fun Modifier.softCard(radius: Int = 28): Modifier =
    shadow(10.dp, RoundedCornerShape(radius.dp), ambientColor = Pink.copy(alpha = .18f))
        .clip(RoundedCornerShape(radius.dp))
        .background(CardWhite)
        .border(1.dp, Border.copy(alpha = .65f), RoundedCornerShape(radius.dp))

@Composable
fun AppTopBar(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
) {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        if (onBack != null) {
            Icon(
                Icons.Rounded.ArrowBackIosNew,
                contentDescription = "返回",
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size(28.dp)
                    .clickable(onClick = onBack),
                tint = Cocoa,
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.align(Alignment.Center)) {
            Text(title, fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Cocoa)
            subtitle?.let { Text(it, fontSize = 14.sp, color = CocoaSoft) }
        }
        action?.let {
            Box(Modifier.align(Alignment.CenterEnd)) { it() }
        }
    }
}

@Composable
fun SectionTitle(title: String, action: String? = null, onAction: (() -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(width = 5.dp, height = 22.dp)
                    .clip(CircleShape)
                    .background(Pink),
            )
            Spacer(Modifier.size(9.dp))
            Text(title, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Cocoa)
        }
        if (action != null) {
            Text(
                action,
                color = Pink,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable(enabled = onAction != null) { onAction?.invoke() },
            )
        }
    }
}

@Composable
fun GradientButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(60.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = Muted.copy(alpha = .3f),
        ),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(),
        shape = RoundedCornerShape(24.dp),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(60.dp)
                .background(if (enabled) PinkGradient else Brush.linearGradient(listOf(Muted, Muted))),
            contentAlignment = Alignment.Center,
        ) {
            Text(text, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun AppImage(resource: Int, modifier: Modifier = Modifier, contentScale: ContentScale = ContentScale.Crop) {
    Image(
        painter = painterResource(resource),
        contentDescription = null,
        modifier = modifier,
        contentScale = contentScale,
    )
}

@Composable
fun MascotImage(modifier: Modifier = Modifier) = AppImage(R.drawable.mascot_baby, modifier)

@Composable
fun FetusImage(
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    @DrawableRes resource: Int = R.drawable.fetus_growth,
) = AppImage(resource, modifier, contentScale)

enum class MainTab(val label: String, val icon: ImageVector) {
    HOME("首页", Icons.Rounded.Home),
    CALENDAR("日历", Icons.Rounded.CalendarMonth),
    RECORDS("记录", Icons.Rounded.EditNote),
    BABY("宝宝", Icons.Rounded.BabyChangingStation),
}

@Composable
fun BottomTabs(selected: MainTab, onSelected: (MainTab) -> Unit) {
    NavigationBar(
        containerColor = Color.White.copy(alpha = .98f),
        tonalElevation = 8.dp,
        modifier = Modifier.clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)),
    ) {
        MainTab.entries.forEach { tab ->
            NavigationBarItem(
                selected = selected == tab,
                onClick = { onSelected(tab) },
                icon = { Icon(tab.icon, contentDescription = tab.label) },
                label = { Text(tab.label, fontWeight = if (selected == tab) FontWeight.Bold else FontWeight.Normal) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Pink,
                    selectedTextColor = Pink,
                    indicatorColor = PinkSoft,
                    unselectedIconColor = Cocoa,
                    unselectedTextColor = Cocoa,
                ),
            )
        }
    }
}

@Composable
fun RecordTypeIcon(type: String, modifier: Modifier = Modifier) {
    val emoji = when (type) {
        RecordType.DIARY -> "✎"
        RecordType.FOOD -> "🍽"
        RecordType.WEIGHT -> "⚖"
        RecordType.MOOD -> "🙂"
        RecordType.SYMPTOM -> "♥"
        RecordType.CHECKUP -> "⚕"
        else -> "+"
    }
    Box(
        modifier
            .size(54.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(PinkPale),
        contentAlignment = Alignment.Center,
    ) {
        Text(emoji, fontSize = 26.sp, color = Pink)
    }
}

@Composable
fun SupplementIcon(modifier: Modifier = Modifier, emoji: String = "💊") {
    Box(
        modifier
            .size(54.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(PinkPale),
        contentAlignment = Alignment.Center,
    ) {
        Text(emoji.ifBlank { "💊" }, fontSize = 25.sp)
    }
}

@Composable
fun SelectionPill(text: String, selected: Boolean, onClick: () -> Unit) {
    val background by animateColorAsState(if (selected) PinkSoft else CardWhite, label = "pill")
    Surface(
        color = background,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, if (selected) Pink else Border),
        modifier = Modifier.clickable(onClick = onClick),
    ) {
        Text(
            text,
            color = if (selected) Pink else Cocoa,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
