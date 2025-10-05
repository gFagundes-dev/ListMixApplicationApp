package br.com.listmix.listmixapplicationapp.core.presentation.components.buttonActions

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import br.com.listmix.listmixapplicationapp.core.presentation.components.ui.ListMixColors
import br.com.listmix.listmixapplicationapp.core.presentation.components.ui.ListMixDimension

@Composable
fun ButtonGoBack(
    onClickBack: () -> Unit,
    icon: ImageVector,
    iconColor: Color,
    iconSize: Dp
) {
    FloatingActionButton(
        onClick =  onClickBack ,
        modifier = Modifier.size(ListMixDimension.iconButtonSize),
        shape = CircleShape,
        containerColor = ListMixColors.white,
        elevation = FloatingActionButtonDefaults.elevation(
            defaultElevation = ListMixDimension.buttonElevation,
            pressedElevation = ListMixDimension.buttonElevation * 2
        )
    ){
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(iconSize)
        )
    }

}



