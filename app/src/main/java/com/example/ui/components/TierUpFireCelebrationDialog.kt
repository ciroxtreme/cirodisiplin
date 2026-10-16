package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.RankTier
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class FireSparkParticle(
    val initialAngleRad: Float,
    val maxDistance: Float,
    val speed: Float,
    val size: Float,
    val color: Color,
    val swayFreq: Float,
    val swayAmp: Float
)

@Composable
fun TierUpFireCelebrationDialog(
    previousTier: RankTier?,
    newTier: RankTier,
    onDismiss: () -> Unit
) {
    val haptic = LocalHapticFeedback.current

    // Trigger haptic vibration on appear
    LaunchedEffect(Unit) {
        try {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // Flame burst expansion animation
    val burstProgress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        burstProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1400, easing = FastOutSlowInEasing)
        )
    }

    // Pulsing flame energy aura
    val infiniteTransition = rememberInfiniteTransition(label = "fire_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 750, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    val flameFlicker by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "flameFlicker"
    )

    // Generate random spark particles
    val particles = remember {
        val colors = listOf(
            Color(0xFFFF2A00), // Deep blazing red
            Color(0xFFFF6D00), // Bright fiery orange
            Color(0xFFFFAB00), // Golden fire
            Color(0xFFFFD600), // Radiant yellow
            Color(0xFFFFF176)  // Bright white-gold ember
        )
        List(60) {
            val angle = Random.nextFloat() * 2f * PI.toFloat()
            FireSparkParticle(
                initialAngleRad = angle,
                maxDistance = Random.nextFloat() * 260f + 90f,
                speed = Random.nextFloat() * 0.7f + 0.5f,
                size = Random.nextFloat() * 7f + 3f,
                color = colors[Random.nextInt(colors.size)],
                swayFreq = Random.nextFloat() * 4f + 2f,
                swayAmp = Random.nextFloat() * 16f - 8f
            )
        }
    }

    val tierAccentColor = remember(newTier) {
        try {
            Color(android.graphics.Color.parseColor(newTier.colorHex))
        } catch (e: Exception) {
            Color(0xFFFFA000)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.82f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { /* keep dialog open until button or close clicked */ }
                ),
            contentAlignment = Alignment.Center
        ) {
            // Background Canvas: Blazing Flame Particles and Fire Rings
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f - 40.dp.toPx())
                val progress = burstProgress.value

                // Central heat blast glowing aura
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFF5722).copy(alpha = 0.45f * (1f - progress * 0.3f)),
                            Color(0xFFFF9800).copy(alpha = 0.25f * (1f - progress * 0.3f)),
                            Color.Transparent
                        ),
                        center = center,
                        radius = (160.dp.toPx() * (0.8f + progress * 0.4f))
                    ),
                    center = center,
                    radius = (160.dp.toPx() * (0.8f + progress * 0.4f))
                )

                // Expanding shockwave fire rings
                val ringRadius = progress * 240.dp.toPx()
                if (ringRadius > 0f) {
                    drawCircle(
                        color = Color(0xFFFF9100).copy(alpha = (1f - progress).coerceIn(0f, 0.7f)),
                        center = center,
                        radius = ringRadius,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4.dp.toPx())
                    )
                    drawCircle(
                        color = Color(0xFFFF3D00).copy(alpha = (1f - progress * 0.8f).coerceIn(0f, 0.5f)),
                        center = center,
                        radius = ringRadius * 0.65f,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 6.dp.toPx())
                    )
                }

                // Rising & exploding ember fire sparks
                particles.forEach { p ->
                    val particleProgress = (progress * p.speed).coerceIn(0f, 1f)
                    val dist = p.maxDistance * particleProgress
                    // Ember travels outward and floats upward
                    val upwardBias = -60f * particleProgress
                    val sway = sin((particleProgress + flameFlicker) * p.swayFreq * PI.toFloat()) * p.swayAmp
                    val x = center.x + cos(p.initialAngleRad) * dist + sway
                    val y = center.y + sin(p.initialAngleRad) * dist + upwardBias

                    val alpha = ((1f - particleProgress) * 1.2f).coerceIn(0f, 1f)
                    if (alpha > 0.05f) {
                        drawCircle(
                            color = p.color.copy(alpha = alpha),
                            radius = p.size * (1f - particleProgress * 0.4f),
                            center = Offset(x, y)
                        )
                    }
                }
            }

            // Main Modal Card Content
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF141923)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 16.dp),
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .padding(16.dp)
                    .border(
                        width = 2.dp,
                        brush = Brush.linearGradient(
                            listOf(
                                Color(0xFFFF3D00),
                                Color(0xFFFFB300),
                                Color(0xFFFF3D00)
                            )
                        ),
                        shape = RoundedCornerShape(28.dp)
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Top tag: Api Membara / Level Up
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFFDD2C00), Color(0xFFFF6D00))
                                )
                            )
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "SEMANGAT API MEMBARA!",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            letterSpacing = 1.sp
                        )
                    }

                    Text(
                        text = "TIER UP TERPACU!",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )

                    // Tier Icon Avatar with pulsing fire aura
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .scale(pulseScale),
                        contentAlignment = Alignment.Center
                    ) {
                        // Background radial flame gradient
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        listOf(
                                            Color(0xFFFF6D00).copy(alpha = 0.85f),
                                            Color(0xFFDD2C00).copy(alpha = 0.5f),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )

                        // Inner icon circle
                        Box(
                            modifier = Modifier
                                .size(88.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF1E232E))
                                .border(
                                    width = 3.dp,
                                    brush = Brush.sweepGradient(
                                        listOf(
                                            Color(0xFFFF3D00),
                                            Color(0xFFFFD600),
                                            Color(0xFFFF6D00),
                                            Color(0xFFFF3D00)
                                        )
                                    ),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = TierIcons.getTierIcon(newTier),
                                contentDescription = newTier.title,
                                tint = tierAccentColor,
                                modifier = Modifier.size(50.dp)
                            )
                        }
                    }

                    // Tier titles
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = newTier.title.uppercase(),
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Black,
                            color = tierAccentColor,
                            letterSpacing = 1.2.sp
                        )
                        Text(
                            text = newTier.subtitle,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White.copy(alpha = 0.75f)
                        )
                    }

                    // Transition comparison badge
                    if (previousTier != null && previousTier != newTier) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF0F131A))
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = previousTier.title,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White.copy(alpha = 0.5f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "➜",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFF9100)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = newTier.title,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = tierAccentColor
                            )
                        }
                    }

                    Text(
                        text = "Luar biasa, Tuan Ciro! Input data match ini mendongkrak poin disiplin dan membakar semangat Bushido ke tingkat berikutnya!",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.85f),
                        textAlign = TextAlign.Center,
                        lineHeight = 17.sp,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Confirm / Dismiss Button
                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFF5722),
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Lanjutkan Bushido!",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
