package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CandleFlameInner
import com.example.ui.theme.CandleFlameOuter
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepPlum
import com.example.ui.theme.IvoryWhite
import com.example.ui.theme.PacificoFamily
import com.example.ui.theme.PastelPink
import com.example.ui.theme.PearlWhite
import com.example.ui.theme.RichGold
import com.example.ui.theme.RosePink
import com.example.ui.theme.RoyalAmethyst
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun BirthdayCake3D(
    recipientName: String,
    candlesLit: Boolean,
    modifier: Modifier = Modifier,
    cakeHeight: Dp = 285.dp,
    showNameBanner: Boolean = true
) {
    val infiniteTransition = rememberInfiniteTransition(label = "cake_anim")
    val flickerPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "flame_flicker"
    )
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )

    val flameScale by animateFloatAsState(
        targetValue = if (candlesLit) 1f else 0f,
        animationSpec = if (candlesLit) spring(dampingRatio = 0.65f) else tween(420, easing = FastOutSlowInEasing),
        label = "flame_scale"
    )

    val smokeProgress = remember { Animatable(0f) }
    LaunchedEffect(candlesLit) {
        if (!candlesLit) {
            smokeProgress.snapTo(0f)
            smokeProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1600, easing = FastOutSlowInEasing)
            )
        } else {
            smokeProgress.snapTo(0f)
        }
    }

    val dripPath = remember { Path() }
    val outerFlamePath = remember { Path() }
    val innerFlamePath = remember { Path() }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(cakeHeight),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val baseBottom = size.height * 0.90f

            // Soft floor shadow under pedestal
            drawOval(
                color = Color(0x284A154B),
                topLeft = Offset(cx - size.width * 0.36f, baseBottom - size.height * 0.01f),
                size = Size(size.width * 0.72f, size.height * 0.09f)
            )

            // Pedestal stem
            val stemW = size.width * 0.14f
            val stemH = size.height * 0.085f
            val stemTop = baseBottom - stemH
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color(0xFFC49A2C), ChampagneGold, Color(0xFFD4AF37), Color(0xFF9E7714)),
                    startX = cx - stemW / 2f,
                    endX = cx + stemW / 2f
                ),
                topLeft = Offset(cx - stemW / 2f, stemTop),
                size = Size(stemW, stemH)
            )

            // Pedestal foot
            drawOval(
                brush = Brush.linearGradient(
                    colors = listOf(ChampagneGold, RichGold, Color(0xFFB38824))
                ),
                topLeft = Offset(cx - size.width * 0.16f, baseBottom - size.height * 0.03f),
                size = Size(size.width * 0.32f, size.height * 0.055f)
            )

            // Pedestal plate
            val plateW = size.width * 0.72f
            val plateH = size.height * 0.095f
            val plateTop = stemTop - plateH * 0.45f
            drawOval(
                color = Color(0xFFB38824),
                topLeft = Offset(cx - plateW / 2f, plateTop + 5f),
                size = Size(plateW, plateH)
            )
            drawOval(
                brush = Brush.linearGradient(
                    colors = listOf(PearlWhite, ChampagneGold, RichGold)
                ),
                topLeft = Offset(cx - plateW / 2f, plateTop),
                size = Size(plateW, plateH)
            )

            // Tier 1 (Bottom - Pastel Lavender Purple)
            val t1W = size.width * 0.60f
            val t1H = size.height * 0.21f
            val t1Bottom = plateTop + plateH * 0.45f
            val t1Top = t1Bottom - t1H
            draw3DTier(
                cx = cx,
                topY = t1Top,
                width = t1W,
                height = t1H,
                ellipseH = size.height * 0.068f,
                bodyBrush = Brush.horizontalGradient(
                    colors = listOf(Color(0xFFB478D4), Color(0xFFE3C2FA), Color(0xFFCE93D8), Color(0xFF9C59C4)),
                    startX = cx - t1W / 2f,
                    endX = cx + t1W / 2f
                ),
                topColor = Color(0xFFEFDDFD),
                dripColor = PearlWhite,
                pearlColor = ChampagneGold,
                dripPath = dripPath
            )

            // Tier 2 (Middle - Pastel Blush Pink)
            val t2W = size.width * 0.46f
            val t2H = size.height * 0.18f
            val t2Bottom = t1Top + size.height * 0.015f
            val t2Top = t2Bottom - t2H
            draw3DTier(
                cx = cx,
                topY = t2Top,
                width = t2W,
                height = t2H,
                ellipseH = size.height * 0.056f,
                bodyBrush = Brush.horizontalGradient(
                    colors = listOf(Color(0xFFEB8BB0), Color(0xFFFFD8E6), Color(0xFFF8BBD0), Color(0xFFD86B95)),
                    startX = cx - t2W / 2f,
                    endX = cx + t2W / 2f
                ),
                topColor = Color(0xFFFFEBF2),
                dripColor = ChampagneGold,
                pearlColor = PearlWhite,
                dripPath = dripPath
            )

            // Tier 3 (Top - Creamy Ivory White with Rose & Gold Ribbon)
            val t3W = size.width * 0.33f
            val t3H = size.height * 0.155f
            val t3Bottom = t2Top + size.height * 0.012f
            val t3Top = t3Bottom - t3H
            draw3DTier(
                cx = cx,
                topY = t3Top,
                width = t3W,
                height = t3H,
                ellipseH = size.height * 0.046f,
                bodyBrush = Brush.horizontalGradient(
                    colors = listOf(Color(0xFFEEDCC8), PearlWhite, IvoryWhite, Color(0xFFE3C9B2)),
                    startX = cx - t3W / 2f,
                    endX = cx + t3W / 2f
                ),
                topColor = PearlWhite,
                dripColor = PastelPink,
                pearlColor = RichGold,
                dripPath = dripPath
            )

            // Gold ribbon band at base of top tier
            val ribbonH = size.height * 0.024f
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(RichGold, ChampagneGold, RichGold)
                ),
                topLeft = Offset(cx - t3W / 2f, t3Bottom - ribbonH * 0.7f),
                size = Size(t3W, ribbonH),
                cornerRadius = CornerRadius(12f, 12f)
            )

            // 5 Candles arranged in a 3D arc on top of Tier 3
            val candleOffsets = listOf(-0.34f, -0.17f, 0f, 0.17f, 0.34f)
            val candlePalette = listOf(
                RosePink to ChampagneGold,
                RoyalAmethyst to PearlWhite,
                RichGold to PearlWhite,
                RosePink to com.example.ui.theme.LavenderPurple,
                RoyalAmethyst to ChampagneGold
            )

            candleOffsets.forEachIndexed { idx, relX ->
                val candleX = cx + t3W * relX
                val arcDip = (1f - (relX * relX * 4f)).coerceIn(0f, 1f) * size.height * 0.012f
                val candleBaseY = t3Top + size.height * 0.018f + arcDip
                val candleW = size.width * 0.025f
                val candleH = size.height * 0.135f
                val candleTopY = candleBaseY - candleH
                val (cColor, stripeColor) = candlePalette[idx]

                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(cColor, Color.White.copy(alpha = 0.85f), cColor),
                        startX = candleX - candleW / 2f,
                        endX = candleX + candleW / 2f
                    ),
                    topLeft = Offset(candleX - candleW / 2f, candleTopY),
                    size = Size(candleW, candleH),
                    cornerRadius = CornerRadius(6f, 6f)
                )

                for (s in 0..2) {
                    val sy = candleTopY + candleH * (0.22f + s * 0.26f)
                    drawLine(
                        color = stripeColor.copy(alpha = 0.85f),
                        start = Offset(candleX - candleW * 0.42f, sy),
                        end = Offset(candleX + candleW * 0.42f, sy - candleH * 0.09f),
                        strokeWidth = 3f,
                        cap = StrokeCap.Round
                    )
                }

                val wickTopY = candleTopY - size.height * 0.022f
                drawLine(
                    color = DeepPlum,
                    start = Offset(candleX, candleTopY),
                    end = Offset(candleX, wickTopY),
                    strokeWidth = 2.4f,
                    cap = StrokeCap.Round
                )

                if (flameScale > 0.01f) {
                    val phase = flickerPhase + idx * 1.15f
                    val sway = sin(phase) * 3.5f + if (!candlesLit) 14f * (1f - flameScale) else 0f
                    val flameCenter = Offset(candleX + sway * 0.5f, wickTopY - size.height * 0.028f)
                    val haloRadius = size.height * 0.082f * glowPulse * flameScale

                    // Layered soft glowing halo (zero per-frame Brush allocation)
                    drawCircle(
                        color = ChampagneGold.copy(alpha = 0.24f * flameScale),
                        radius = haloRadius,
                        center = flameCenter
                    )
                    drawCircle(
                        color = CandleFlameOuter.copy(alpha = 0.28f * flameScale),
                        radius = haloRadius * 0.58f,
                        center = flameCenter
                    )

                    val fH = size.height * 0.062f * flameScale
                    val fW = size.width * 0.028f * flameScale

                    outerFlamePath.reset()
                    outerFlamePath.moveTo(candleX, wickTopY)
                    outerFlamePath.cubicTo(
                        candleX - fW, wickTopY - fH * 0.35f,
                        candleX - fW * 0.45f + sway * 0.6f, wickTopY - fH * 0.85f,
                        candleX + sway, wickTopY - fH
                    )
                    outerFlamePath.cubicTo(
                        candleX + fW * 0.55f + sway * 0.6f, wickTopY - fH * 0.85f,
                        candleX + fW, wickTopY - fH * 0.35f,
                        candleX, wickTopY
                    )
                    outerFlamePath.close()
                    drawPath(
                        path = outerFlamePath,
                        color = CandleFlameOuter
                    )

                    innerFlamePath.reset()
                    innerFlamePath.moveTo(candleX, wickTopY - fH * 0.1f)
                    innerFlamePath.cubicTo(
                        candleX - fW * 0.45f, wickTopY - fH * 0.32f,
                        candleX + sway * 0.4f, wickTopY - fH * 0.65f,
                        candleX + sway * 0.65f, wickTopY - fH * 0.72f
                    )
                    innerFlamePath.cubicTo(
                        candleX + fW * 0.45f, wickTopY - fH * 0.32f,
                        candleX, wickTopY - fH * 0.1f,
                        candleX, wickTopY - fH * 0.1f
                    )
                    innerFlamePath.close()
                    drawPath(path = innerFlamePath, color = CandleFlameInner)
                }

                if (!candlesLit && smokeProgress.value in 0.01f..0.98f) {
                    val p = smokeProgress.value
                    val alpha = (1f - p) * 0.55f
                    val driftX = sin(p * 6f + idx) * 14f + 8f * p
                    val smokeY = wickTopY - p * size.height * 0.13f
                    drawCircle(
                        color = Color(0xFFDCD3E6).copy(alpha = alpha),
                        radius = (5f + p * 11f),
                        center = Offset(candleX + driftX, smokeY)
                    )
                    drawCircle(
                        color = PearlWhite.copy(alpha = alpha * 0.8f),
                        radius = (3f + p * 7f),
                        center = Offset(candleX + driftX * 0.5f - 4f, smokeY + 10f)
                    )
                }
            }
        }

        if (showNameBanner) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = cakeHeight * 0.20f)
                    .widthIn(min = 124.dp, max = 220.dp)
                    .shadow(8.dp, RoundedCornerShape(50))
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(PearlWhite, Color(0xFFFFF8E1), PearlWhite)
                        ),
                        shape = RoundedCornerShape(50)
                    )
                    .border(
                        width = 1.5.dp,
                        brush = Brush.horizontalGradient(listOf(RichGold, ChampagneGold, RichGold)),
                        shape = RoundedCornerShape(50)
                    )
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = recipientName.trim().ifEmpty { "Birthday Star" },
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = PacificoFamily,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Normal,
                            color = DeepPlum
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = !candlesLit,
            enter = fadeIn(tween(400)),
            exit = fadeOut(tween(250)),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 2.dp)
        ) {
            Text(
                text = "✨ Make a Wish! ✨",
                style = MaterialTheme.typography.labelLarge.copy(
                    color = RoyalAmethyst,
                    fontWeight = FontWeight.Bold
                ),
                modifier = Modifier
                    .background(
                        color = PearlWhite.copy(alpha = 0.88f),
                        shape = RoundedCornerShape(50)
                    )
                    .border(1.dp, ChampagneGold, RoundedCornerShape(50))
                    .padding(horizontal = 14.dp, vertical = 5.dp)
            )
        }
    }
}

private fun DrawScope.draw3DTier(
    cx: Float,
    topY: Float,
    width: Float,
    height: Float,
    ellipseH: Float,
    bodyBrush: Brush,
    topColor: Color,
    dripColor: Color,
    pearlColor: Color,
    dripPath: Path
) {
    val left = cx - width / 2f
    val right = cx + width / 2f
    val bottomY = topY + height

    drawOval(
        brush = bodyBrush,
        topLeft = Offset(left, bottomY - ellipseH / 2f),
        size = Size(width, ellipseH)
    )

    drawRect(
        brush = bodyBrush,
        topLeft = Offset(left, topY + ellipseH / 2f),
        size = Size(width, height - ellipseH / 2f)
    )

    drawOval(
        color = topColor,
        topLeft = Offset(left, topY),
        size = Size(width, ellipseH)
    )
    drawOval(
        color = pearlColor.copy(alpha = 0.45f),
        topLeft = Offset(left, topY),
        size = Size(width, ellipseH),
        style = Stroke(width = 2f)
    )

    val dripCount = 6
    val step = width / dripCount
    dripPath.reset()
    dripPath.moveTo(left, topY + ellipseH * 0.55f)
    for (i in 0 until dripCount) {
        val x0 = left + i * step
        val xMid = x0 + step * 0.5f
        val x1 = x0 + step
        val drop = if (i % 2 == 0) height * 0.28f else height * 0.18f
        dripPath.quadraticTo(xMid, topY + ellipseH * 0.85f + drop, x1, topY + ellipseH * 0.55f)
    }
    dripPath.lineTo(right, topY + ellipseH * 0.48f)
    dripPath.quadraticTo(cx, topY + ellipseH * 1.05f, left, topY + ellipseH * 0.48f)
    dripPath.close()
    drawPath(path = dripPath, color = dripColor.copy(alpha = 0.92f))

    val pearlCount = 9
    for (p in 0..pearlCount) {
        val t = p.toFloat() / pearlCount
        val px = left + 8f + (width - 16f) * t
        val curveOffset = sin(t * PI).toFloat() * (ellipseH * 0.42f)
        drawCircle(
            color = pearlColor,
            radius = 4.2f,
            center = Offset(px, bottomY + curveOffset - 2f)
        )
    }
}
