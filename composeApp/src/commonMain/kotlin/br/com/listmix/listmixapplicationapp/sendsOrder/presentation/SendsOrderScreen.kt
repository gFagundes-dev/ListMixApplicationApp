package br.com.listmix.listmixapplicationapp.sendsOrder.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.com.listmix.listmixapplicationapp.core.presentation.components.ui.ListMixColors
import br.com.listmix.listmixapplicationapp.core.presentation.components.ui.ListMixDimension
import br.com.listmix.listmixapplicationapp.core.presentation.components.ui.ListMixTypography

@Composable
fun SendsOrderScreen(
    //navController: NavController,

) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(color = ListMixColors.white)
    ) {
        // Header com título e busca
        Column(
            modifier = Modifier
                .padding(
                    horizontal = ListMixDimension.horizontalScreenPadding,
                    vertical = ListMixDimension.verticalSpacingSmall
                )
        ) {
            Text(
                text = "Enviados",
                style = ListMixTypography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))

        }
    }
}