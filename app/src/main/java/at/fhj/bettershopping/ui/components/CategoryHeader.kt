package at.fhj.bettershopping.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import at.fhj.bettershopping.R
import at.fhj.bettershopping.model.Category

@Composable
fun CategoryHeader(category: Category, modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.CenterStart,
        modifier = modifier
            .fillMaxWidth(0.5f)
            .height(dimensionResource(R.dimen.category_header_height))
            .background(
                colorResource(R.color.sage_green),
                shape = RoundedCornerShape(
                    bottomEnd = dimensionResource(R.dimen.corner_radius),
                    topEnd = dimensionResource(R.dimen.corner_radius)
                )
            )
    ) {
        Text(
            text = category.displayName,
            fontSize = with(LocalDensity.current) { dimensionResource(R.dimen.category_header_fontsize).toSp() },
            color = colorResource(R.color.bg_beige),
            modifier = Modifier.padding(start = dimensionResource(R.dimen.small_padding))
        )
    }
}
