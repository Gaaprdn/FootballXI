package com.fm27.manager.ui.components

import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.fm27.manager.data.ClubLogos
import com.fm27.manager.ui.theme.FMColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun parseHexColor(hex: String, fallback: Color = FMColors.Cyan): Color {
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (_: Exception) {
        fallback
    }
}

/**
 * Renders the real club crest from Transfermarkt's CDN via Coil,
 * falling back seamlessly to a crisp shield crest with club colors & initials.
 */
@Composable
fun ClubBadge(
    shortName: String,
    primaryHex: String,
    secondaryHex: String = "#FFFFFF",
    size: Dp = 36.dp,
    clubId: String = ""
) {
    val logoUrl = if (clubId.isNotBlank()) ClubLogos.getLogoUrl(clubId) else null
    if (logoUrl != null) {
        SubcomposeAsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(logoUrl)
                .crossfade(true)
                .build(),
            contentDescription = shortName,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(size),
            loading = {
                FallbackClubShield(shortName, primaryHex, secondaryHex, size)
            },
            error = {
                FallbackClubShield(shortName, primaryHex, secondaryHex, size)
            }
        )
    } else {
        FallbackClubShield(shortName, primaryHex, secondaryHex, size)
    }
}

@Composable
private fun FallbackClubShield(
    shortName: String,
    primaryHex: String,
    secondaryHex: String,
    size: Dp
) {
    val bg = parseHexColor(primaryHex, FMColors.CardElevated)
    val borderCol = parseHexColor(secondaryHex, FMColors.TextPrimary).copy(alpha = 0.85f)
    val textCol = if ((bg.red * 0.299f + bg.green * 0.587f + bg.blue * 0.114f) > 0.6f) {
        Color(0xFF0A141E)
    } else Color.White

    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    listOf(bg, bg.copy(alpha = 0.78f))
                )
            )
            .border(1.5.dp, borderCol, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = shortName.take(3),
            color = textCol,
            fontSize = (size.value * 0.28f).sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1
        )
    }
}

@Composable
fun FMGlassCard(
    modifier: Modifier = Modifier,
    borderColor: Color = FMColors.Border,
    contentPadding: PaddingValues = PaddingValues(12.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xE8162A39),
                        Color(0xE80F1E29)
                    )
                )
            )
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .padding(contentPadding),
        content = content
    )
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
            .background(color.copy(alpha = 0.18f))
            .border(1.dp, color.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
            .padding(horizontal = 7.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = rating.toString(),
            color = color,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 12.sp
        )
    }
}

@Composable
fun FormPill(result: String, size: Dp = 18.dp) {
    val bg = when (result) {
        "W" -> FMColors.PitchGreen
        "D" -> FMColors.Gold
        else -> FMColors.Red
    }
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(4.dp))
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = result,
            color = Color(0xFF0A141E),
            fontSize = (size.value * 0.56f).sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
fun SectionHeader(title: String, subtitle: String? = null) {
    Column(modifier = Modifier.padding(vertical = 3.dp)) {
        Text(
            text = title,
            color = FMColors.TextPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
        if (!subtitle.isNullOrBlank()) {
            Text(
                text = subtitle,
                color = FMColors.TextSecondary,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
fun StatBox(label: String, value: String, accent: Color = FMColors.PitchGreen, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(FMColors.CardBg)
            .border(1.dp, FMColors.Border, RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Text(text = label, color = FMColors.TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Medium, maxLines = 1)
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            color = accent,
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Sleek horizontal attribute bar matching the Player Profile reference photo.
 */
@Composable
fun AttributeBar(
    label: String,
    value: Int,
    modifier: Modifier = Modifier
) {
    val fillFrac = (value / 100f).coerceIn(0.08f, 1f)
    val barColor = when {
        value >= 88 -> Color(0xFF14C68D)
        value >= 78 -> Color(0xFF1A9E8A)
        value >= 68 -> Color(0xFF287D8C)
        value >= 55 -> Color(0xFF8C7328)
        else -> Color(0xFF6B3A3E)
    }
    val numColor = when {
        value >= 88 -> Color(0xFF42F5B6)
        value >= 78 -> Color(0xFF6BE8D6)
        value >= 68 -> FMColors.TextPrimary
        value >= 55 -> FMColors.Gold
        else -> Color(0xFFFCA5A5)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(26.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFF152633))
            .border(0.75.dp, Color(0xFF2A4658), RoundedCornerShape(6.dp))
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(fillFrac)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            barColor.copy(alpha = 0.25f),
                            barColor.copy(alpha = 0.85f)
                        )
                    )
                )
        )
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                color = FMColors.TextPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value.toString(),
                color = numColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

/**
 * Gold-bordered hexagonal badge for OVR ratings on the Player Profile screen.
 */
@Composable
fun HexOvrBadge(
    rating: Int,
    size: Dp = 50.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = this.size.minDimension / 2f
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val path = Path()
            for (i in 0..5) {
                val angle = (PI / 3.0 * i - PI / 2.0)
                val x = cx + (r * 0.94f) * cos(angle).toFloat()
                val y = cy + (r * 0.94f) * sin(angle).toFloat()
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            drawPath(
                path = path,
                brush = Brush.verticalGradient(listOf(Color(0xFF19455A), Color(0xFF0E2634)))
            )
            drawPath(
                path = path,
                brush = Brush.verticalGradient(listOf(Color(0xFFF3D170), Color(0xFFB58A2F))),
                style = Stroke(width = 4.5f)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "OVR",
                color = FMColors.Gold,
                fontSize = (size.value * 0.17f).sp,
                fontWeight = FontWeight.Bold,
                lineHeight = (size.value * 0.19f).sp
            )
            Text(
                text = rating.toString(),
                color = Color.White,
                fontSize = (size.value * 0.34f).sp,
                fontWeight = FontWeight.Black,
                lineHeight = (size.value * 0.36f).sp
            )
        }
    }
}

/**
 * Horizontal 2D football pitch (goals on left & right) matching the Match Gameplay reference photo.
 */
@Composable
fun HorizontalPitchCanvas(
    modifier: Modifier = Modifier.fillMaxSize(),
    compact: Boolean = false
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stripes = if (compact) 8 else 12
        val stripeW = w / stripes
        for (i in 0 until stripes) {
            drawRect(
                color = if (i % 2 == 0) Color(0xFF28712F) else Color(0xFF328238),
                topLeft = Offset(i * stripeW, 0f),
                size = Size(stripeW + 1f, h)
            )
        }
        // Subtle vignette edge
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(Color.Transparent, Color(0x40051209)),
                center = Offset(w / 2f, h / 2f),
                radius = w * 0.72f
            )
        )

        val padX = if (compact) w * 0.05f else w * 0.045f
        val padY = if (compact) h * 0.06f else h * 0.065f
        val pitchW = w - padX * 2f
        val pitchH = h - padY * 2f
        val lineColor = Color.White.copy(alpha = if (compact) 0.55f else 0.78f)
        val strokeW = if (compact) 1.5f else 2.6f
        val stroke = Stroke(width = strokeW)

        // Outer boundary
        drawRect(lineColor, topLeft = Offset(padX, padY), size = Size(pitchW, pitchH), style = stroke)
        // Halfway line
        drawLine(lineColor, Offset(w / 2f, padY), Offset(w / 2f, h - padY), strokeWidth = strokeW)
        // Center circle & spot
        val centerR = pitchH * 0.21f
        drawCircle(lineColor, radius = centerR, center = Offset(w / 2f, h / 2f), style = stroke)
        drawCircle(lineColor, radius = if (compact) 2.5f else 4f, center = Offset(w / 2f, h / 2f))

        // Penalty boxes (left & right)
        val penW = pitchW * 0.16f
        val penH = pitchH * 0.56f
        val penY = padY + (pitchH - penH) / 2f
        drawRect(lineColor, Offset(padX, penY), Size(penW, penH), style = stroke)
        drawRect(lineColor, Offset(w - padX - penW, penY), Size(penW, penH), style = stroke)

        // 6-yard boxes
        val sixW = pitchW * 0.055f
        val sixH = pitchH * 0.28f
        val sixY = padY + (pitchH - sixH) / 2f
        drawRect(lineColor, Offset(padX, sixY), Size(sixW, sixH), style = stroke)
        drawRect(lineColor, Offset(w - padX - sixW, sixY), Size(sixW, sixH), style = stroke)

        // Penalty spots & arcs
        if (!compact) {
            drawCircle(lineColor, radius = 3.5f, center = Offset(padX + pitchW * 0.11f, h / 2f))
            drawCircle(lineColor, radius = 3.5f, center = Offset(w - padX - pitchW * 0.11f, h / 2f))
            drawArc(
                color = lineColor,
                startAngle = -52f,
                sweepAngle = 104f,
                useCenter = false,
                topLeft = Offset(padX + pitchW * 0.11f - centerR * 0.65f, h / 2f - centerR * 0.65f),
                size = Size(centerR * 1.3f, centerR * 1.3f),
                style = stroke
            )
            drawArc(
                color = lineColor,
                startAngle = 128f,
                sweepAngle = 104f,
                useCenter = false,
                topLeft = Offset(w - padX - pitchW * 0.11f - centerR * 0.65f, h / 2f - centerR * 0.65f),
                size = Size(centerR * 1.3f, centerR * 1.3f),
                style = stroke
            )
            // Goals with simple net mesh
            val goalW = padX * 0.58f
            val goalH = pitchH * 0.20f
            val goalY = padY + (pitchH - goalH) / 2f
            drawRoundRect(
                color = Color.White.copy(alpha = 0.20f),
                topLeft = Offset(padX - goalW, goalY),
                size = Size(goalW, goalH),
                cornerRadius = CornerRadius(3f, 3f)
            )
            drawRect(lineColor, Offset(padX - goalW, goalY), Size(goalW, goalH), style = Stroke(2f))
            drawRoundRect(
                color = Color.White.copy(alpha = 0.20f),
                topLeft = Offset(w - padX, goalY),
                size = Size(goalW, goalH),
                cornerRadius = CornerRadius(3f, 3f)
            )
            drawRect(lineColor, Offset(w - padX, goalY), Size(goalW, goalH), style = Stroke(2f))
        }
    }
}
