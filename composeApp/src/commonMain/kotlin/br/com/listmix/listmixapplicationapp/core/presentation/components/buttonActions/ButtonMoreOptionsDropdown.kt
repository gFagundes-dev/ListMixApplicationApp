package br.com.listmix.listmixapplicationapp.core.presentation.components.buttonActions

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import br.com.listmix.listmixapplicationapp.core.presentation.components.ui.ListMixColors
import br.com.listmix.listmixapplicationapp.core.presentation.components.ui.ListMixDimension
import br.com.listmix.listmixapplicationapp.core.presentation.components.ui.ListMixTypography

data class DropdownOption(
    val text: String,
    val icon: (@Composable () -> Unit)? = null,
    val onClick: () -> Unit
)

@Composable
fun ButtonMoreOptionsDropdown(
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Outlined.MoreVert,
    iconTint: Color = ListMixColors.white,
    iconBackground: Color = ListMixColors.primary,
    elevation: Dp = ListMixDimension.buttonElevation,
    options: List<DropdownOption>
) {
    var showDropdown by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        FloatingActionButton(
            onClick = { showDropdown = true },
            modifier = Modifier.size( ListMixDimension.iconButtonSize),
            shape = RoundedCornerShape(8.dp),
            containerColor = iconBackground,
            elevation = FloatingActionButtonDefaults.elevation(
                defaultElevation = elevation,
                pressedElevation = elevation * 2
            )
        ) {
            Icon(
                imageVector = icon,
                contentDescription = "Mais opções",
                tint = iconTint
            )
        }

        DropdownMenu(
            expanded = showDropdown,
            onDismissRequest = { showDropdown = false },
            containerColor = ListMixColors.white
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(text = option.text, style = ListMixTypography.bodyMedium) },
                    leadingIcon = { option.icon?.invoke() },
                    onClick = {
                        option.onClick()
                        showDropdown = false
                    }
                )
            }
        }
    }
}