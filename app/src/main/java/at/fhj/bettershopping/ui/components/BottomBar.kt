package at.fhj.bettershopping.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import at.fhj.bettershopping.R

enum class AppTab {
    NEEDED,
    ALL
}

@Composable
fun BottomBar(
    selectedTab: AppTab,
    onTabSelected: (AppTab) -> Unit,
    onReorderClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier.padding(top = dimensionResource(R.dimen.small_padding))) {
        Box(
            modifier = Modifier
                .align(Alignment.Bottom)
                .background(
                    colorResource(R.color.sage_green)
                )
                .navigationBarsPadding()
                .fillMaxWidth()
                .height(dimensionResource(R.dimen.bottombar_height))
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
            ) {
                TabButton(
                    text = stringResource(R.string.tab_all),
                    isSelected = selectedTab == AppTab.ALL,
                    onClick = { onTabSelected(AppTab.ALL) }
                )

                TabButton(
                    text = stringResource(R.string.tab_needed),
                    isSelected = selectedTab == AppTab.NEEDED,
                    onClick = { onTabSelected(AppTab.NEEDED) }
                )



                TabButton(
                    text = stringResource(R.string.reorder_categories),
                    isSelected = false,
                    onClick = onReorderClick
                )
            }
        }
    }
}

@Composable
private fun TabButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius)),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) colorResource(R.color.dark_brown) else colorResource(R.color.light_brown)
        ),
        contentPadding = PaddingValues(horizontal = dimensionResource(R.dimen.small_padding)),
        modifier = Modifier
            .height(dimensionResource(R.dimen.btn_bottombar_height))
            .width(dimensionResource(R.dimen.btn_bottombar_width))
    ) {
        Text(
            text = text,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = colorResource(R.color.bg_beige)
        )
    }
}
