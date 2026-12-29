package at.fhj.bettershopping.ui.components

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import at.fhj.bettershopping.R
import at.fhj.bettershopping.model.Item

@Composable
fun ItemListItem(
    allItemView: Boolean,
    item: Item,
    isDone: Boolean,
    onToggleNeeded: (Item) -> Unit = {},
    onToggleDone: () -> Unit = {}
) {
    var isNeeded by remember(item.documentId, item.needed) { mutableStateOf(item.needed) }

    Row(
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = dimensionResource(R.dimen.small_padding))
    ) {
        // RadioButton 1: Toggles "Done" state
        if (!allItemView) {
            RadioButton(
                selected = isDone,
                onClick = onToggleDone,
                colors = RadioButtonDefaults.colors(
                    selectedColor = colorResource(R.color.dark_brown),
                    unselectedColor = colorResource(R.color.dark_brown).copy(alpha = 0.6f)
                )
            )
        }
        // RadioButton 2: Toggles "Needed" state
        if (allItemView) {
            RadioButton(
                selected = isNeeded,
                onClick = {
                    isNeeded = !isNeeded
                    onToggleNeeded(item)
                },
                colors = RadioButtonDefaults.colors(
                    selectedColor = colorResource(R.color.light_brown),
                    unselectedColor = colorResource(R.color.light_brown).copy(alpha = 0.6f)
                )
            )
        }
        Text(
            text = item.name,
            fontSize = with(LocalDensity.current) { dimensionResource(R.dimen.text_fontsize).toSp() },
            color = if (isSystemInDarkTheme()) colorResource(R.color.bg_beige) else colorResource(R.color.dark_brown)
        )
    }
}
