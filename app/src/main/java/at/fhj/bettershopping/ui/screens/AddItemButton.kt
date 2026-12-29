package at.fhj.bettershopping.ui.components

import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import at.fhj.bettershopping.R

@Composable
fun AddItemButton(onClick: () -> Unit) {
    FloatingActionButton(
        onClick = onClick,
        containerColor = colorResource(R.color.sage_green),
        contentColor = colorResource(R.color.bg_beige)
    ) {
        Text(
            text = "+",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
