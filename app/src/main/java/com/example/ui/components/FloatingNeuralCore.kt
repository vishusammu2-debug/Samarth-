package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.data.CoreState
import com.example.ui.theme.NuetronCrimson
import com.example.ui.theme.NuetronElectricBlue
import com.example.ui.theme.NuetronEmerald
import com.example.ui.theme.NuetronIcyCyan
import com.example.ui.theme.NuetronMidnightNavy
import com.example.ui.theme.NuetronObsidian
import com.example.ui.theme.NuetronSilver
import com.example.ui.theme.NuetronViolet
import kotlin.math.roundToInt

/**
 * NUETRON Floating Neural Core:
 * - Circular futuristic metallic core with electric-blue central N symbol
 * - Rotating silver orbital rings & subtle cyan energy pulse strictly clipped inside the circle
 * - No external glow outside the circle
 * - Battery-safe: rotation animation pauses when SLEEPING
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NeuralCoreOrb(
    coreState: CoreState,
    size: Dp = 116.dp,
    modifier: Modifier = Modifier,
    testTag: String = "neural_core_button",
    onTap: () -> Unit,
    onLongPress: () -> Unit = {}
) {
    val active = coreState != CoreState.SLEEPING
    val transition = rememberInfiniteTransition(label = "neural_core")

    val orbitAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when (coreState) {
                    CoreState.THINKING -> 2400
                    CoreState.LISTENING, CoreState.SPEAKING -> 3400
                    CoreState.IDLE -> 7000
                    CoreState.ERROR -> 3000
                    CoreState.SLEEPING -> 12000
                },
                easing = LinearEasing
            )
        ),
        label = "orbit_angle"
    )

    val pulseScale by transition.animateFloat(
        initialValue = 0.86f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    val stateScale by animateFloatAsState(
        targetValue = when (coreState) {
            CoreState.LISTENING, CoreState.SPEAKING -> 1.04f
            CoreState.SLEEPING -> 0.94f
            else -> 1f
        },
        animationSpec = spring(),
        label = "state_scale"
    )

    val accentColor = when (coreState) {
        CoreState.IDLE -> NuetronIcyCyan
        CoreState.LISTENING -> NuetronEmerald
        CoreState.THINKING -> NuetronViolet
        CoreState.SPEAKING -> NuetronElectricBlue
        CoreState.SLEEPING -> Color(0xFF475569)
        CoreState.ERROR -> NuetronCrimson
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .testTag(testTag)
            .semantics {
                contentDescription = "NUETRON Neural Core (${coreState.label})"
            }
            .combinedClickable(
                role = Role.Button,
                onClick = onTap,
                onLongClick = onLongPress
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val diameter = kotlin.math.min(this.size.width, this.size.height) * stateScale
            val radius = diameter / 2f
            val center = Offset(this.size.width / 2f, this.size.height / 2f)

            // Dark metallic core base strictly inside circle
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        NuetronMidnightNavy,
                        NuetronObsidian
                    ),
                    center = center,
                    radius = radius
                ),
                radius = radius,
                center = center
            )

            // Internal cyan energy pulse (strictly inside circle)
            val energyRadius = radius * (if (active) 0.72f * pulseScale else 0.55f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accentColor.copy(alpha = if (active) 0.36f else 0.12f),
                        NuetronElectricBlue.copy(alpha = if (active) 0.14f else 0.04f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = energyRadius
                ),
                radius = energyRadius,
                center = center
            )

            // Outer metallic silver rim
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(
                        NuetronSilver.copy(alpha = 0.9f),
                        Color(0xFF4B607F),
                        NuetronSilver.copy(alpha = 0.8f)
                    )
                ),
                radius = radius - 2.dp.toPx(),
                center = center,
                style = Stroke(width = 2.dp.toPx())
            )

            // Rotating silver & cyan orbital arcs inside circle
            val rotation = if (active) orbitAngle else 0f
            rotate(degrees = rotation, pivot = center) {
                val r1 = radius * 0.84f
                drawArc(
                    color = NuetronSilver.copy(alpha = 0.75f),
                    startAngle = 15f,
                    sweepAngle = 110f,
                    useCenter = false,
                    topLeft = Offset(center.x - r1, center.y - r1),
                    size = Size(r1 * 2f, r1 * 2f),
                    style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
                )
                drawArc(
                    color = accentColor.copy(alpha = 0.9f),
                    startAngle = 195f,
                    sweepAngle = 100f,
                    useCenter = false,
                    topLeft = Offset(center.x - r1, center.y - r1),
                    size = Size(r1 * 2f, r1 * 2f),
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            rotate(degrees = -rotation * 0.75f, pivot = center) {
                val r2 = radius * 0.68f
                drawArc(
                    color = NuetronElectricBlue.copy(alpha = 0.85f),
                    startAngle = 60f,
                    sweepAngle = 130f,
                    useCenter = false,
                    topLeft = Offset(center.x - r2, center.y - r2),
                    size = Size(r2 * 2f, r2 * 2f),
                    style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
                )
                drawArc(
                    color = NuetronSilver.copy(alpha = 0.45f),
                    startAngle = 240f,
                    sweepAngle = 95f,
                    useCenter = false,
                    topLeft = Offset(center.x - r2, center.y - r2),
                    size = Size(r2 * 2f, r2 * 2f),
                    style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // Central metallic & electric-blue 'N' emblem
            val nPad = radius * 0.31f
            val nPath = Path().apply {
                moveTo(center.x - nPad, center.y + nPad)
                lineTo(center.x - nPad, center.y - nPad)
                lineTo(center.x + nPad, center.y + nPad)
                lineTo(center.x + nPad, center.y - nPad)
            }
            drawPath(
                path = nPath,
                brush = Brush.linearGradient(
                    colors = listOf(NuetronSilver, NuetronIcyCyan, NuetronElectricBlue)
                ),
                style = Stroke(
                    width = (radius * 0.14f).coerceAtLeast(3.dp.toPx()),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
        }
    }
}

/**
 * In-app draggable Floating Neural Core bubble visible across screens without requiring extra permissions.
 */
@Composable
fun DraggableFloatingCoreBubble(
    coreState: CoreState,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val bubbleSize = 58.dp
        val bubblePx = with(density) { bubbleSize.toPx() }
        val maxXPx = with(density) { maxWidth.toPx() } - bubblePx - with(density) { 12.dp.toPx() }
        val maxYPx = with(density) { maxHeight.toPx() } - bubblePx - with(density) { 96.dp.toPx() }

        var offsetX by remember { mutableFloatStateOf(maxXPx.coerceAtLeast(16f)) }
        var offsetY by remember { mutableFloatStateOf((maxYPx * 0.58f).coerceAtLeast(120f)) }

        NeuralCoreOrb(
            coreState = coreState,
            size = bubbleSize,
            testTag = "draggable_floating_core",
            onTap = onTap,
            onLongPress = onLongPress,
            modifier = Modifier
                .offset {
                    IntOffset(
                        offsetX.coerceIn(12f, maxXPx.coerceAtLeast(12f)).roundToInt(),
                        offsetY.coerceIn(72f, maxYPx.coerceAtLeast(72f)).roundToInt()
                    )
                }
                .pointerInput(maxXPx, maxYPx) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        offsetX = (offsetX + dragAmount.x).coerceIn(12f, maxXPx.coerceAtLeast(12f))
                        offsetY = (offsetY + dragAmount.y).coerceIn(72f, maxYPx.coerceAtLeast(72f))
                    }
                }
        )
    }
}
