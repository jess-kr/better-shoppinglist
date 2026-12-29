package at.fhj.bettershopping.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import at.fhj.bettershopping.model.CategoryModel
import at.fhj.bettershopping.model.ItemListModel
import at.fhj.bettershopping.ui.components.AddItemButton
import at.fhj.bettershopping.ui.components.AddItemDialog
import at.fhj.bettershopping.ui.components.AppTab
import at.fhj.bettershopping.ui.components.BottomBar
import at.fhj.bettershopping.ui.components.ReorderCategoriesDialog

@Composable
fun ShoppingScreen(
    catViewModel: CategoryModel = viewModel(),
    itemViewModel: ItemListModel = viewModel()
) {
    var selectedTab by remember { mutableStateOf(AppTab.NEEDED) }
    var showAddItemDialog by remember { mutableStateOf(false) }
    var showReorderDialog by remember { mutableStateOf(false) }

    val categories by catViewModel.categories.collectAsStateWithLifecycle()
    val isCatLoading by catViewModel.isLoading.collectAsStateWithLifecycle()
    val isItemsLoading by itemViewModel.isLoading.collectAsStateWithLifecycle()
    // Keep items subscribed while the splash screen is visible, otherwise loading may never start.
    itemViewModel.items.collectAsStateWithLifecycle()
    val isLoading = isCatLoading || isItemsLoading

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (!isLoading) {
                BottomBar(
                    selectedTab = selectedTab,
                    onTabSelected = { selectedTab = it },
                    onReorderClick = { showReorderDialog = true }
                )
            }
        },
        floatingActionButton = {
            if (!isLoading && selectedTab == AppTab.ALL) {
                AddItemButton(onClick = { showAddItemDialog = true })
            }
        }
    ) { innerPadding ->
        AnimatedContent(
            targetState = isLoading,
            label = "SplashTransition"
        ) { loading ->
            if (loading) {
                SplashScreen(modifier = Modifier.padding(innerPadding))
            } else {
                ShoppingListContent(
                    selectedTab = selectedTab,
                    categories = categories,
                    itemViewModel = itemViewModel,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }

    if (!isLoading && showAddItemDialog) {
        AddItemDialog(
            categories = categories,
            onDismiss = { showAddItemDialog = false },
            onAddItem = { name, categoryId, needed ->
                itemViewModel.addItem(name, categoryId, needed) {
                    showAddItemDialog = false
                }
            }
        )
    }

    if (!isLoading && showReorderDialog) {
        ReorderCategoriesDialog(
            initialCategories = categories,
            onDismiss = { showReorderDialog = false },
            onSaveOrder = { newOrder ->
                catViewModel.updateCategoryOrder(newOrder)
                showReorderDialog = false
            }
        )
    }
}