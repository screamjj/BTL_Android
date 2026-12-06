package com.example.smartspend.ui.ai

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class AiMood {
    HAPPY,
    THINKING,
    HELPFUL,
    SAVING_SUCCESS,
    ALERT_WARNING,
    ANGRY,
    SAD,
    NEUTRAL
}

@Composable
fun AiExpressionAvatar(
    modifier: Modifier = Modifier,
    mood: AiMood = AiMood.HAPPY,
    size: Dp = 40.dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "AiAvatarPulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val moodColor = when (mood) {
        AiMood.HAPPY -> Color(0xFF0F8278)
        AiMood.THINKING -> Color(0xFFFF9800)
        AiMood.HELPFUL -> Color(0xFF2196F3)
        AiMood.SAVING_SUCCESS -> Color(0xFF4CAF50)
        AiMood.ALERT_WARNING -> Color(0xFFE53935)
        AiMood.ANGRY -> Color(0xFFD32F2F)
        AiMood.SAD -> Color(0xFF5C6BC0)
        AiMood.NEUTRAL -> Color(0xFF0F8278)
    }

    val containerScale = if (mood == AiMood.THINKING || mood == AiMood.ANGRY) pulseScale else 1.0f

    Box(
        modifier = modifier
            .size(size)
            .scale(containerScale),
        contentAlignment = Alignment.Center
    ) {
        // Outer glowing halo
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            moodColor.copy(alpha = 0.38f),
                            moodColor.copy(alpha = 0.05f)
                        )
                    )
                )
        )

        // Main Robot Head Body
        Surface(
            modifier = Modifier
                .size(size * 0.85f)
                .clip(CircleShape)
                .border(width = (size.value * 0.04f).coerceAtLeast(1.5f).dp, color = moodColor, shape = CircleShape),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = this.size.width
                val h = this.size.height

                // Background gradient inside head
                drawCircle(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            moodColor.copy(alpha = 0.18f),
                            moodColor.copy(alpha = 0.05f)
                        )
                    )
                )

                val eyeRadius = w * 0.09f
                val eyeY = h * 0.42f

                when (mood) {
                    AiMood.HAPPY -> {
                        val leftEyePath = Path().apply {
                            moveTo(w * 0.28f, eyeY + eyeRadius)
                            quadraticTo(w * 0.35f, eyeY - eyeRadius, w * 0.42f, eyeY + eyeRadius)
                        }
                        val rightEyePath = Path().apply {
                            moveTo(w * 0.58f, eyeY + eyeRadius)
                            quadraticTo(w * 0.65f, eyeY - eyeRadius, w * 0.72f, eyeY + eyeRadius)
                        }
                        drawPath(leftEyePath, moodColor, style = Stroke(width = w * 0.07f))
                        drawPath(rightEyePath, moodColor, style = Stroke(width = w * 0.07f))

                        val mouthPath = Path().apply {
                            moveTo(w * 0.32f, h * 0.64f)
                            quadraticTo(w * 0.50f, h * 0.82f, w * 0.68f, h * 0.64f)
                        }
                        drawPath(mouthPath, moodColor, style = Stroke(width = w * 0.06f))
                    }
                    AiMood.THINKING -> {
                        drawCircle(color = moodColor, radius = eyeRadius * 0.6f, center = Offset(w * 0.35f, eyeY))
                        drawCircle(color = moodColor, radius = eyeRadius * 1.1f, center = Offset(w * 0.65f, eyeY))

                        val mouthPath = Path().apply {
                            moveTo(w * 0.35f, h * 0.68f)
                            quadraticTo(w * 0.50f, h * 0.62f, w * 0.65f, h * 0.72f)
                        }
                        drawPath(mouthPath, moodColor, style = Stroke(width = w * 0.06f))
                    }
                    AiMood.HELPFUL -> {
                        drawCircle(color = moodColor, radius = eyeRadius, center = Offset(w * 0.35f, eyeY))
                        drawCircle(color = Color.White, radius = eyeRadius * 0.35f, center = Offset(w * 0.32f, eyeY - eyeRadius * 0.3f))

                        drawCircle(color = moodColor, radius = eyeRadius, center = Offset(w * 0.65f, eyeY))
                        drawCircle(color = Color.White, radius = eyeRadius * 0.35f, center = Offset(w * 0.62f, eyeY - eyeRadius * 0.3f))

                        val mouthPath = Path().apply {
                            moveTo(w * 0.35f, h * 0.66f)
                            quadraticTo(w * 0.50f, h * 0.78f, w * 0.65f, h * 0.66f)
                        }
                        drawPath(mouthPath, moodColor, style = Stroke(width = w * 0.06f))
                    }
                    AiMood.SAVING_SUCCESS -> {
                        val drawSparkleEye = { cx: Float, cy: Float ->
                            drawCircle(color = moodColor, radius = eyeRadius * 1.1f, center = Offset(cx, cy))
                            drawCircle(color = Color.White, radius = eyeRadius * 0.4f, center = Offset(cx, cy))
                        }
                        drawSparkleEye(w * 0.35f, eyeY)
                        drawSparkleEye(w * 0.65f, eyeY)

                        val mouthPath = Path().apply {
                            moveTo(w * 0.30f, h * 0.62f)
                            quadraticTo(w * 0.50f, h * 0.85f, w * 0.70f, h * 0.62f)
                        }
                        drawPath(mouthPath, moodColor, style = Stroke(width = w * 0.07f))
                    }
                    AiMood.ALERT_WARNING -> {
                        drawCircle(color = moodColor, radius = eyeRadius * 1.1f, center = Offset(w * 0.35f, eyeY))
                        drawCircle(color = moodColor, radius = eyeRadius * 1.1f, center = Offset(w * 0.65f, eyeY))

                        drawCircle(color = moodColor, radius = eyeRadius * 0.7f, center = Offset(w * 0.50f, h * 0.68f), style = Stroke(width = w * 0.06f))
                    }
                    AiMood.ANGRY -> {
                        // Slanted angry eyebrows \ /
                        drawLine(
                            color = moodColor,
                            start = Offset(w * 0.22f, eyeY - eyeRadius * 1.2f),
                            end = Offset(w * 0.42f, eyeY - eyeRadius * 0.3f),
                            strokeWidth = w * 0.07f
                        )
                        drawLine(
                            color = moodColor,
                            start = Offset(w * 0.78f, eyeY - eyeRadius * 1.2f),
                            end = Offset(w * 0.58f, eyeY - eyeRadius * 0.3f),
                            strokeWidth = w * 0.07f
                        )

                        // Focused eyes
                        drawCircle(color = moodColor, radius = eyeRadius * 1.0f, center = Offset(w * 0.35f, eyeY + eyeRadius * 0.2f))
                        drawCircle(color = moodColor, radius = eyeRadius * 1.0f, center = Offset(w * 0.65f, eyeY + eyeRadius * 0.2f))

                        // Angry frown mouth
                        val mouthPath = Path().apply {
                            moveTo(w * 0.32f, h * 0.78f)
                            quadraticTo(w * 0.50f, h * 0.62f, w * 0.68f, h * 0.78f)
                        }
                        drawPath(mouthPath, moodColor, style = Stroke(width = w * 0.07f))
                    }
                    AiMood.SAD -> {
                        // Sad drooping eyebrows / \
                        drawLine(
                            color = moodColor,
                            start = Offset(w * 0.24f, eyeY - eyeRadius * 0.3f),
                            end = Offset(w * 0.42f, eyeY - eyeRadius * 1.2f),
                            strokeWidth = w * 0.06f
                        )
                        drawLine(
                            color = moodColor,
                            start = Offset(w * 0.76f, eyeY - eyeRadius * 0.3f),
                            end = Offset(w * 0.58f, eyeY - eyeRadius * 1.2f),
                            strokeWidth = w * 0.06f
                        )

                        // Teary eyes
                        drawCircle(color = moodColor, radius = eyeRadius, center = Offset(w * 0.35f, eyeY))
                        drawCircle(color = moodColor, radius = eyeRadius, center = Offset(w * 0.65f, eyeY))

                        // Tear drop
                        drawCircle(color = Color(0xFF2196F3), radius = eyeRadius * 0.4f, center = Offset(w * 0.35f, eyeY + eyeRadius * 1.6f))

                        // Downturned sad mouth
                        val mouthPath = Path().apply {
                            moveTo(w * 0.34f, h * 0.76f)
                            quadraticTo(w * 0.50f, h * 0.64f, w * 0.66f, h * 0.76f)
                        }
                        drawPath(mouthPath, moodColor, style = Stroke(width = w * 0.06f))
                    }
                    AiMood.NEUTRAL -> {
                        drawCircle(color = moodColor, radius = eyeRadius, center = Offset(w * 0.35f, eyeY))
                        drawCircle(color = moodColor, radius = eyeRadius, center = Offset(w * 0.65f, eyeY))

                        drawLine(
                            color = moodColor,
                            start = Offset(w * 0.38f, h * 0.68f),
                            end = Offset(w * 0.62f, h * 0.68f),
                            strokeWidth = w * 0.06f
                        )
                    }
                }
            }
        }

        // Top/Corner Badge overlay according to mood
        val badgeIcon = when (mood) {
            AiMood.HAPPY -> Icons.Rounded.AutoAwesome
            AiMood.THINKING -> Icons.Rounded.Psychology
            AiMood.HELPFUL -> Icons.Rounded.Lightbulb
            AiMood.SAVING_SUCCESS -> Icons.Rounded.CheckCircle
            AiMood.ALERT_WARNING -> Icons.Rounded.Warning
            AiMood.ANGRY -> Icons.Rounded.PriorityHigh
            AiMood.SAD -> Icons.Rounded.SentimentVeryDissatisfied
            AiMood.NEUTRAL -> Icons.Rounded.SmartToy
        }

        if (size >= 32.dp) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(size * 0.38f)
                    .clip(CircleShape)
                    .background(moodColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = badgeIcon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(size * 0.24f)
                )
            }
        }
    }
}
