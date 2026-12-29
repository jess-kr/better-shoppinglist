package at.fhj.bettershopping.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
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

@Composable
fun Header(title: String, modifier: Modifier = Modifier) {
    Row(horizontalArrangement = Arrangement.Center) {
        Box(
            contentAlignment = Alignment.CenterStart,
            modifier = modifier
                .background(
                    colorResource(R.color.sage_green),
                    shape = RoundedCornerShape(bottomEnd = dimensionResource(R.dimen.corner_radius))
                )
                .fillMaxWidth()
                .height(dimensionResource(R.dimen.headerbar_height))
        ) {
            Text(
                text = title,
                fontSize = with(LocalDensity.current) { dimensionResource(R.dimen.title_fontsize).toSp() },
                color = colorResource(R.color.bg_beige),
                modifier = modifier.padding(start = dimensionResource(R.dimen.big_padding))
            )
        }
    }
}
