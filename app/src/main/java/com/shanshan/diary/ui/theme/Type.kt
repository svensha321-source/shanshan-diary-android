package com.shanshan.diary.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val Family = FontFamily.SansSerif

val ShanshanTypography = Typography(
    displayLarge = TextStyle(fontFamily = Family, fontWeight = FontWeight.Bold, fontSize = 42.sp, color = Cocoa),
    headlineLarge = TextStyle(fontFamily = Family, fontWeight = FontWeight.Bold, fontSize = 30.sp, color = Cocoa),
    headlineMedium = TextStyle(fontFamily = Family, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = Cocoa),
    titleLarge = TextStyle(fontFamily = Family, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Cocoa),
    titleMedium = TextStyle(fontFamily = Family, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, color = Cocoa),
    bodyLarge = TextStyle(fontFamily = Family, fontWeight = FontWeight.Normal, fontSize = 17.sp, color = Cocoa),
    bodyMedium = TextStyle(fontFamily = Family, fontWeight = FontWeight.Normal, fontSize = 15.sp, color = CocoaSoft),
    bodySmall = TextStyle(fontFamily = Family, fontWeight = FontWeight.Normal, fontSize = 13.sp, color = Muted),
    labelLarge = TextStyle(fontFamily = Family, fontWeight = FontWeight.SemiBold, fontSize = 15.sp),
    labelMedium = TextStyle(fontFamily = Family, fontWeight = FontWeight.Medium, fontSize = 13.sp),
)
