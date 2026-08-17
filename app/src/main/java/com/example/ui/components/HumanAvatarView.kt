package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.Hearing
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppLanguage
import com.example.model.AvatarGestureState
import com.example.model.LocalizedStrings

@Composable
fun HumanAvatarView(
    state: AvatarGestureState,
    language: AppLanguage,
    currentSpeechSnippet: String?,
    modifier: Modifier = Modifier,
    onAvatarClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "avatar_gestures")

    // Breathing / Float animation
    val breathingOffset by infiniteTransition.animateFloat(
        initialValue = -3f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathing"
    )

    // Pulse Wave for Listening
    val pulseWave1 by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "listening_wave_1"
    )

    val pulseAlpha1 by infiniteTransition.animateFloat(
        initialValue = 0.7f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "listening_alpha_1"
    )

    // Speaking Lip-sync / Aura vibration
    val speakingJitter by infiniteTransition.animateFloat(
        initialValue = 0.98f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(180, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "speaking_jitter"
    )

    // Thinking Gear Rotation
    val thinkingAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "thinking_angle"
    )

    // Celebratory bounce
    val celebrateScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "celebrate_scale"
    )

    val avatarScale = when (state) {
        AvatarGestureState.SPEAKING -> speakingJitter
        AvatarGestureState.CELEBRATING -> celebrateScale
        AvatarGestureState.LISTENING -> 1.03f
        else -> 1f
    }

    Card(
        modifier = modifier
            .testTag("human_avatar_card")
            .clip(RoundedCornerShape(32.dp))
            .clickable { onAvatarClick() },
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        border = BorderStroke(1.dp, Color(0xFFDBEAFE)), // border-blue-100
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(32.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFEFF6FF), // blue-50
                            Color(0xFFFFFFFF)  // white
                        )
                    )
                )
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Status Indicator Pill (Matches Design HTML)
            Surface(
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.9f),
                border = BorderStroke(1.dp, Color(0xFFEFF6FF)),
                shadowElevation = 1.dp,
                modifier = Modifier.padding(bottom = 14.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Pulsing Dot
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(
                                when (state) {
                                    AvatarGestureState.LISTENING -> Color(0xFF22C55E)
                                    AvatarGestureState.THINKING -> Color(0xFF8B5CF6)
                                    AvatarGestureState.SPEAKING -> Color(0xFF0284C7)
                                    AvatarGestureState.CELEBRATING -> Color(0xFF10B981)
                                    else -> Color(0xFF22C55E)
                                }
                            )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when (state) {
                            AvatarGestureState.LISTENING -> "Setu Mitra is listening..."
                            AvatarGestureState.THINKING -> "Setu Mitra is thinking..."
                            AvatarGestureState.SPEAKING -> "Setu Mitra is responding..."
                            AvatarGestureState.CELEBRATING -> "Grievance Logged! ✓"
                            else -> "Setu Mitra is ready"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF475569),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                }
            }

            // Human-like Assistant Character with Radiant Ring
            Box(
                modifier = Modifier
                    .size(150.dp)
                    .offset(y = breathingOffset.dp),
                contentAlignment = Alignment.Center
            ) {
                // Background animated pulse circles when listening / speaking
                if (state == AvatarGestureState.LISTENING || state == AvatarGestureState.SPEAKING) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = if (state == AvatarGestureState.LISTENING) Color(0xFF2563EB).copy(alpha = pulseAlpha1)
                            else Color(0xFF0284C7).copy(alpha = pulseAlpha1),
                            radius = (size.minDimension / 2f) * pulseWave1,
                            style = Stroke(width = 3.dp.toPx())
                        )
                    }
                }

                // Styled Avatar Portrait Frame with 4-border shadow
                Box(
                    modifier = Modifier
                        .size(136.dp)
                        .scale(avatarScale)
                        .shadow(12.dp, CircleShape, spotColor = Color(0xFF2563EB).copy(alpha = 0.35f))
                        .clip(CircleShape)
                        .border(4.dp, Color.White, CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFFBFDBFE), // blue-200
                                    Color(0xFF60A5FA), // blue-400
                                    Color(0xFF2563EB)  // blue-600
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    // Stylized Civic Officer Portrait
                    Image(
                        painter = painterResource(id = R.drawable.setu_mitra_avatar_1786889171135),
                        contentDescription = "Setu Mitra AI Civic Assistant",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }

                // Floating Action Status Micro Badge
                when (state) {
                    AvatarGestureState.LISTENING -> {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF2563EB),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(34.dp)
                                .border(2.5.dp, Color.White, CircleShape),
                            shadowElevation = 4.dp
                        ) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = "Mic active",
                                tint = Color.White,
                                modifier = Modifier
                                    .padding(7.dp)
                                    .scale(speakingJitter)
                            )
                        }
                    }
                    AvatarGestureState.SPEAKING -> {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF0284C7),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(34.dp)
                                .border(2.5.dp, Color.White, CircleShape),
                            shadowElevation = 4.dp
                        ) {
                            Icon(
                                imageVector = Icons.Default.RecordVoiceOver,
                                contentDescription = "Speaking",
                                tint = Color.White,
                                modifier = Modifier.padding(7.dp)
                            )
                        }
                    }
                    AvatarGestureState.THINKING -> {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF7C3AED),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(34.dp)
                                .border(2.5.dp, Color.White, CircleShape),
                            shadowElevation = 4.dp
                        ) {
                            Icon(
                                imageVector = Icons.Default.Psychology,
                                contentDescription = "Thinking",
                                tint = Color.White,
                                modifier = Modifier
                                    .padding(7.dp)
                                    .rotate(thinkingAngle)
                            )
                        }
                    }
                    AvatarGestureState.CELEBRATING -> {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF10B981),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(34.dp)
                                .border(2.5.dp, Color.White, CircleShape),
                            shadowElevation = 4.dp
                        ) {
                            Icon(
                                imageVector = Icons.Default.ThumbUp,
                                contentDescription = "Success",
                                tint = Color.White,
                                modifier = Modifier.padding(7.dp)
                            )
                        }
                    }
                    else -> {}
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Transcript / Speech Bubble (Matches Design HTML typography and tone)
            val displayText = currentSpeechSnippet ?: LocalizedStrings.get("assistant_greeting", language)
            Text(
                text = "\"$displayText\"",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                fontStyle = FontStyle.Italic,
                color = Color(0xFF1E293B), // slate-800
                textAlign = TextAlign.Center,
                lineHeight = 22.sp,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }
    }
}
