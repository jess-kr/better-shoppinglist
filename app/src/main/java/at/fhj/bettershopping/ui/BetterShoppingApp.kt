package at.fhj.bettershopping.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import at.fhj.bettershopping.AuthScreen
import at.fhj.bettershopping.ui.screens.ShoppingScreen
import at.fhj.bettershopping.utility.AuthRepository

@Composable
fun BetterShoppingApp() {
    val authRepository = remember { AuthRepository() }
    var user by remember { mutableStateOf(authRepository.getCurrentUser()) }

    if (user != null) {
        ShoppingScreen()
    } else {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            AuthScreen(
                authRepository = authRepository,
                onAuthSuccess = { user = authRepository.getCurrentUser() },
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}
