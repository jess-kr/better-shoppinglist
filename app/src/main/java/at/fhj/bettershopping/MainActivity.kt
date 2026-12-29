package at.fhj.bettershopping

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import at.fhj.bettershopping.ui.BetterShoppingApp
import at.fhj.bettershopping.ui.theme.BetterShoppingTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BetterShoppingTheme {
                BetterShoppingApp()
            }
        }
    }
}
