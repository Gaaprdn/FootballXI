package com.fm27.manager.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fm27.manager.ui.theme.FMColors

fun parseHexColor(hex: String, fallback: Color = FMColors.Cyan): Color {
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (_: Exception) {
        fallback
    }
}

@Composable
fun ClubBadge(
    shortName: String,
    primaryHex: String,
    secondaryHex: String = "#FFFFFF",
    size: Dp = 36.dp
) {
    val bg = parseHexColor(primaryHex, FMColors.CardElevated)
    val borderCol = parseHexColor(secondaryHex, FMColors.TextPrimary).copy(alpha = 0.7f)
    val textCol = if ((bg.red * 0.299f + bg.green * 0.587f + bg.blue * 0.114f) > 0.6f) {
        Color(0xFF0B0F19)
    } else Color.White

    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(bg)
            .border(1.5.dp, borderCol, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = shortName.take(3),
            color = textCol,
            fontSize = (size.value * 0.28f).sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
fun RatingBadge(rating: Int, modifier: Modifier = Modifier) {
    val color = when {
        rating >= 85 -> FMColors.PitchGreen
        rating >= 78 -> FMColors.Cyan
        rating >= 70 -> FMColors.Gold
        else -> FMColors.TextSecondary
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.16f))
            .border(1.dp, color.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
            .padding(horizontal = 7.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = rating.toString(),
            color = color,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp
        )
    }
}

@Composable
fun FormPill(result: String) {
    val bg = when (result) {
        "W" -> FMColors.PitchGreen
        "D" -> FMColors.Gold
        else -> FMColors.Red
    }
    Box(
        modifier = Modifier
            .size(18.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = result,
            color = Color(0xFF0B0F19),
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
fun SectionHeader(title: String, subtitle: String? = null) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(
            text = title,
            color = FMColors.TextPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        if (!subtitle.isNullOrBlank()) {
            Text(
                text = subtitle,
                color = FMColors.TextSecondary,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
fun StatBox(label: String, value: String, accent: Color = FMColors.PitchGreen, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(FMColors.CardBg)
            .border(1.dp, FMColors.Border, RoundedCornerShape(12.dp))
            .padding(10.dp)
    ) {
        Text(text = label, color = FMColors.TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(2.dp))
        Text(text = value, color = accent, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
    }
}
