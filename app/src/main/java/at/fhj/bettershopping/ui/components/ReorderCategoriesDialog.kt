package at.fhj.bettershopping.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import at.fhj.bettershopping.R
import at.fhj.bettershopping.model.Category

private const val MAX_SCROLL_PER_FRAME = 20f

private val Category.reorderKey: String
    get() = displayName

private class DragReorderState(
    private val categories: SnapshotStateList<Category>,
    val listState: LazyListState
) {
    var draggedKey by mutableStateOf<String?>(null)
        private set

    var dragOffset by mutableFloatStateOf(0f)
        private set

    private val draggedItem
        get() = listState.layoutInfo.visibleItemsInfo.firstOrNull { it.key == draggedKey }

    fun start(key: String) {
        draggedKey = key
        dragOffset = 0f
    }

    fun stop() {
        draggedKey = null
        dragOffset = 0f
    }

    fun drag(delta: Float) {
        dragOffset += delta
        moveIfNeeded()
    }

    fun move(from: Int, to: Int) {
        val first = listState.firstVisibleItemIndex
        if (from == first || to == first) {
            listState.requestScrollToItem(first, listState.firstVisibleItemScrollOffset)
        }
        categories.add(to, categories.removeAt(from))
    }

    private fun moveIfNeeded() {
        val current = draggedItem ?: return
        val from = categories.indexOfFirst { it.reorderKey == draggedKey }
        if (from < 0 || current.index != from) return

        val layout = listState.layoutInfo
        val center = (current.offset + dragOffset + current.size / 2f).coerceIn(
            layout.viewportStartOffset.toFloat(),
            (layout.viewportEndOffset - 1).toFloat()
        )
        val target = layout.visibleItemsInfo.firstOrNull {
            it.key != draggedKey && center >= it.offset && center <= it.offset + it.size
        } ?: return

        val newOffset = if (target.index > from) {
            target.offset + target.size - current.size
        } else {
            target.offset
        }
        move(from, target.index)
        dragOffset += current.offset - newOffset
    }

    /** Scrolls the list while the dragged row is held beyond its top or bottom edge. */
    suspend fun autoScroll() {
        while (draggedKey != null) {
            withFrameNanos { }
            val current = draggedItem ?: continue
            val layout = listState.layoutInfo
            val top = current.offset + dragOffset
            val bottom = top + current.size

            val overshoot = when {
                top < layout.viewportStartOffset -> top - layout.viewportStartOffset
                bottom > layout.viewportEndOffset -> bottom - layout.viewportEndOffset
                else -> 0f
            }
            if (overshoot != 0f) {
                val scrolled = listState.scrollBy(
                    overshoot.coerceIn(-MAX_SCROLL_PER_FRAME, MAX_SCROLL_PER_FRAME)
                )
                dragOffset += scrolled
                moveIfNeeded()
            }
        }
    }
}

@Composable
fun ReorderCategoriesDialog(
    initialCategories: List<Category>,
    onDismiss: () -> Unit,
    onSaveOrder: (List<Category>) -> Unit
) {
    val categoryList = remember { mutableStateListOf(*initialCategories.toTypedArray()) }
    val listState = rememberLazyListState()
    val dragState = remember(listState) { DragReorderState(categoryList, listState) }

    LaunchedEffect(dragState.draggedKey) {
        dragState.autoScroll()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.reorder_categories),
                fontWeight = FontWeight.Bold,
                color = colorResource(R.color.dark_brown)
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.reorder_instruction),
                    fontSize = 14.sp,
                    color = colorResource(R.color.dark_brown).copy(alpha = 0.8f)
                )

                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.general_padding)))

                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                ) {
                    itemsIndexed(
                        items = categoryList,
                        key = { _, category -> category.reorderKey }
                    ) { index, category ->
                        val key = category.reorderKey
                        val isDragged = dragState.draggedKey == key

                        val movement = if (isDragged) {
                            Modifier
                                .zIndex(1f)
                                .graphicsLayer { translationY = dragState.dragOffset }
                        } else {
                            Modifier.animateItem()
                        }

                        Row(
                            modifier = movement
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .background(
                                    color = colorResource(R.color.sage_green)
                                        .copy(alpha = if (isDragged) 0.7f else 0.3f),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(end = 12.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Drag handle
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .pointerInput(key) {
                                        detectVerticalDragGestures(
                                            onDragStart = { dragState.start(key) },
                                            onDragEnd = { dragState.stop() },
                                            onDragCancel = { dragState.stop() },
                                            onVerticalDrag = { change, amount ->
                                                change.consume()
                                                dragState.drag(amount)
                                            }
                                        )
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "☰",
                                    fontSize = 18.sp,
                                    color = colorResource(R.color.dark_brown)
                                )
                            }

                            Text(
                                text = category.displayName,
                                fontWeight = FontWeight.SemiBold,
                                color = colorResource(R.color.dark_brown),
                                modifier = Modifier.weight(1f)
                            )

                            Row {
                                IconButton(
                                    onClick = {
                                        if (index > 0) dragState.move(index, index - 1)
                                    },
                                    enabled = index > 0
                                ) {
                                    Text(
                                        text = "▲",
                                        color = if (index > 0) colorResource(R.color.dark_brown) else colorResource(R.color.dark_brown).copy(alpha = 0.3f)
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        if (index < categoryList.lastIndex) dragState.move(index, index + 1)
                                    },
                                    enabled = index < categoryList.lastIndex
                                ) {
                                    Text(
                                        text = "▼",
                                        color = if (index < categoryList.lastIndex) colorResource(R.color.dark_brown) else colorResource(R.color.dark_brown).copy(alpha = 0.3f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSaveOrder(categoryList.toList()) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorResource(R.color.sage_green)
                )
            ) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        },
        containerColor = colorResource(R.color.bg_beige)
    )
}