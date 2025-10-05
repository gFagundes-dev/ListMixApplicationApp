package br.com.listmix.listmixapplicationapp.core.presentation.components.header

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.com.listmix.listmixapplicationapp.core.presentation.components.buttonActions.ButtonGoBack
import br.com.listmix.listmixapplicationapp.core.presentation.components.searchbar.SearchListMixBar
import br.com.listmix.listmixapplicationapp.core.presentation.components.ui.ListMixColors
import br.com.listmix.listmixapplicationapp.core.presentation.components.ui.ListMixDimension
import br.com.listmix.listmixapplicationapp.core.presentation.components.ui.ListMixTypography

@Composable
fun HeaderScreen(
    titleScreen: String,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(ListMixDimension.verticalSpacingSmall)
    ) {
//
//        ButtonGoBack(
//            onClickBack = { },
//            icon = Icons.Default.KeyboardArrowDown,
//            iconColor = ListMixColors.primary,
//            iconSize = ListMixDimension.iconSize
//        )

            Text(
                text = titleScreen,
                style = ListMixTypography.headlineMedium
            )


        var searchText by remember { mutableStateOf("") }

        SearchListMixBar(
            placeholder = "Buscar em configurações",
            initialValue = searchText,
            onSearchChange = { newText ->
                searchText =
                    newText    // Este callback atualiza o estado `searchText` com o novo texto digitado
            }
        )
    }
}