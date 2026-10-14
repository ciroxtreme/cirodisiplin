package com.example.ui.components

import android.content.Context
import android.os.Build
import android.os.CombinedVibration
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.RankTier
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

data class SwordSlashSpark(
    val startT: Float, // 0..1 along slash trajectory
    val vx: Float,
    val vy: Float,
    val size: Float,
    val color: Color,
    val lifeMax: Float
)

data class SakuraPetal(
    val initialX: Float,
    val initialY: Float,
    val speed: Float,
    val size: Float,
    val swaySpeed: Float,
    val rotationSpeed: Float,
    val alpha: Float
)

@Composable
fun SwordSlashTierUpOverlay(
    previousTier: RankTier,
    newTier: RankTier,
    currentPoints: Int,
    divisionName: String,
    isDemo: Boolean = false,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onDismiss() }

    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    // Replay key
    var playCount by remember { mutableIntStateOf(0) }

    // Animation progress states
    val tensionProgress = remember { Animatable(0f) }
    val slashProgress = remember { Animatable(0f) }
    val flashAlpha = remember { Animatable(0f) }
    val splitProgress = remember { Animatable(0f) }
    val newTierScale = remember { Animatable(0f) }
    val detailsAlpha = remember { Animatable(0f) }
    val auraRotation = remember { Animatable(0f) }

    var isSlashFired by remember { mutableStateOf(false) }
    var isNewTierShown by remember { mutableStateOf(false) }

    // Generate sparks for the cut
    val sparks = remember(playCount) {
        val rand = Random(playCount * 31L + 7L)
        val list = mutableListOf<SwordSlashSpark>()
        val colors = listOf(
            Color(0xFFFFFFFF),
            Color(0xFFFFDF7A),
            Color(0xFFFF6B4A),
            Color(0xFFFF2A2A),
            Color(0xFFFFE082),
            Color(0xFFFF9E80)
        )
        for (i in 0 until 50) {
            val t = rand.nextFloat()
            val angle = (if (rand.nextBoolean()) -45f else 135f) + rand.nextFloat() * 60f - 30f
            val rad = Math.toRadians(angle.toDouble()).toFloat()
            val speed = 250f + rand.nextFloat() * 700f
            list.add(
                SwordSlashSpark(
                    startT = t,
                    vx = cos(rad) * speed,
                    vy = sin(rad) * speed,
                    size = 3f + rand.nextFloat() * 6f,
                    color = colors[rand.nextInt(colors.size)],
                    lifeMax = 0.5f + rand.nextFloat() * 0.5f
                )
            )
        }
        list
    }

    // Gentle floating sakura petals in the background
    val petals = remember {
        val rand = Random(42)
        List(25) {
            SakuraPetal(
                initialX = rand.nextFloat(),
                initialY = rand.nextFloat(),
                speed = 20f + rand.nextFloat() * 35f,
                size = 8f + rand.nextFloat() * 10f,
                swaySpeed = 1f + rand.nextFloat() * 2f,
                rotationSpeed = 20f + rand.nextFloat() * 60f,
                alpha = 0.35f + rand.nextFloat() * 0.45f
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "aura")
    val infiniteAuraAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "aura_rotation"
    )

    // Master Animation Coroutine Sequence
    LaunchedEffect(playCount) {
        // Reset states
        isSlashFired = false
        isNewTierShown = false
        tensionProgress.snapTo(0f)
        slashProgress.snapTo(0f)
        flashAlpha.snapTo(0f)
        splitProgress.snapTo(0f)
        newTierScale.snapTo(0f)
        detailsAlpha.snapTo(0f)

        // Phase 1: Tension building (0 - 550ms)
        tensionProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(550, easing = FastOutSlowInEasing)
        )

        // Light anticipatory haptic vibration
        try {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        } catch (_: Exception) {}

        delay(80)

        // Phase 2: THE SWORD SLASH! (Katana Iaijutsu Flash)
        isSlashFired = true

        // Heavy impact vibration
        triggerKatanaSlashVibration(context)

        // Concurrently run slash trail and screen flash
        launch {
            flashAlpha.animateTo(1f, tween(60, easing = LinearEasing))
            flashAlpha.animateTo(0f, tween(320, easing = FastOutSlowInEasing))
        }

        launch {
            slashProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(280, easing = FastOutSlowInEasing)
            )
        }

        launch {
            delay(120)
            splitProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(400, easing = FastOutSlowInEasing)
            )
        }

        delay(320)

        // Phase 3: New Tier Badge Unveiling with Bouncy Spring Scale
        isNewTierShown = true
        launch {
            newTierScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }

        // Secondary celebration haptic
        try {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        } catch (_: Exception) {}

        delay(200)

        // Phase 4: Details & Actions fade in
        detailsAlpha.animateTo(1f, tween(400, easing = FastOutSlowInEasing))
    }

    val tierColor = remember(newTier) { IconHelper.parseColor(newTier.colorHex) }
    val prevTierColor = remember(previousTier) { IconHelper.parseColor(previousTier.colorHex) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF09060A))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { /* block background touches */ }
            .testTag("sword_slash_overlay"),
        contentAlignment = Alignment.Center
    ) {
        val screenW = maxWidth.value
        val screenH = maxHeight.value

        // 1. Dynamic Japanese Ink & Ember Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Crimson / Dark Gold radial spotlight in center
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        tierColor.copy(alpha = 0.28f * tensionProgress.value),
                        Color(0xFF160914).copy(alpha = 0.9f),
                        Color(0xFF070408)
                    ),
                    center = Offset(w * 0.5f, h * 0.45f),
                    radius = w * 0.85f
                )
            )

            // Japanese Calligraphy Watermark in Background
            // Floating Sakura Petals
            petals.forEach { petal ->
                val px = (petal.initialX * w + sin(tensionProgress.value * petal.swaySpeed + petal.initialY * 10f) * 20f) % w
                val py = (petal.initialY * h + (slashProgress.value + detailsAlpha.value + 0.5f) * petal.speed * 12f) % h
                rotate(degrees = petal.rotationSpeed * (tensionProgress.value + 1f), pivot = Offset(px, py)) {
                    drawOval(
                        color = Color(0xFFFFB7C5).copy(alpha = petal.alpha * 0.5f),
                        topLeft = Offset(px, py),
                        size = androidx.compose.ui.geometry.Size(petal.size, petal.size * 0.6f)
                    )
                }
            }

            // Rotating Sunburst Rays if new tier is revealed
            if (isNewTierShown) {
                val rayCount = 12
                val centerOffset = Offset(w * 0.5f, h * 0.40f)
                rotate(degrees = infiniteAuraAngle, pivot = centerOffset) {
                    for (i in 0 until rayCount) {
                        val angleDeg = (i * 360f / rayCount)
                        val angleRad = Math.toRadians(angleDeg.toDouble())
                        val endX = centerOffset.x + cos(angleRad).toFloat() * w * 0.8f
                        val endY = centerOffset.y + sin(angleRad).toFloat() * w * 0.8f
                        drawLine(
                            brush = Brush.radialGradient(
                                colors = listOf(tierColor.copy(alpha = 0.22f * newTierScale.value), Color.Transparent),
                                center = centerOffset,
                                radius = w * 0.6f
                            ),
                            start = centerOffset,
                            end = Offset(endX, endY),
                            strokeWidth = 22f,
                            cap = StrokeCap.Round
                        )
                    }
                }
            }

            // KATANA SWORD SLASH TRAIL DRAWING
            if (isSlashFired) {
                val p = slashProgress.value
                // Slash starts at (-40, h * 0.15) to (w + 40, h * 0.65)
                val startX = -50f
                val startY = h * 0.16f
                val endX = w + 50f
                val endY = h * 0.68f

                val curX = startX + (endX - startX) * p
                val curY = startY + (endY - startY) * p

                // Draw wide outer energy blaze
                val slashPath = Path().apply {
                    moveTo(startX, startY)
                    lineTo(curX, curY)
                }

                // 1. Thick Crimson / Tier Color Arc
                drawPath(
                    path = slashPath,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            tierColor.copy(alpha = 0.9f),
                            Color(0xFFFFE082),
                            Color.White
                        ),
                        start = Offset(startX, startY),
                        end = Offset(curX, curY)
                    ),
                    style = Stroke(
                        width = 18f * (1f - p * 0.3f),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )

                // 2. Razor Sharp White Core (Katana Edge)
                drawPath(
                    path = slashPath,
                    color = Color.White,
                    style = Stroke(
                        width = 5.5f,
                        cap = StrokeCap.Round
                    )
                )

                // 3. Glowing Particle Sparks spraying from slash
                sparks.forEach { spark ->
                    if (p >= spark.startT) {
                        val sparkProgress = ((p - spark.startT) / spark.lifeMax).coerceIn(0f, 1f)
                        val originX = startX + (endX - startX) * spark.startT
                        val originY = startY + (endY - startY) * spark.startT

                        val sx = originX + spark.vx * sparkProgress * 0.45f
                        val sy = originY + spark.vy * sparkProgress * 0.45f + (sparkProgress * sparkProgress * 80f) // gentle gravity
                        val sparkAlpha = (1f - sparkProgress).coerceIn(0f, 1f)

                        drawCircle(
                            color = spark.color.copy(alpha = sparkAlpha),
                            radius = spark.size * (1f - sparkProgress * 0.4f),
                            center = Offset(sx, sy)
                        )
                    }
                }
            }

            // White Flash of Sword Light
            if (flashAlpha.value > 0f) {
                drawRect(
                    color = Color.White.copy(alpha = flashAlpha.value * 0.75f)
                )
            }
        }

        // 2. Content Layout: Japanese Kanji, Badges, Split Effect & Promotion Details
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // TOP SECTION: Japanese Inscription & Tension Banner
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(if (isNewTierShown) 1f else tensionProgress.value)
            ) {
                // Japanese Calligraphy Tag
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(30.dp))
                        .background(Color(0xFF24101A).copy(alpha = 0.85f))
                        .border(1.2.dp, tierColor.copy(alpha = 0.6f), RoundedCornerShape(30.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "「神速一閃」",
                        color = Color(0xFFFFDF7A),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "KENJUTSU PROMOSI TIER",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = if (isNewTierShown) "「 昇 格 」" else "KONSENTRASI PEDANG DISIPLIN...",
                    color = if (isNewTierShown) Color(0xFFFFE082) else Color(0xFFD96B43),
                    fontSize = if (isNewTierShown) 26.sp else 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = if (isNewTierShown) 6.sp else 2.sp,
                    textAlign = TextAlign.Center
                )
            }

            // CENTER SECTION: Split Shield OR New Tier Grand Unveiling
            Box(
                modifier = Modifier
                    .size(240.dp)
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                // Before/During Slash: Previous Tier splitting in two
                if (!isNewTierShown) {
                    val split = splitProgress.value
                    // Top-Left Half
                    Box(
                        modifier = Modifier
                            .offset { IntOffset((-split * 70).toInt(), (-split * 50).toInt()) }
                            .alpha(1f - split * 0.9f)
                            .scale(1f - split * 0.2f),
                        contentAlignment = Alignment.Center
                    ) {
                        TierDisplayShield(
                            tier = previousTier,
                            tierColor = prevTierColor,
                            label = "TIER LAMA"
                        )
                    }

                    // Bottom-Right Half
                    if (split > 0f) {
                        Box(
                            modifier = Modifier
                                .offset { IntOffset((split * 70).toInt(), (split * 50).toInt()) }
                                .alpha(1f - split * 0.9f)
                                .scale(1f - split * 0.2f),
                            contentAlignment = Alignment.Center
                        ) {
                            TierDisplayShield(
                                tier = previousTier,
                                tierColor = prevTierColor,
                                label = "TIER LAMA"
                            )
                        }
                    }
                }

                // After Slash: New Tier Grand Emblem Emerges!
                if (isNewTierShown) {
                    Box(
                        modifier = Modifier
                            .scale(newTierScale.value)
                            .rotate((1f - newTierScale.value) * 45f),
                        contentAlignment = Alignment.Center
                    ) {
                        // Multi-layer glowing rings
                        Box(
                            modifier = Modifier
                                .size(175.dp)
                                .clip(CircleShape)
                                .background(tierColor.copy(alpha = 0.25f))
                                .border(3.dp, tierColor, CircleShape)
                        )

                        TierDisplayShield(
                            tier = newTier,
                            tierColor = tierColor,
                            label = "TIER BARU",
                            isNewTier = true
                        )
                    }
                }
            }

            // BOTTOM SECTION: Tier Title, Bushido Quote, Multiplier, and Action Buttons
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(detailsAlpha.value)
            ) {
                // Tier Title & Division
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = if (isDemo) "DEMO TEBASAN: ${newTier.title.uppercase()}" else "SELAMAT! KAMU NAIK KE TIER",
                        color = Color(0xFFE0E0E0),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.sp
                    )

                    Text(
                        text = divisionName.uppercase(),
                        color = tierColor,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.5.sp,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "— ${newTier.subtitle} —",
                        color = Color(0xFFFFD54F),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                // Stats Cards: Multiplier & Current RP
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Multiplier Card
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF1B141E))
                            .border(1.dp, tierColor.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Speed,
                                contentDescription = null,
                                tint = tierColor,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text("Multiplier RP", fontSize = 10.sp, color = Color(0xFFB0BEC5))
                                Text(
                                    text = "${newTier.multiplier}x Efisiensi",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    // RP Total Card
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF1B141E))
                            .border(1.dp, tierColor.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.TrendingUp,
                                contentDescription = null,
                                tint = Color(0xFF48A97A),
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text("Total Poin", fontSize = 10.sp, color = Color(0xFFB0BEC5))
                                Text(
                                    text = "$currentPoints RP",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF48A97A)
                                )
                            }
                        }
                    }
                }

                // Bushido Disiplin Quote
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF150F18))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "\"Disiplin adalah bilah pedang batinmu. Semakin tinggi tingkat ksatria, semakin tajam komitmen yang kau bawa.\"",
                        color = Color(0xFFCFD8DC),
                        fontSize = 11.sp,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                        textAlign = TextAlign.Center,
                        lineHeight = 15.sp,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Action Buttons: Replay & Dismiss
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Replay button
                    OutlinedButton(
                        onClick = { playCount++ },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF616161)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("sword_slash_replay_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Replay,
                            contentDescription = "Tebas Ulang",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Tebas Lagi", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }

                    // Dismiss button
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = tierColor,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1.3f)
                            .height(48.dp)
                            .testTag("sword_slash_dismiss_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Hormat & Lanjutkan",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Hormat & Lanjut!", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun TierDisplayShield(
    tier: RankTier,
    tierColor: Color,
    label: String,
    isNewTier: Boolean = false,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(if (isNewTier) 140.dp else 120.dp)
            .clip(RoundedCornerShape(32.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        tierColor.copy(alpha = if (isNewTier) 0.35f else 0.22f),
                        Color(0xFF1B0F1A)
                    )
                )
            )
            .border(
                width = if (isNewTier) 3.dp else 2.dp,
                brush = Brush.linearGradient(
                    colors = if (isNewTier) listOf(Color.White, tierColor, Color(0xFFFFD54F)) else listOf(tierColor, tierColor.copy(alpha = 0.5f))
                ),
                shape = RoundedCornerShape(32.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = IconHelper.getIconVector(tier.iconName),
                contentDescription = tier.title,
                tint = if (isNewTier) Color.White else tierColor,
                modifier = Modifier.size(if (isNewTier) 64.dp else 52.dp)
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = tier.title.uppercase(),
                color = if (isNewTier) Color.White else tierColor,
                fontSize = if (isNewTier) 15.sp else 13.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp
            )

            Text(
                text = label,
                color = Color(0xFFFFDF7A),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private fun triggerKatanaSlashVibration(context: Context) {
    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            val vibrator = vibratorManager?.defaultVibrator
            if (vibrator != null && vibrator.hasVibrator()) {
                val effect = VibrationEffect.createWaveform(
                    longArrayOf(0, 30, 40, 160),
                    intArrayOf(0, 180, 0, 255),
                    -1
                )
                vibrator.vibrate(effect)
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            @Suppress("DEPRECATION")
            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            if (vibrator != null && vibrator.hasVibrator()) {
                val effect = VibrationEffect.createWaveform(
                    longArrayOf(0, 30, 40, 160),
                    intArrayOf(0, 180, 0, 255),
                    -1
                )
                vibrator.vibrate(effect)
            }
        } else {
            @Suppress("DEPRECATION")
            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            vibrator?.vibrate(200)
        }
    } catch (_: Exception) {
        // Fallback gracefully if vibration is unavailable
    }
}
