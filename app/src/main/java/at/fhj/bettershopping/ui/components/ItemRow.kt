package at.fhj.bettershopping.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import at.fhj.bettershopping.R
import at.fhj.bettershopping.model.Item

@Composable
fun ItemRow(
    allItemView: Boolean,
    modifier: Modifier = Modifier,
    item: Item,
    onToggleNeeded: (Item) -> Unit = {},
    onToggleDone: (Item) -> Unit = {},
    onResetItemState: (Item) -> Unit = {}
) {
    var isDone by remember(item.documentId, item.done) { mutableStateOf(item.done) }
    var isNeeded by remember(item.documentId, item.needed) { mutableStateOf(item.needed) }

    val toggleDone = {
        isDone = !isDone
        onToggleDone(item)
    }

    val toggleNeeded = {
        isNeeded = !isNeeded
        onToggleNeeded(item)
    }

    val swipeState = rememberSwipeToDismissBoxState()

    LaunchedEffect(swipeState.currentValue) {
        if (swipeState.currentValue == SwipeToDismissBoxValue.EndToStart) {
            if (allItemView) {
                toggleNeeded()
            } else {
                isDone = false
                isNeeded = false
                onResetItemState(item)
            }
            swipeState.snapTo(SwipeToDismissBoxValue.Settled)
        }
    }

    val shape = RoundedCornerShape(
        bottomEnd = dimensionResource(R.dimen.corner_radius),
        topEnd = dimensionResource(R.dimen.corner_radius)
    )

    SwipeToDismissBox(
        state = swipeState,
        enableDismissFromStartToEnd = false,
        enableDismissFromEndToStart = true,
        backgroundContent = {
            if (swipeState.dismissDirection == SwipeToDismissBoxValue.EndToStart) {
                ItemSwipeBackground(
                    allItemView = allItemView,
                    isNeeded = isNeeded,
                    shape = shape
                )
            }
        },
        modifier = modifier
            .fillMaxWidth()
            .padding(
                end = dimensionResource(R.dimen.general_padding),
                bottom = dimensionResource(R.dimen.small_padding)
            )
    ) {
        Surface(
            color = colorResource(R.color.sage_green).copy(alpha = 0.5f)
                .compositeOver(MaterialTheme.colorScheme.background),
            shape = shape,
            modifier = Modifier.fillMaxWidth()
        ) {
            ItemListItem(
                allItemView = allItemView,
                item = item,
                isDone = isDone,
                onToggleNeeded = onToggleNeeded,
                onToggleDone = toggleDone
            )
        }
    }
}
