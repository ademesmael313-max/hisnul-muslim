package com.hisnulmuslim.amharic.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hisnulmuslim.amharic.ui.theme.GoldBright
import com.hisnulmuslim.amharic.ui.theme.heroContent
import com.hisnulmuslim.amharic.ui.theme.heroGradient
import kotlinx.coroutines.launch

/** Diameter of the whole dial, ring included. */
private val DialSize = 262.dp

/** Diameter of the tappable glass disc sitting inside the ring. */
private val DiscSize = 218.dp

/** How thick the progress ring is. */
private val RingStroke = 10.dp

/**
 * The tasbih counter: a spring-animated arc that fills as the count climbs, a
 * glass disc you tap to count, and a number that rolls upward on each count.
 *
 * Everything that reacts to a tap lives in here — the press dip, the haptics,
 * the digit roll and the completion ripple — so [TasbihScreen] stays layout and
 * copy, and the interaction can be previewed or screenshot in isolation.
 */
@Composable
fun TasbihDial(
    count: Int,
    target: Int,
    entranceGate: EntranceGate,
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val light = isLightTheme()
    val content = heroContent(light)
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val interaction = remember { MutableInteractionSource() }
    val arcColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)

    // The arc itself. A damped spring (no tween) is what gives the count its
    // weight: it overshoots a hair and settles instead of snapping, and the same
    // spring unwinds the arc when the counter is reset.
    val progress by animateFloatAsState(
        targetValue = (count.toFloat() / target.coerceAtLeast(1)).coerceIn(0f, 1f),
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "tasbih-progress",
    )

    // Tap dip: snap to 0.94 under the finger, then spring back to rest.
    val dip = remember { Animatable(1f) }
    // Completion pulse: 0..1 over ~450 ms, drawn as a ring travelling outward.
    val ripple = remember { Animatable(0f) }
    var previousCount by remember { mutableIntStateOf(count) }

    LaunchedEffect(count) {
        val justCompleted = previousCount < target && count >= target
        previousCount = count
        if (justCompleted) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            ripple.snapTo(0f)
            ripple.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 450, easing = LinearOutSlowInEasing),
            )
        }
    }

    Box(
        modifier = modifier.size(DialSize),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = RingStroke.toPx()
            val inset = stroke / 2f
            val arcSize = Size(size.width - stroke, size.height - stroke)
            val ringRadius = arcSize.width / 2f
            val sweep = progress.coerceIn(0f, 1f) * 360f

            // Track first, so the filled arc always sits on top of it.
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            // A zero sweep with a round cap would paint a dot, so skip it.
            if (sweep > 0.5f) {
                drawArc(
                    color = arcColor,
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
            }

            // Completion pulse: a soft gold ring that widens from just inside
            // the arc to the arc itself while fading out. Two strokes fake a
            // glow without a blur layer, so it stays crisp and cheap.
            val pulse = ripple.value
            if (pulse > 0.001f && pulse < 1f) {
                val eased = FastOutSlowInEasing.transform(pulse)
                val radius = ringRadius - 22.dp.toPx() + 18.dp.toPx() * eased
                val alpha = (1f - pulse) * (1f - pulse)
                drawCircle(
                    color = GoldBright.copy(alpha = alpha * 0.22f),
                    radius = radius,
                    style = Stroke(width = 12.dp.toPx()),
                )
                drawCircle(
                    color = GoldBright.copy(alpha = alpha * 0.6f),
                    radius = radius,
                    style = Stroke(width = 2.5.dp.toPx()),
                )
            }
        }

        Box(
            modifier = Modifier
                .size(DiscSize)
                .graphicsLayer {
                    scaleX = dip.value
                    scaleY = dip.value
                }
                .clip(CircleShape)
                .background(Brush.linearGradient(heroGradient(light)))
                .glassEdge(CircleShape)
                .sheenSweep(
                    gate = entranceGate,
                    key = "tasbih-sheen",
                    delayMillis = 380,
                )
                .pressable(interaction, scale = 0.965f)
                .clickable(
                    interactionSource = interaction,
                    indication = LocalIndication.current,
                ) {
                    scope.launch {
                        dip.snapTo(0.94f)
                        dip.animateTo(
                            targetValue = 1f,
                            animationSpec = spring(
                                dampingRatio = 0.72f,
                                stiffness = Spring.StiffnessMedium,
                            ),
                        )
                    }
                    // The tap that completes the target gets the heavier
                    // LongPress buzz from the completion effect instead, so the
                    // last count does not fire two haptics at once.
                    val completesTarget = count < target && count + 1 >= target
                    if (!completesTarget) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    onTap()
                },
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                AnimatedContent(
                    targetState = count,
                    transitionSpec = {
                        // Digits roll in the direction the count moved: up on an
                        // increment, back down when the counter is reset.
                        val up = targetState > initialState
                        val offset = { height: Int -> if (up) height else -height }
                        (
                            slideInVertically(
                                animationSpec = tween(140, easing = FastOutSlowInEasing),
                                initialOffsetY = offset,
                            ) + fadeIn(tween(140))
                            ) togetherWith (
                            slideOutVertically(
                                animationSpec = tween(140, easing = FastOutSlowInEasing),
                                targetOffsetY = { height -> -offset(height) },
                            ) + fadeOut(tween(140))
                            ) using SizeTransform(clip = false)
                    },
                    label = "tasbih-count",
                ) { value ->
                    Text(
                        text = value.toString(),
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 62.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = content,
                    )
                }
                Text(
                    text = "/ $target",
                    style = MaterialTheme.typography.titleMedium,
                    color = content.copy(alpha = 0.7f),
                )
            }
            Box(
                Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 18.dp)
                    .size(width = 34.dp, height = 3.dp)
                    .background(GoldBright.copy(alpha = 0.75f), RoundedCornerShape(2.dp)),
            )
        }
    }
}
