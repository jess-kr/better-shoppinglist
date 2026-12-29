package at.fhj.bettershopping.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import at.fhj.bettershopping.R
import at.fhj.bettershopping.model.Category
import at.fhj.bettershopping.model.Item

/** Adds a category's header and item rows to a LazyColumn. Empty categories are skipped. */
@OptIn(ExperimentalFoundationApi::class)
fun LazyListScope.CategorySection(
    selectedTab: AppTab,
    category: Category,
    allItems: List<Item>,
    onToggleNeeded: (Item) -> Unit = {},
    onToggleDone: (Item) -> Unit = {},
    onResetItemState: (Item) -> Unit = {}
) {
    val categoryItems = allItems.filter { it.category?.id == category.documentId }
    if (categoryItems.isEmpty()) return

    stickyHeader {
        CategoryHeader(
            category = category,
            modifier = Modifier.padding(bottom = dimensionResource(R.dimen.small_padding))
        )
    }

    items(categoryItems, key = { it.documentId.ifBlank { it.name } }) { item ->
        ItemRow(
            allItemView = (selectedTab == AppTab.ALL),
            item = item,
            onToggleNeeded = onToggleNeeded,
            onToggleDone = onToggleDone,
            onResetItemState = onResetItemState,
            modifier = Modifier.animateItem()
        )
    }
}
