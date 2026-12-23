package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppSettings
import com.example.data.model.ArabicScript
import com.example.data.model.Ayah
import com.example.data.model.ThemeMode
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AmiriQuranFontFamily
import com.example.ui.theme.ScheherazadeNewFontFamily
import com.example.ui.util.TajweedParser
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun isAppInDarkTheme(themeMode: ThemeMode): Boolean {
    return when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
}

/**
 * Eight-pointed Rub el Hizb geometric emblem framing a Surah or Ayah number.
 */
@Composable
fun SurahNumberEmblem(
    number: Int,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    tint: Color = MaterialTheme.colorScheme.primary
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val outerR = minOf(cx, cy) * 0.94f
            val innerR = outerR * 0.72f
            val path = Path()
            val points = 16
            for (i in 0 until points) {
                val angle = (i * 2 * PI / points) - (PI / 2)
                val r = if (i % 2 == 0) outerR else innerR
                val x = cx + (r * cos(angle)).toFloat()
                val y = cy + (r * sin(angle)).toFloat()
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            drawPath(path, color = tint.copy(alpha = 0.08f))
            drawPath(path, color = tint.copy(alpha = 0.65f), style = Stroke(width = 1.4.dp.toPx()))
        }
        Text(
            text = number.toString(),
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = if (number >= 100) 11.sp else 12.5.sp
            ),
            color = tint
        )
    }
}

@Composable
fun BismillahBanner(
    modifier: Modifier = Modifier,
    arabicScript: ArabicScript = ArabicScript.UTHMANI
) {
    val font = if (arabicScript == ArabicScript.UTHMANI) AmiriQuranFontFamily else ScheherazadeNewFontFamily
    val gold = MaterialTheme.colorScheme.secondary
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HorizontalDivider(modifier = Modifier.weight(1f), color = gold.copy(alpha = 0.3f))
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(gold.copy(alpha = 0.6f), shape = RoundedCornerShape(2.dp))
            )
            HorizontalDivider(modifier = Modifier.weight(1f), color = gold.copy(alpha = 0.3f))
        }
        Spacer(modifier = Modifier.height(10.dp))
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Text(
                text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                fontFamily = font,
                fontSize = 26.sp,
                lineHeight = 46.sp,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HorizontalDivider(modifier = Modifier.weight(1f), color = gold.copy(alpha = 0.3f))
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(gold.copy(alpha = 0.6f), shape = RoundedCornerShape(2.dp))
            )
            HorizontalDivider(modifier = Modifier.weight(1f), color = gold.copy(alpha = 0.3f))
        }
    }
}

@Composable
fun ArabicAyahText(
    ayah: Ayah,
    settings: AppSettings,
    modifier: Modifier = Modifier,
    fontSizeOverride: Float? = null,
    textAlign: TextAlign = TextAlign.End
) {
    val isDark = isAppInDarkTheme(settings.themeMode)
    val defaultColor = MaterialTheme.colorScheme.onSurface
    val fontSize = (fontSizeOverride ?: settings.arabicFontSizeSp).sp
    val lineHeight = fontSize * (if (settings.arabicScript == ArabicScript.UTHMANI) 1.95f else 1.85f)

    val fontFamily = when (settings.arabicScript) {
        ArabicScript.UTHMANI -> AmiriQuranFontFamily
        ArabicScript.INDOPAK -> ScheherazadeNewFontFamily
    }

    val annotated = remember(ayah.globalIndex, settings.arabicScript, settings.tajweedEnabled, isDark, defaultColor) {
        if (settings.tajweedEnabled) {
            TajweedParser.parseTajweed(ayah.tajweedText, isDarkTheme = isDark, defaultColor = defaultColor)
        } else {
            null
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        if (annotated != null) {
            Text(
                text = annotated,
                fontFamily = if (settings.arabicScript == ArabicScript.INDOPAK) ScheherazadeNewFontFamily else AmiriFontFamily,
                fontSize = fontSize,
                lineHeight = lineHeight,
                textAlign = textAlign,
                modifier = modifier.fillMaxWidth()
            )
        } else {
            val plainText = when (settings.arabicScript) {
                ArabicScript.UTHMANI -> ayah.uthmaniText
                ArabicScript.INDOPAK -> ayah.indopakText
            }
            Text(
                text = plainText,
                fontFamily = fontFamily,
                fontSize = fontSize,
                lineHeight = lineHeight,
                color = defaultColor,
                textAlign = textAlign,
                modifier = modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun ArabicSurahTitle(
    arabicName: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Text(
            text = arabicName,
            fontFamily = AmiriFontFamily,
            fontSize = 21.sp,
            lineHeight = 30.sp,
            color = color,
            modifier = modifier
        )
    }
}

@Composable
fun SubtleIslamicCornerDivider(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.outlineVariant
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
    ) {
        drawLine(
            color = color,
            start = Offset(0f, size.height / 2f),
            end = Offset(size.width, size.height / 2f),
            strokeWidth = size.height
        )
    }
}
