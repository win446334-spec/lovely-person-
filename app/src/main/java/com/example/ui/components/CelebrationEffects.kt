package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ConfettiCoral
import com.example.ui.theme.ConfettiMint
import com.example.ui.theme.ConfettiSky
import com.example.ui.theme.LavenderPurple
import com.example.ui.theme.PastelPink
import com.example.ui.theme.PearlWhite
import com.example.ui.theme.RichGold
import com.example.ui.theme.RosePink
import com.example.ui.theme.RoyalAmethyst
import com.example.ui.theme.WarmAmberGold
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

private class SizeHolder(var value: Size = Size.Zero)

private data class StarSpec(
    val xFrac: Float,
    val yFrac: Float,
    val radius: Float,
    val phaseOffset: Float,
    val isFourPoint: Boolean,
    val color: Color
)

@Composable
fun TwinklingStarsOverlay(
    modifier: Modifier = Modifier,
    darkBackdrop: Boolean = false
) {
    val stars = remember(darkBackdrop) {
        val rng = Random(42)
        val palette = if (darkBackdrop) {
            listOf(ChampagneGold, PearlWhite, PastelPink, LavenderPurple)
        } else {
            listOf(RichGold, ChampagneGold, RosePink.copy(alpha = 0.7f), RoyalAmethyst.copy(alpha = 0.6f))
        }
        List(18) { idx ->
            StarSpec(
                xFrac = rng.nextFloat(),
                yFrac = rng.nextFloat(),
                radius = 4f + rng.nextFloat() * 9f,
                phaseOffset = idx * 0.55f,
                isFourPoint = idx % 3 != 0,
                color = palette[idx % palette.size]
            )
        }
    }

    val starPath = remember { Path() }
    val transition = rememberInfiniteTransition(label = "twinkle_stars")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(4600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "star_phase"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        stars.forEach { star ->
            val twinkle = 0.35f + 0.65f * ((sin(phase + star.phaseOffset) + 1f) / 2f)
            val center = Offset(star.xFrac * size.width, star.yFrac * size.height)
            if (star.isFourPoint) {
                val r = star.radius * (0.75f + 0.45f * twinkle)
                starPath.reset()
                starPath.moveTo(center.x, center.y - r)
                starPath.quadraticTo(center.x, center.y, center.x + r, center.y)
                starPath.quadraticTo(center.x, center.y, center.x, center.y + r)
                starPath.quadraticTo(center.x, center.y, center.x - r, center.y)
                starPath.quadraticTo(center.x, center.y, center.x, center.y - r)
                starPath.close()
                drawPath(path = starPath, color = star.color.copy(alpha = twinkle * 0.85f))
            } else {
                drawCircle(
                    color = star.color.copy(alpha = twinkle * 0.28f),
                    radius = star.radius * 1.8f,
                    center = center
                )
                drawCircle(
                    color = star.color.copy(alpha = twinkle * 0.82f),
                    radius = star.radius * 0.65f,
                    center = center
                )
            }
        }
    }
}

private enum class ConfettiShape { RIBBON, CIRCLE, DIAMOND }

private class ConfettiParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val w: Float,
    val h: Float,
    val color: Color,
    var rotation: Float,
    val vRot: Float,
    var tilt: Float,
    val vTilt: Float,
    val shape: ConfettiShape,
    var life: Float,
    val maxLife: Float
)

private data class AmbientSparkleSpec(
    val xFrac: Float,
    val yFrac: Float,
    val radius: Float,
    val phaseOffset: Float
)

@Composable
fun ConfettiAndSparklesOverlay(
    burstTrigger: Int,
    modifier: Modifier = Modifier
) {
    val confetti = remember { mutableListOf<ConfettiParticle>() }
    val diamondPath = remember { Path() }
    val sparkles = remember {
        val rng = Random(99)
        List(14) { idx ->
            AmbientSparkleSpec(
                xFrac = rng.nextFloat(),
                yFrac = rng.nextFloat(),
                radius = 3f + rng.nextFloat() * 4.5f,
                phaseOffset = idx * 0.7f
            )
        }
    }

    val sparkleTransition = rememberInfiniteTransition(label = "ambient_sparkles")
    val sparklePhase by sparkleTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sparkle_phase"
    )

    var frameTick by remember { mutableLongStateOf(0L) }
    var lastBurstSeen by remember { mutableLongStateOf(-1L) }
    var isAnimatingConfetti by remember { mutableStateOf(false) }

    LaunchedEffect(burstTrigger) {
        if (burstTrigger > 0 && burstTrigger.toLong() != lastBurstSeen) {
            lastBurstSeen = burstTrigger.toLong()
            val palette = listOf(
                RosePink,
                PastelPink,
                RoyalAmethyst,
                LavenderPurple,
                RichGold,
                ChampagneGold,
                PearlWhite,
                ConfettiMint,
                ConfettiCoral,
                ConfettiSky
            )
            val rng = Random(System.nanoTime())
            repeat(70) { i ->
                val angle = rng.nextFloat() * (2f * PI.toFloat())
                val speed = 180f + rng.nextFloat() * 640f
                val originX = if (i % 2 == 0) 0.5f else (0.25f + rng.nextFloat() * 0.5f)
                val originY = if (i % 3 == 0) 0.42f else 0.28f
                confetti.add(
                    ConfettiParticle(
                        x = originX,
                        y = originY,
                        vx = cos(angle) * speed,
                        vy = sin(angle) * speed - 360f,
                        w = 9f + rng.nextFloat() * 10f,
                        h = 6f + rng.nextFloat() * 8f,
                        color = palette[i % palette.size],
                        rotation = rng.nextFloat() * 360f,
                        vRot = -240f + rng.nextFloat() * 480f,
                        tilt = rng.nextFloat() * 6.28f,
                        vTilt = 4f + rng.nextFloat() * 5f,
                        shape = ConfettiShape.entries[i % ConfettiShape.entries.size],
                        life = 0f,
                        maxLife = 2.4f + rng.nextFloat() * 1.2f
                    )
                )
            }
            while (confetti.size > 120) {
                confetti.removeAt(0)
            }
            isAnimatingConfetti = confetti.isNotEmpty()
        }
    }

    LaunchedEffect(isAnimatingConfetti) {
        if (!isAnimatingConfetti) return@LaunchedEffect
        var prevNanos = 0L
        while (confetti.isNotEmpty()) {
            withFrameNanos { nanos ->
                if (prevNanos != 0L) {
                    val dt = ((nanos - prevNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    val iterator = confetti.listIterator()
                    while (iterator.hasNext()) {
                        val p = iterator.next()
                        p.life += dt
                        if (p.life >= p.maxLife) {
                            iterator.remove()
                        } else {
                            p.vy += 520f * dt
                            p.vx *= (1f - 0.85f * dt)
                            p.x += p.vx * dt
                            p.y += p.vy * dt
                            p.rotation += p.vRot * dt
                            p.tilt += p.vTilt * dt
                        }
                    }
                }
                prevNanos = nanos
                frameTick = nanos
            }
        }
        isAnimatingConfetti = false
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        @Suppress("UNUSED_EXPRESSION")
        frameTick

        confetti.forEach { p ->
            if (p.life < 0.04f && p.x in 0f..1f && p.y in 0f..1f) {
                p.x *= size.width
                p.y *= size.height
            }
        }

        sparkles.forEach { s ->
            val cx = s.xFrac * size.width
            val cy = s.yFrac * size.height
            val alpha = 0.22f + 0.58f * ((sin(sparklePhase + s.phaseOffset) + 1f) / 2f)
            drawCircle(
                color = ChampagneGold.copy(alpha = alpha * 0.35f),
                radius = s.radius * 1.9f,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = PearlWhite.copy(alpha = alpha),
                radius = s.radius * 0.5f,
                center = Offset(cx, cy)
            )
        }

        confetti.forEach { p ->
            val fadeOut = (1f - ((p.life - p.maxLife * 0.65f) / (p.maxLife * 0.35f)).coerceIn(0f, 1f))
            val c = p.color.copy(alpha = fadeOut * 0.95f)
            val scaleX = cos(p.tilt).coerceIn(-1f, 1f)
            withTransform({
                translate(left = p.x, top = p.y)
                rotate(degrees = p.rotation)
                scale(scaleX = if (abs(scaleX) < 0.2f) 0.2f else scaleX, scaleY = 1f)
            }) {
                when (p.shape) {
                    ConfettiShape.RIBBON -> {
                        drawRect(
                            color = c,
                            topLeft = Offset(-p.w / 2f, -p.h / 2f),
                            size = Size(p.w, p.h)
                        )
                    }
                    ConfettiShape.CIRCLE -> {
                        drawCircle(color = c, radius = p.w * 0.45f)
                    }
                    ConfettiShape.DIAMOND -> {
                        diamondPath.reset()
                        diamondPath.moveTo(0f, -p.w * 0.55f)
                        diamondPath.lineTo(p.w * 0.45f, 0f)
                        diamondPath.lineTo(0f, p.w * 0.55f)
                        diamondPath.lineTo(-p.w * 0.45f, 0f)
                        diamondPath.close()
                        drawPath(path = diamondPath, color = c)
                    }
                }
            }
        }
    }
}

private class FloatingBalloon(
    val id: Int,
    var xFrac: Float,
    var yFrac: Float,
    val radiusDp: Float,
    val speedFrac: Float,
    val swayAmp: Float,
    val swayFreq: Float,
    var phase: Float,
    val bodyColor: Color,
    val highlightColor: Color,
    var popProgress: Float = -1f
)

@Composable
fun InteractiveBalloonsLayer(
    onBalloonPopped: (Int) -> Unit,
    modifier: Modifier = Modifier,
    balloonCount: Int = 7,
    interactive: Boolean = true
) {
    val balloons = remember(balloonCount) {
        val palette = listOf(
            RosePink to PastelPink,
            RoyalAmethyst to LavenderPurple,
            RichGold to ChampagneGold,
            Color(0xFFF48FB1) to PearlWhite,
            Color(0xFFAB47BC) to Color(0xFFE1BEE7),
            WarmAmberGold to ChampagneGold
        )
        val rng = Random(77)
        List(balloonCount) { idx ->
            val (body, hi) = palette[idx % palette.size]
            FloatingBalloon(
                id = idx,
                xFrac = 0.10f + (idx.toFloat() / balloonCount) * 0.80f + (rng.nextFloat() - 0.5f) * 0.06f,
                yFrac = 0.22f + rng.nextFloat() * 0.82f,
                radiusDp = 28f + rng.nextFloat() * 10f,
                speedFrac = 0.055f + rng.nextFloat() * 0.040f,
                swayAmp = 14f + rng.nextFloat() * 12f,
                swayFreq = 1.2f + rng.nextFloat() * 1.0f,
                phase = rng.nextFloat() * 6.28f,
                bodyColor = body,
                highlightColor = hi
            )
        }
    }

    val stringPath = remember { Path() }
    val knotPath = remember { Path() }
    var frameTick by remember { mutableLongStateOf(0L) }
    val lastSize = remember { SizeHolder() }

    LaunchedEffect(Unit) {
        var prevNanos = 0L
        while (true) {
            withFrameNanos { nanos ->
                if (prevNanos != 0L) {
                    val dt = ((nanos - prevNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    balloons.forEach { b ->
                        if (b.popProgress >= 0f) {
                            b.popProgress += dt * 3.2f
                            if (b.popProgress >= 1f) {
                                b.popProgress = -1f
                                b.yFrac = 1.16f + Random.nextFloat() * 0.18f
                                b.xFrac = 0.10f + Random.nextFloat() * 0.80f
                            }
                        } else {
                            b.yFrac -= b.speedFrac * dt
                            b.phase += b.swayFreq * dt
                            if (b.yFrac < -0.22f) {
                                b.yFrac = 1.18f
                                b.xFrac = 0.10f + Random.nextFloat() * 0.80f
                            }
                        }
                    }
                }
                prevNanos = nanos
                frameTick = nanos
            }
        }
    }

    val tapModifier = if (interactive) {
        Modifier.pointerInput(Unit) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                val up = waitForUpOrCancellation()
                if (up != null) {
                    val dragDist = hypot(up.position.x - down.position.x, up.position.y - down.position.y)
                    val w = lastSize.value.width
                    val h = lastSize.value.height
                    if (dragDist < viewConfiguration.touchSlop && w > 0f && h > 0f) {
                        val hit = balloons.lastOrNull { b ->
                            if (b.popProgress >= 0f) return@lastOrNull false
                            val bx = b.xFrac * w + sin(b.phase) * b.swayAmp
                            val by = b.yFrac * h
                            val rPx = b.radiusDp * density * 1.45f
                            hypot(up.position.x - bx, up.position.y - by) <= rPx
                        }
                        if (hit != null) {
                            hit.popProgress = 0f
                            onBalloonPopped(hit.id)
                            up.consume()
                        }
                    }
                }
            }
        }
    } else {
        Modifier
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .testTag("interactive_balloons_layer")
            .then(tapModifier)
    ) {
        @Suppress("UNUSED_EXPRESSION")
        frameTick
        lastSize.value = size

        balloons.forEach { b ->
            val r = b.radiusDp * density
            val bx = b.xFrac * size.width + sin(b.phase) * b.swayAmp
            val by = b.yFrac * size.height

            if (b.popProgress >= 0f) {
                val p = b.popProgress
                val alpha = (1f - p).coerceIn(0f, 1f)
                drawCircle(
                    color = b.bodyColor.copy(alpha = alpha),
                    radius = r * (0.8f + p * 1.3f),
                    center = Offset(bx, by),
                    style = Stroke(width = 4f * (1f - p * 0.6f))
                )
                for (k in 0..7) {
                    val ang = k * (PI.toFloat() / 4f)
                    val dist = r * (0.4f + p * 1.55f)
                    drawCircle(
                        color = (if (k % 2 == 0) ChampagneGold else b.bodyColor).copy(alpha = alpha),
                        radius = 6f * (1f - p * 0.5f),
                        center = Offset(bx + cos(ang) * dist, by + sin(ang) * dist)
                    )
                }
            } else {
                val tiltDeg = cos(b.phase) * 6f
                val startY = by + r * 1.18f
                stringPath.reset()
                stringPath.moveTo(bx, startY)
                stringPath.cubicTo(
                    bx - 12f, startY + r * 0.6f,
                    bx + 14f, startY + r * 1.2f,
                    bx - 4f, startY + r * 1.95f
                )
                drawPath(
                    path = stringPath,
                    color = PearlWhite.copy(alpha = 0.78f),
                    style = Stroke(width = 2.2f, cap = StrokeCap.Round)
                )

                rotate(degrees = tiltDeg, pivot = Offset(bx, by)) {
                    val bodyW = r * 1.72f
                    val bodyH = r * 2.12f
                    drawOval(
                        color = b.bodyColor.copy(alpha = 0.94f),
                        topLeft = Offset(bx - bodyW / 2f, by - bodyH / 2f),
                        size = Size(bodyW, bodyH)
                    )
                    drawOval(
                        color = b.highlightColor.copy(alpha = 0.45f),
                        topLeft = Offset(bx - bodyW * 0.40f, by - bodyH * 0.42f),
                        size = Size(bodyW * 0.70f, bodyH * 0.72f)
                    )
                    drawOval(
                        color = PearlWhite.copy(alpha = 0.56f),
                        topLeft = Offset(bx - bodyW * 0.28f, by - bodyH * 0.32f),
                        size = Size(bodyW * 0.20f, bodyH * 0.28f)
                    )
                    val ky = by + bodyH / 2f
                    knotPath.reset()
                    knotPath.moveTo(bx - 6f, ky + 6f)
                    knotPath.lineTo(bx + 6f, ky + 6f)
                    knotPath.lineTo(bx, ky - 2f)
                    knotPath.close()
                    drawPath(path = knotPath, color = b.bodyColor)
                }
            }
        }
    }
}

private class FireworkRocket(
    var xFrac: Float,
    var yFrac: Float,
    val targetYFrac: Float,
    val vyFrac: Float,
    val color: Color
)

private class FireworkSpark(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val color: Color,
    var life: Float,
    val maxLife: Float,
    val radius: Float
)

@Composable
fun FireworksCanvas(
    burstTrigger: Int,
    modifier: Modifier = Modifier
) {
    val rockets = remember { mutableListOf<FireworkRocket>() }
    val sparks = remember { mutableListOf<FireworkSpark>() }
    var frameTick by remember { mutableLongStateOf(0L) }
    val lastSize = remember { SizeHolder() }
    var lastTrigger by remember { mutableLongStateOf(-1L) }

    val fireworkPalette = remember {
        listOf(ChampagneGold, RichGold, WarmAmberGold, PearlWhite, RosePink, LavenderPurple)
    }

    fun launchWave(count: Int) {
        val rng = Random(System.nanoTime())
        repeat(count) { idx ->
            if (rockets.size < 5) {
                rockets.add(
                    FireworkRocket(
                        xFrac = 0.16f + rng.nextFloat() * 0.68f,
                        yFrac = 0.96f + rng.nextFloat() * 0.12f,
                        targetYFrac = 0.16f + rng.nextFloat() * 0.28f,
                        vyFrac = 0.52f + rng.nextFloat() * 0.25f,
                        color = fireworkPalette[idx % fireworkPalette.size]
                    )
                )
            }
        }
    }

    LaunchedEffect(burstTrigger) {
        if (burstTrigger.toLong() != lastTrigger) {
            lastTrigger = burstTrigger.toLong()
            launchWave(4)
        }
    }

    LaunchedEffect(Unit) {
        var prevNanos = 0L
        var timer = 0f
        launchWave(3)
        while (true) {
            withFrameNanos { nanos ->
                if (prevNanos != 0L) {
                    val dt = ((nanos - prevNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    timer += dt
                    if (timer > 1.75f) {
                        timer = 0f
                        launchWave(2)
                    }

                    val rIter = rockets.listIterator()
                    while (rIter.hasNext()) {
                        val r = rIter.next()
                        r.yFrac -= r.vyFrac * dt
                        if (r.yFrac <= r.targetYFrac) {
                            val w = lastSize.value.width
                            val h = lastSize.value.height
                            if (w > 0f && h > 0f) {
                                val cx = r.xFrac * w
                                val cy = r.yFrac * h
                                val count = 28
                                val rng = Random(System.nanoTime())
                                repeat(count) { k ->
                                    val ang = (k.toFloat() / count) * (2f * PI.toFloat()) + rng.nextFloat() * 0.15f
                                    val spd = 110f + rng.nextFloat() * 230f
                                    sparks.add(
                                        FireworkSpark(
                                            x = cx,
                                            y = cy,
                                            vx = cos(ang) * spd,
                                            vy = sin(ang) * spd,
                                            color = if (k % 3 == 0) ChampagneGold else r.color,
                                            life = 0f,
                                            maxLife = 1.2f + rng.nextFloat() * 0.6f,
                                            radius = 3.5f + rng.nextFloat() * 3f
                                        )
                                    )
                                }
                                while (sparks.size > 110) {
                                    sparks.removeAt(0)
                                }
                            }
                            rIter.remove()
                        }
                    }

                    val sIter = sparks.listIterator()
                    while (sIter.hasNext()) {
                        val s = sIter.next()
                        s.life += dt
                        if (s.life >= s.maxLife) {
                            sIter.remove()
                        } else {
                            s.vy += 180f * dt
                            s.vx *= (1f - 1.4f * dt)
                            s.vy *= (1f - 1.2f * dt)
                            s.x += s.vx * dt
                            s.y += s.vy * dt
                        }
                    }
                }
                prevNanos = nanos
                frameTick = nanos
            }
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        @Suppress("UNUSED_EXPRESSION")
        frameTick
        lastSize.value = size

        rockets.forEach { r ->
            val rx = r.xFrac * size.width
            val ry = r.yFrac * size.height
            drawLine(
                color = r.color.copy(alpha = 0.78f),
                start = Offset(rx, ry),
                end = Offset(rx, ry + 42f),
                strokeWidth = 4f,
                cap = StrokeCap.Round
            )
            drawCircle(color = PearlWhite, radius = 5f, center = Offset(rx, ry))
        }

        sparks.forEach { s ->
            val alpha = (1f - s.life / s.maxLife).coerceIn(0f, 1f)
            drawCircle(
                color = s.color.copy(alpha = alpha * 0.42f),
                radius = s.radius * 2.2f,
                center = Offset(s.x, s.y)
            )
            drawCircle(
                color = PearlWhite.copy(alpha = alpha),
                radius = s.radius * 0.6f,
                center = Offset(s.x, s.y)
            )
        }
    }
}

@Composable
fun GlowingLightsArch(
    modifier: Modifier = Modifier
) {
    val wirePath = remember { Path() }
    val transition = rememberInfiniteTransition(label = "fairy_lights")
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "fairy_pulse"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp)
    ) {
        wirePath.reset()
        wirePath.moveTo(0f, size.height * 0.20f)
        wirePath.quadraticTo(size.width * 0.25f, size.height * 0.72f, size.width * 0.50f, size.height * 0.30f)
        wirePath.quadraticTo(size.width * 0.75f, size.height * 0.72f, size.width, size.height * 0.20f)
        drawPath(
            path = wirePath,
            color = ChampagneGold.copy(alpha = 0.55f),
            style = Stroke(width = 2.5f)
        )

        val bulbCount = 13
        val colors = listOf(ChampagneGold, PastelPink, LavenderPurple, PearlWhite)
        for (i in 0 until bulbCount) {
            val t = i.toFloat() / (bulbCount - 1)
            val x = t * size.width
            val arcY = if (t <= 0.5f) {
                val u = t * 2f
                (1 - u) * (1 - u) * (size.height * 0.20f) +
                    2 * (1 - u) * u * (size.height * 0.72f) +
                    u * u * (size.height * 0.30f)
            } else {
                val u = (t - 0.5f) * 2f
                (1 - u) * (1 - u) * (size.height * 0.30f) +
                    2 * (1 - u) * u * (size.height * 0.72f) +
                    u * u * (size.height * 0.20f)
            }
            val glow = 0.45f + 0.55f * ((sin(pulse + i * 0.75f) + 1f) / 2f)
            val c = colors[i % colors.size]
            drawCircle(
                color = c.copy(alpha = glow * 0.32f),
                radius = 18f,
                center = Offset(x, arcY + 7f)
            )
            drawCircle(
                color = c.copy(alpha = 0.95f),
                radius = 6f,
                center = Offset(x, arcY + 7f)
            )
        }
    }
}
