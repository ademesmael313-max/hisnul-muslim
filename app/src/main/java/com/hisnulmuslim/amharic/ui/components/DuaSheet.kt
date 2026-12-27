package com.hisnulmuslim.amharic.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.annotation.StringRes
import androidx.compose.ui.unit.dp
import com.hisnulmuslim.amharic.R
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/** The sheets the reader can raise over itself, with the title the frame shows. */
enum class DuaSheet(@StringRes val title: Int) {
    SEARCH(R.string.search),
    FAVORITES(R.string.favorites),
    DISPLAY(R.string.display_settings),
}

/**
 * One controller for the app: raising a sheet is a UI gesture, not navigation,
 * so the reader underneath stays composed (and keeps its scroll position).
 */
@Stable
class DuaSheetController {
    var current by mutableStateOf<DuaSheet?>(null)
        private set

    fun open(sheet: DuaSheet) {
        current = sheet
    }

    fun close() {
        current = null
    }
}

/**
 * Null outside [DuaSheetHost], so screens can be previewed and screenshotted
 * without a host — the entry points simply do nothing there.
 */
val LocalDuaSheetController = staticCompositionLocalOf<DuaSheetController?> { null }

/** How dark the page behind gets at full height. */
private const val SCRIM_ALPHA = 0.42f

/** How far the page behind recedes. */
private const val BACKGROUND_SCALE = 0.97f

/** Corner the page behind gains as the sheet rises. */
private val BACKGROUND_CORNER = 20.dp

/** Corner the sheet carries. */
private val SheetCorner = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)

/** Fraction of the screen a sheet may take before the page behind is lost. */
private const val SHEET_HEIGHT_FRACTION = 0.9f

/**
 * Hosts the modal sheets above [content].
 *
 * The page underneath is not a static backdrop: it dips to
 * [BACKGROUND_SCALE] and rounds its corners as the sheet rises, both driven by
 * the same `0f..1f` progress the scrim uses, so dragging the sheet halfway
 * leaves the page halfway receded. Dragging the handle past
 * [DISMISS_THRESHOLD] (or flicking it) settles the sheet closed; the back
 * gesture closes it too, instead of popping the reader.
 */
@Composable
fun DuaSheetHost(
    controller: DuaSheetController,
    modifier: Modifier = Modifier,
    sheet: @Composable ColumnScope.(DuaSheet) -> Unit,
    content: @Composable () -> Unit,
) {
    val progress = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    // Kept while the sheet animates out, so its content does not vanish early.
    var hosted by remember { mutableStateOf(controller.current) }

    LaunchedEffect(controller.current) {
        val requested = controller.current
        if (requested != null) {
            hosted = requested
            progress.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            )
        } else if (hosted != null) {
            progress.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
            )
            hosted = null
        }
    }

    BackHandler(enabled = hosted != null) { controller.close() }

    BoxWithConstraints(modifier.fillMaxSize()) {
        val heightPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)
        val openSheet = hosted

        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val p = progress.value
                        val scale = 1f - (1f - BACKGROUND_SCALE) * p
                        scaleX = scale
                        scaleY = scale
                        shape = RoundedCornerShape(BACKGROUND_CORNER * p)
                        clip = p > 0.001f
                    },
            ) {
                content()
            }
        }

        // Scrim: drawn, not laid out, so only the draw phase reruns while the
        // user drags. Tapping it lowers the sheet.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (openSheet != null) {
                        Modifier.pointerInput(Unit) {
                            detectTapGestures { controller.close() }
                        }
                    } else {
                        Modifier
                    },
                )
                .drawBehind {
                    val alpha = SCRIM_ALPHA * progress.value
                    if (alpha > 0.001f) drawRect(Color.Black.copy(alpha = alpha))
                },
        )

        if (openSheet != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    // The IME inset is taken before the sheet is sized, so the pane
                    // ends up resting on the keyboard instead of stretching under it,
                    // and it follows the keyboard as it slides in and out.
                    .imePadding()
                    .fillMaxHeight(SHEET_HEIGHT_FRACTION)
                    .offset { IntOffset(0, ((1f - progress.value) * heightPx).roundToInt()) },
            ) {
                val dragState = rememberDraggableState { delta ->
                    val next = (progress.value - delta / (heightPx * SHEET_HEIGHT_FRACTION))
                        .coerceIn(0f, 1f)
                    scope.launch { progress.snapTo(next) }
                }
                DuaSheetFrame(
                    modifier = Modifier.fillMaxSize(),
                    title = stringResource(openSheet.title),
                    onClose = controller::close,
                    dragModifier = Modifier.draggable(
                        state = dragState,
                        orientation = Orientation.Vertical,
                        onDragStopped = { velocity ->
                            val flung = velocity > 900f
                            val draggedPastHalf = progress.value < 0.72f
                            if (flung || draggedPastHalf) {
                                controller.close()
                            } else {
                                progress.animateTo(
                                    targetValue = 1f,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioNoBouncy,
                                        stiffness = Spring.StiffnessMediumLow,
                                    ),
                                )
                            }
                        },
                    ),
                ) {
                    sheet(openSheet)
                }
            }
        }
    }
}

/**
 * The sheet's chrome: a subtle handle, a title, a close affordance and a solid
 * pane with a hairline rim, matching the glass cards the page is built from.
 */
@Composable
internal fun DuaSheetFrame(
    title: String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    dragModifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .clip(SheetCorner)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.20f), SheetCorner),
    ) {
        Column(modifier = dragModifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp)
                    .align(Alignment.CenterHorizontally)
                    .size(width = 36.dp, height = 4.dp)
                    .background(
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.32f),
                        CircleShape,
                    ),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 12.dp, top = 10.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                HeaderIcon(
                    icon = Icons.Filled.Close,
                    label = stringResource(R.string.close),
                    onClick = onClose,
                )
            }
        }
        content()
    }
}
