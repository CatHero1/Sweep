package com.sweep.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sweep.app.ui.theme.DeleteRed
import com.sweep.app.ui.theme.KeepGreen
import kotlin.math.abs
import kotlinx.coroutines.launch

/** Direction a button (not a drag) asked the card to fly. */
enum class SwipeDir { LEFT, RIGHT }

/**
 * A single card the user can fling left (toss) or right (keep), by dragging or
 * via the [command] state set from buttons. [key] resets drag state per item.
 */
@Composable
fun SwipeCard(
    key: Any,
    onSwipedLeft: () -> Unit,   // toss / queue delete
    onSwipedRight: () -> Unit,  // keep / skip
    modifier: Modifier = Modifier,
    command: SwipeDir? = null,
    onCommandHandled: () -> Unit = {},
    content: @Composable () -> Unit
) {
    BoxWithConstraints(modifier = modifier) {
        val widthPx = constraints.maxWidth.toFloat()
        val threshold = widthPx * 0.28f
        val scope = rememberCoroutineScope()

        val offsetX = remember(key) { Animatable(0f) }
        val offsetY = remember(key) { Animatable(0f) }

        // Button-driven swipes.
        LaunchedEffect(command) {
            when (command) {
                SwipeDir.LEFT -> {
                    offsetX.animateTo(-widthPx * 1.6f, tween(240))
                    onSwipedLeft()
                    onCommandHandled()
                }
                SwipeDir.RIGHT -> {
                    offsetX.animateTo(widthPx * 1.6f, tween(240))
                    onSwipedRight()
                    onCommandHandled()
                }
                null -> {}
            }
        }

        val progress = (offsetX.value / threshold).coerceIn(-1f, 1f)
        val rotation = (offsetX.value / widthPx) * 14f

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = offsetX.value
                    translationY = offsetY.value
                    rotationZ = rotation
                }
                .pointerInput(key) {
                    detectDragGestures(
                        onDrag = { change, drag ->
                            change.consume()
                            scope.launch {
                                offsetX.snapTo(offsetX.value + drag.x)
                                offsetY.snapTo(offsetY.value + drag.y)
                            }
                        },
                        onDragEnd = {
                            when {
                                offsetX.value < -threshold -> scope.launch {
                                    offsetX.animateTo(-widthPx * 1.6f, tween(220))
                                    onSwipedLeft()
                                }
                                offsetX.value > threshold -> scope.launch {
                                    offsetX.animateTo(widthPx * 1.6f, tween(220))
                                    onSwipedRight()
                                }
                                else -> {
                                    scope.launch { offsetX.animateTo(0f, tween(220)) }
                                    scope.launch { offsetY.animateTo(0f, tween(220)) }
                                }
                            }
                        }
                    )
                }
        ) {
            content()

            if (progress < 0f) {
                StampBadge("TOSS", DeleteRed, abs(progress), Modifier.align(Alignment.TopEnd).padding(20.dp))
            }
            if (progress > 0f) {
                StampBadge("KEEP", KeepGreen, progress, Modifier.align(Alignment.TopStart).padding(20.dp))
            }
        }
    }
}

@Composable
private fun StampBadge(text: String, color: Color, alpha: Float, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .graphicsLayer { this.alpha = alpha.coerceIn(0f, 1f) }
            .clip(RoundedCornerShape(10.dp))
            .border(3.dp, color, RoundedCornerShape(10.dp))
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Text(text, color = color, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
    }
}
