package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun SplashCountdownScreen(
    countdownValue: Int,
    onCountdownFinished: () -> Unit
) {
    // Premium dark sports stadium theme colors (deep space slate to pitch grass green)
    val stadiumBrush = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF0D0E15), // Stadium lights off
            Color(0xFF0F2618), // Field aura
            Color(0xFF05170B)  // Turf dark
        )
    )

    LaunchedEffect(countdownValue) {
        if (countdownValue == 0) {
            onCountdownFinished()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(stadiumBrush)
            .testTag("splash_screen_root"),
        contentAlignment = Alignment.Center
    ) {
        // Stadium background aura glow
        Box(
            modifier = Modifier
                .size(340.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0x2A10FF70), // Radiant neon green
                            Color.Transparent
                        )
                    )
                )
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            // Rotating Soccer Ball Hero Icon
            val infiniteTransition = rememberInfiniteTransition(label = "icon_rotation")
            val angle by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec = infiniteRepeatable(
                    animation = tween(4000, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "rotation"
            )

            Icon(
                imageVector = Icons.Default.SportsSoccer,
                contentDescription = "Soccer logo icon",
                tint = Color(0xFF10FF70), // Neon Green Accent
                modifier = Modifier
                    .size(80.dp)
                    .scale(1f + (countdownValue % 2) * 0.15f) // Pulsing scale beat
                    .testTag("splash_soccer_icon")
            )

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "ARENALIVE",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = 6.sp,
                    fontFamily = FontFamily.SansSerif
                ),
                color = Color.White,
                textAlign = TextAlign.Center
            )

            Text(
                text = "FIFA World Cup Qatar 2026 Live Arena",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.sp
                ),
                color = Color.White.copy(alpha = 0.6f),
                modifier = Modifier.padding(top = 8.dp)
            )

            Spacer(modifier = Modifier.height(70.dp))

            // Big countdown ticker circle
            Box(
                modifier = Modifier
                    .size(130.dp)
                    .clip(CircleShape)
                    .background(Color(0x1BFFFFFF))
                    .padding(3.dp),
                contentAlignment = Alignment.Center
            ) {
                // Outer rotating ring using canvas
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(
                            Brush.sweepGradient(
                                colors = listOf(
                                    Color(0xFF10FF70),
                                    Color.Transparent,
                                    Color(0xFF10FF70)
                                )
                            )
                        )
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(5.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF0D0E15)),
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedContent(
                        targetState = countdownValue,
                        transitionSpec = {
                            (scaleIn(animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn())
                                .togetherWith(scaleOut(animationSpec = tween(150)) + fadeOut())
                        },
                        label = "number_flipper"
                    ) { targetNum ->
                        Text(
                            text = if (targetNum > 0) targetNum.toString() else "⚡",
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontWeight = FontWeight.Black,
                                fontSize = 48.sp,
                                fontFamily = FontFamily.Monospace
                            ),
                            color = Color(0xFF10FF70),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.testTag("splash_countdown_number")
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            Text(
                text = "ESTABLISHING RELIABLE IPTV LINK...",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                ),
                color = Color.White.copy(alpha = 0.4f),
                textAlign = TextAlign.Center
            )
        }
    }
}
