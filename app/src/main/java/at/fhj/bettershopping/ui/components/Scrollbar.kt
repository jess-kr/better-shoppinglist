package at.fhj.bettershopping.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp

@Composable
fun Scrollbar(state: LazyListState, modifier: Modifier = Modifier) {
    var trackHeight by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current

    Box(
        modifier
            .fillMaxHeight()
            .width(24.dp)
            .onSizeChanged { trackHeight = it.height }
    ) {
        if (trackHeight == 0 || (!state.canScrollForward && !state.canScrollBackward)) return@Box

        // A LazyColumn only measures what is on screen, so position and size are
        // estimated in "items" instead of pixels.
        val layout = state.layoutInfo
        val first = state.firstVisibleItemIndex
        val visible = layout.visibleItemsInfo.filter { it.index >= first && it.size > 0 }
        if (visible.isEmpty()) return@Box

        val firstScrolled = state.firstVisibleItemScrollOffset.toFloat() / visible.first().size
        val visibleCount = visible.map { item ->
            if (item.index == first) {
                1f - firstScrolled
            } else {
                val shown = minOf(item.offset + item.size, layout.viewportEndOffset) - item.offset
                (shown.toFloat() / item.size).coerceIn(0f, 1f)
            }
        }.sum()

        val hiddenCount = (layout.totalItemsCount - visibleCount).coerceAtLeast(0.01f)
        val progress = ((first + firstScrolled) / hiddenCount).coerceIn(0f, 1f)
        val averageSize = visible.sumOf { it.size }.toFloat() / visible.size

        val minThumb = with(density) { 48.dp.toPx() }
        val thumbHeight = (trackHeight * visibleCount / layout.totalItemsCount)
            .coerceAtLeast(minThumb)
            .coerceAtMost(trackHeight.toFloat())
        val thumbTravel = trackHeight - thumbHeight

        val dragState = rememberDraggableState { delta ->
            if (thumbTravel > 0f) {
                state.dispatchRawDelta(delta * hiddenCount * averageSize / thumbTravel)
            }
        }

        // Touch area
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .offset { IntOffset(0, (progress * thumbTravel).toInt()) }
                .width(24.dp)
                .height(with(density) { thumbHeight.toDp() })
                .draggable(dragState, Orientation.Vertical)
        ) {
            // Visible bar
            Box(
                Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight()
                    .width(6.dp)
                    .background(Color.Gray, RoundedCornerShape(3.dp))
            )
        }
    }
}