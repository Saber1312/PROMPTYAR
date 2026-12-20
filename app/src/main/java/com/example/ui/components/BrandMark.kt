package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BrandMint
import com.example.ui.theme.BrandPurple
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.PersianFontFamily

enum class BrandMarkVariant {
    LIGHT,
    DARK,
    MONOCHROME,
    COMPACT
}

/**
 * Custom geometric architectural chevron + structured bars monogram for PROMPTYAR.
 * Deliberately avoids robot, brain, or lightbulb clichés.
 */
@Composable
fun PromptyarGlyph(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
    variant: BrandMarkVariant = BrandMarkVariant.LIGHT,
    tint: Color = MaterialTheme.colorScheme.onSurface
) {
    val primaryStroke = when (variant) {
        BrandMarkVariant.LIGHT -> BrandPurple
        BrandMarkVariant.DARK -> Color(0xFF9580FA)
        BrandMarkVariant.MONOCHROME -> tint
        BrandMarkVariant.COMPACT -> MaterialTheme.colorScheme.primary
    }
    val accentDot = when (variant) {
        BrandMarkVariant.MONOCHROME -> tint
        else -> BrandMint
    }

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = Stroke(width = w * 0.11f, cap = StrokeCap.Square, join = StrokeJoin.Miter)

        val chevron = Path().apply {
            moveTo(w * 0.14f, h * 0.56f)
            lineTo(w * 0.50f, h * 0.20f)
            lineTo(w * 0.86f, h * 0.56f)
        }
        drawPath(path = chevron, color = primaryStroke, style = stroke)

        val innerCut = Path().apply {
            moveTo(w * 0.30f, h * 0.58f)
            lineTo(w * 0.50f, h * 0.41f)
            lineTo(w * 0.70f, h * 0.58f)
        }
        drawPath(
            path = innerCut,
            color = primaryStroke.copy(alpha = 0.72f),
            style = Stroke(width = w * 0.08f, cap = StrokeCap.Square, join = StrokeJoin.Miter)
        )

        drawRect(
            color = accentDot,
            topLeft = Offset(w * 0.44f, h * 0.55f),
            size = Size(w * 0.12f, h * 0.12f)
        )
        drawRect(
            color = primaryStroke,
            topLeft = Offset(w * 0.22f, h * 0.75f),
            size = Size(w * 0.56f, h * 0.08f)
        )
        drawRect(
            color = primaryStroke.copy(alpha = 0.55f),
            topLeft = Offset(w * 0.28f, h * 0.87f),
            size = Size(w * 0.44f, h * 0.06f)
        )
    }
}

@Composable
fun PromptyarWordmark(
    modifier: Modifier = Modifier,
    variant: BrandMarkVariant = BrandMarkVariant.LIGHT,
    showDescriptor: Boolean = true,
    showPersianPair: Boolean = true
) {
    val textColor = when (variant) {
        BrandMarkVariant.LIGHT -> Color(0xFF111827)
        BrandMarkVariant.DARK -> Color(0xFFF8FAFC)
        BrandMarkVariant.MONOCHROME -> MaterialTheme.colorScheme.onSurface
        BrandMarkVariant.COMPACT -> MaterialTheme.colorScheme.onSurface
    }
    val subtleColor = textColor.copy(alpha = 0.62f)
    val glyphSize = if (variant == BrandMarkVariant.COMPACT) 26.dp else 36.dp

    val isFa = com.example.core.i18n.appStrings().isPersian
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        PromptyarGlyph(size = glyphSize, variant = variant, tint = textColor)
        Spacer(modifier = Modifier.width(if (variant == BrandMarkVariant.COMPACT) 8.dp else 12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (isFa) "پرامپت‌یار" else "PROMPTYAR",
                    fontFamily = if (isFa) PersianFontFamily else InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (variant == BrandMarkVariant.COMPACT) 16.sp else 21.sp,
                    letterSpacing = if (isFa) 0.sp else 1.4.sp,
                    color = textColor
                )
                if (showPersianPair && variant != BrandMarkVariant.COMPACT) {
                    Text(
                        text = if (isFa) "PROMPTYAR" else "پرامپت‌یار",
                        fontFamily = if (isFa) InterFontFamily else PersianFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (isFa) 12.sp else 15.sp,
                        letterSpacing = if (isFa) 1.2.sp else 0.sp,
                        color = if (variant == BrandMarkVariant.MONOCHROME) subtleColor else BrandPurple
                    )
                }
            }
            if (showDescriptor && variant != BrandMarkVariant.COMPACT) {
                Text(
                    text = if (isFa) "استودیو مهندسی پرامپت هوش مصنوعی" else "AI PROMPT ENGINEERING STUDIO",
                    fontFamily = if (isFa) PersianFontFamily else InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (isFa) 10.5.sp else 9.5.sp,
                    letterSpacing = if (isFa) 0.sp else 1.6.sp,
                    color = subtleColor
                )
            }
        }
    }
}
