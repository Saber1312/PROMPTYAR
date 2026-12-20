package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val InterFontFamily = FontFamily(
    Font(R.font.inter, FontWeight.Normal),
    Font(R.font.inter, FontWeight.Medium),
    Font(R.font.inter, FontWeight.SemiBold),
    Font(R.font.inter, FontWeight.Bold)
)

val VazirmatnFontFamily = FontFamily(
    Font(R.font.vazirmatn, FontWeight.Normal),
    Font(R.font.vazirmatn, FontWeight.Medium),
    Font(R.font.vazirmatn, FontWeight.SemiBold),
    Font(R.font.vazirmatn, FontWeight.Bold)
)

val VazirmatnBoldFontFamily = FontFamily(
    Font(R.font.vazirmatn_bold, FontWeight.Normal),
    Font(R.font.vazirmatn_bold, FontWeight.Medium),
    Font(R.font.vazirmatn_bold, FontWeight.SemiBold),
    Font(R.font.vazirmatn_bold, FontWeight.Bold)
)

/**
 * Single centralized Persian font token used across all headings, body text,
 * brand wordmarks, and Persian prompt previews.
 *
 * Currently backed by real 700-weight Vazirmatn Bold (`vazirmatn_bold.ttf`)
 * with complete Persian glyph coverage (`پ، چ، ژ، گ`).
 *
 * Ready for licensed Yekan Bakh Bold drop-in:
 * 1. Upload `yekan_bakh_bold.ttf` into `app/src/main/res/font/`.
 * 2. Uncomment the family below and point `PersianFontFamily` to it:
 * ```kotlin
 * val YekanBakhBoldFontFamily = FontFamily(
 *     Font(R.font.yekan_bakh_bold, FontWeight.Normal),
 *     Font(R.font.yekan_bakh_bold, FontWeight.Medium),
 *     Font(R.font.yekan_bakh_bold, FontWeight.SemiBold),
 *     Font(R.font.yekan_bakh_bold, FontWeight.Bold)
 * )
 * val PersianFontFamily = YekanBakhBoldFontFamily
 * ```
 */
val PersianFontFamily = VazirmatnBoldFontFamily

val JetBrainsMonoFontFamily = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Normal),
    Font(R.font.jetbrains_mono, FontWeight.Medium)
)

fun promptYarTypography(isPersian: Boolean): Typography {
    val bodyFamily = if (isPersian) PersianFontFamily else InterFontFamily
    val displayFamily = if (isPersian) PersianFontFamily else InterFontFamily
    val lineHeightBoost = if (isPersian) 1.12f else 1.0f
    fun weight(defaultWeight: FontWeight): FontWeight =
        if (isPersian) FontWeight.Bold else defaultWeight

    return Typography(
        displaySmall = TextStyle(
            fontFamily = displayFamily,
            fontWeight = weight(FontWeight.Bold),
            fontSize = 30.sp,
            lineHeight = (36 * lineHeightBoost).sp,
            letterSpacing = if (isPersian) 0.sp else (-0.5).sp
        ),
        headlineMedium = TextStyle(
            fontFamily = displayFamily,
            fontWeight = weight(FontWeight.Bold),
            fontSize = 24.sp,
            lineHeight = (30 * lineHeightBoost).sp,
            letterSpacing = if (isPersian) 0.sp else (-0.3).sp
        ),
        headlineSmall = TextStyle(
            fontFamily = displayFamily,
            fontWeight = weight(FontWeight.SemiBold),
            fontSize = 20.sp,
            lineHeight = (26 * lineHeightBoost).sp,
            letterSpacing = 0.sp
        ),
        titleLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = weight(FontWeight.SemiBold),
            fontSize = 18.sp,
            lineHeight = (24 * lineHeightBoost).sp,
            letterSpacing = 0.sp
        ),
        titleMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = weight(FontWeight.SemiBold),
            fontSize = 15.sp,
            lineHeight = (21 * lineHeightBoost).sp,
            letterSpacing = if (isPersian) 0.sp else 0.15.sp
        ),
        titleSmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = weight(FontWeight.Medium),
            fontSize = 13.sp,
            lineHeight = (18 * lineHeightBoost).sp,
            letterSpacing = if (isPersian) 0.sp else 0.1.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = weight(FontWeight.Normal),
            fontSize = 15.sp,
            lineHeight = (23 * lineHeightBoost).sp,
            letterSpacing = if (isPersian) 0.sp else 0.25.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = weight(FontWeight.Normal),
            fontSize = 14.sp,
            lineHeight = (20 * lineHeightBoost).sp,
            letterSpacing = if (isPersian) 0.sp else 0.2.sp
        ),
        bodySmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = weight(FontWeight.Normal),
            fontSize = 12.sp,
            lineHeight = (17 * lineHeightBoost).sp,
            letterSpacing = if (isPersian) 0.sp else 0.2.sp
        ),
        labelLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = weight(FontWeight.SemiBold),
            fontSize = 14.sp,
            lineHeight = (18 * lineHeightBoost).sp,
            letterSpacing = if (isPersian) 0.sp else 0.1.sp
        ),
        labelMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = weight(FontWeight.Medium),
            fontSize = 12.sp,
            lineHeight = (16 * lineHeightBoost).sp,
            letterSpacing = if (isPersian) 0.sp else 0.3.sp
        ),
        labelSmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = weight(FontWeight.Medium),
            fontSize = 11.sp,
            lineHeight = (14 * lineHeightBoost).sp,
            letterSpacing = if (isPersian) 0.sp else 0.3.sp
        )
    )
}
