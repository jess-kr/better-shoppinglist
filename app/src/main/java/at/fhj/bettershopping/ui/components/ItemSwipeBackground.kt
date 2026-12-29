package at.fhj.bettershopping.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import at.fhj.bettershopping.R

@Composable
fun ItemSwipeBackground(
    allItemView: Boolean,
    isNeeded: Boolean = false,
    shape: Shape,
    modifier: Modifier = Modifier
) {
    val backgroundColor = if (allItemView && isNeeded) {
        colorResource(R.color.red)
    } else {
        colorResource(R.color.green)
    }

    val swipeText = if (!allItemView) {
        "Done"
    } else if (isNeeded) {
        "Not Needed"
    } else {
        "Needed"
    }

    Box(
        contentAlignment = Alignment.CenterEnd,
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor, shape)
            .padding(end = dimensionResource(R.dimen.general_padding))
    ) {
        Text(
            text = swipeText,
            color = colorResource(R.color.bg_beige)
        )
    }
}
