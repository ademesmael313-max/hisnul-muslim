package com.hisnulmuslim.amharic.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hisnulmuslim.amharic.R
import com.hisnulmuslim.amharic.ui.components.ScreenHeader
import com.hisnulmuslim.amharic.ui.components.contentSidePadding
import com.hisnulmuslim.amharic.ui.components.entrance
import com.hisnulmuslim.amharic.ui.components.glassBackdrop
import com.hisnulmuslim.amharic.ui.components.glassEdge
import com.hisnulmuslim.amharic.ui.components.isLightTheme
import com.hisnulmuslim.amharic.ui.components.pressable
import com.hisnulmuslim.amharic.ui.components.rememberEntranceGate
import com.hisnulmuslim.amharic.ui.components.sheenSweep
import com.hisnulmuslim.amharic.ui.theme.GoldBright
import com.hisnulmuslim.amharic.ui.theme.heroContent
import com.hisnulmuslim.amharic.ui.theme.heroGradient

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasbihScreen(
    count: Int,
    onCount: (Int) -> Unit,
    onReset: () -> Unit,
    onBack: () -> Unit,
) {
    var target by rememberSaveable { mutableIntStateOf(33) }
    val haptic = LocalHapticFeedback.current
    val entranceGate = rememberEntranceGate()
    val light = isLightTheme()
    val content = heroContent(light)
    val progress by animateFloatAsState(
        targetValue = (count.toFloat() / target.coerceAtLeast(1)).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 340),
        label = "tasbih-progress",
    )
    // A short pulse under the finger each time the count goes up.
    val pulse = remember { Animatable(1f) }
    val interaction = remember { MutableInteractionSource() }
    var initialised by remember { mutableStateOf(false) }
    LaunchedEffect(count) {
        if (initialised) {
            pulse.snapTo(0.95f)
            pulse.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium),
            )
        }
        initialised = true
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            ScreenHeader(
                title = stringResource(R.string.tasbih),
                kicker = stringResource(R.string.tasbih_phrase),
                onBack = onBack,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .glassBackdrop()
                .padding(innerPadding)
                .padding(horizontal = contentSidePadding(24.dp)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .size(262.dp)
                    .entrance(delayMillis = 40, distance = 24f),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    strokeWidth = 10.dp,
                    strokeCap = StrokeCap.Round,
                )
                Box(
                    modifier = Modifier
                        .size(218.dp)
                        .graphicsLayer {
                            scaleX = pulse.value
                            scaleY = pulse.value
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
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onCount(target)
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = count.toString(),
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = 62.sp,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = content,
                        )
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

            Spacer(Modifier.height(22.dp))
            Text(
                text = stringResource(R.string.tasbih_phrase),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (count >= target) {
                    stringResource(R.string.tasbih_completed)
                } else {
                    stringResource(R.string.tasbih_hint)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(33, 99, 100).forEach { option ->
                    FilterChip(
                        selected = target == option,
                        onClick = { target = option },
                        label = { Text(option.toString()) },
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            OutlinedButton(
                onClick = onReset,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.tasbih_reset))
            }
        }
    }
}
