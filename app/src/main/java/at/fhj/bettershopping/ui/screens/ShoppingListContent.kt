package at.fhj.bettershopping.ui.screens

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import at.fhj.bettershopping.R
import at.fhj.bettershopping.model.Category
import at.fhj.bettershopping.model.ItemListModel
import at.fhj.bettershopping.ui.components.AppTab
import at.fhj.bettershopping.ui.components.CategorySection
import at.fhj.bettershopping.ui.components.EmptyListMessage
import at.fhj.bettershopping.ui.components.SearchBar
import at.fhj.bettershopping.ui.components.Scrollbar
import at.fhj.bettershopping.ui.components.search

/** Search bar plus the items of the selected tab, grouped by category. */
@Composable
fun ShoppingListContent(
    selectedTab: AppTab,
    categories: List<Category>,
    itemViewModel: ItemListModel,
    modifier: Modifier = Modifier
) {
    val items by itemViewModel.items.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current

    val activeItems =
        if (selectedTab == AppTab.NEEDED) items.filter { it.needed }
        else items

    val filteredItems = search(query, activeItems).sortedWith(
        compareBy(String.CASE_INSENSITIVE_ORDER) { it.name }
    )

    val listState = rememberLazyListState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(onTap = { focusManager.clearFocus() })
            }
    ) {
        SearchBar(
            query = query,
            onQueryChange = { query = it }
        )

        Spacer(Modifier.height(dimensionResource(R.dimen.general_padding)))

        if (filteredItems.isEmpty()) {
            EmptyListMessage(
                text = stringResource(
                    if (selectedTab == AppTab.NEEDED) R.string.empty_needed_items
                    else R.string.empty_all_items
                )
            )
        } else {
            Box(Modifier.fillMaxSize()) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize()
                ) {
                    for (category in categories) {
                        CategorySection(
                            selectedTab = selectedTab,
                            category = category,
                            allItems = filteredItems,
                            onToggleNeeded = { itemViewModel.toggleNeeded(it) },
                            onToggleDone = { itemViewModel.toggleDone(it) },
                            onResetItemState = { itemViewModel.resetItemState(it) }
                        )
                    }
                }

                Scrollbar(
                    listState,
                    modifier = Modifier.align(Alignment.CenterEnd)
                )
            }
        }
    }
}
