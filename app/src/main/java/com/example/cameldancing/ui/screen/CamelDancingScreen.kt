package com.example.cameldancing.ui.screen

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.repeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.painter.ResourcePainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import com.example.cameldancing.R

@Composable
fun CamelDancingScreen() {
    var isAnimating by remember { mutableStateOf(false) }
    var animationSpeed by remember { mutableStateOf(1.0f) }
    
    val camelPainter: Painter = painterResource(id = R.drawable.camel_frame_0)
    
    val rotation by animateFloatAsState(
        targetValue = if (isAnimating) 360f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = androidx.compose.animation.core.LinearEasing),
            repeatMode = androidx.compose.animation.core.RepeatMode.Restart
        ),
        label = "rotation"
    )
    
    val bounce by animateFloatAsState(
        targetValue = if (isAnimating) 1f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, delayMillis = 0, easing = androidx.compose.animation.core.EasingInOut),
            repeatMode = androidx.compose.animation.core.RepeatMode.Reverse
        ),
        label = "bounce"
    )
    
    val scale by animateFloatAsState(
        targetValue = if (isAnimating) 1.15f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, delayMillis = 0, easing = androidx.compose.animation.core.EasingInOut),
            repeatMode = androidx.compose.animation.core.RepeatMode.Reverse
        ),
        label = "scale"
    )
    
    val tilt by animateFloatAsState(
        targetValue = if (isAnimating) 15f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(500, delayMillis = 0, easing = androidx.compose.animation.core.EasingInOut),
            repeatMode = androidx.compose.animation.core.RepeatMode.Reverse
        ),
        label = "tilt"
    )
    
    val spinDegrees = rotation * animationSpeed
    val bounceOffset = bounce * 30f * animationSpeed
    val currentScale = 1f + (scale - 1f) * animationSpeed
    val currentTilt = tilt * animationSpeed * (if ((bounce / 0.5f).toInt() % 2 == 0) 1f else -1f)
    
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            elevation = 8.dp
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Dancing Camel",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = androidx.compose.ui.graphics.Color(0xFF6D4C41)
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.size(16.dp))
                
                androidx.compose.ui.graphics.painter.ImageBitmap.asImageBitmap(camelPainter).let { bitmap ->
                    androidx.compose.foundation.Image(
                        painter = camelPainter,
                        contentDescription = "Dancing camel",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(280.dp)
                            .graphicsLayer {
                                rotationZ = spinDegrees
                                scaleX = currentScale
                                scaleY = currentScale
                                translationY = -bounceOffset
                                rotationX = currentTilt
                                transformOrigin = androidx.compose.ui.graphics.AndroidTransformOrigin(0.5f, 0.5f)
                            }
                    )
                }
                
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.size(24.dp))
                
                LoadingSpinner(isVisible = isAnimating)
                
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.size(32.dp))
                
                Button(
                    onClick = { isAnimating = !isAnimating },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                ) {
                    Text(
                        text = if (isAnimating) "Stop Dancing" else "Start Dancing",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.size(16.dp))
                
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Text(
                        text = "Animation Speed: ${String.format("%.1f", animationSpeed)}x",
                        fontSize = 14.sp,
                        color = androidx.compose.ui.graphics.Color(0xFF79747E)
                    )
                    Slider(
                        value = animationSpeed,
                        onValueChange = { animationSpeed = it.clamp(0.2f, 3f) },
                        valueRange = 0.2f..3f,
                        steps = 14,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
fun LoadingSpinner(isVisible: Boolean) {
    if (!isVisible) return
    
    val rotation by animateFloatAsState(
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = androidx.compose.animation.core.LinearEasing),
            repeatMode = androidx.compose.animation.core.RepeatMode.Restart
        ),
        label = "spinner rotation"
    )
    
    androidx.compose.foundation.Box(
        modifier = Modifier.size(60.dp)
            .graphicsLayer {
                rotationZ = rotation
            }
    ) {
        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 4f
            val centerX = size.width / 2f
            val centerY = size.height / 2f
            val radius = (size.width - strokeWidth) / 2f
            
            drawArc(
                color = androidx.compose.ui.graphics.Color(0xFF6D4C41),
                startAngle = 0f,
                sweepAngle = 270f,
                useCenter = false,
                style = androidx.compose.ui.draw.Stroke(width = strokeWidth, cap = androidx.compose.ui.graphics.StrokeCap.Round),
                topLeft = androidx.compose.ui.geometry.Offset(centerX - radius, centerY - radius),
                size = androidx.compose.ui.geometry.Size(2 * radius, 2 * radius)
            )
            
            drawArc(
                color = androidx.compose.ui.graphics.Color(0xFFD7CCC8),
                startAngle = 270f,
                sweepAngle = 90f,
                useCenter = false,
                style = androidx.compose.ui.draw.Stroke(width = strokeWidth, cap = androidx.compose.ui.graphics.StrokeCap.Round),
                topLeft = androidx.compose.ui.geometry.Offset(centerX - radius, centerY - radius),
                size = androidx.compose.ui.geometry.Size(2 * radius, 2 * radius)
            )
        }
    }
}
