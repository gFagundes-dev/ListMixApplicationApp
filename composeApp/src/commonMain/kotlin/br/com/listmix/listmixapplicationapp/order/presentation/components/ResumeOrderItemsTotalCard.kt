package br.com.listmix.listmixapplicationapp.order.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.ShoppingBasket
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.listmix.listmixapplicationapp.core.presentation.components.ui.ListMixColors
import br.com.listmix.listmixapplicationapp.core.presentation.components.ui.ListMixTypography

@Composable
fun ResumeOrderItemsTotalCard(
    totalProducts: Int = 0,
    totalItems: Int = 0,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = ListMixColors.white),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Título do resumo
            Text(
                text = "Indicadores",
                style = ListMixTypography.bodyMedium,
                color = ListMixColors.syncGray,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // Row com os dois indicadores
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Indicador de Produtos
                ResumeIndicator(
                    icon = {
                        Icon(
                            imageVector = Icons.Outlined.Inventory2,
                            contentDescription = "Produtos",
                            tint = ListMixColors.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    value = totalProducts.toString(),
                    label = if (totalProducts == 1) "Produto" else "Produto(s)",
                    modifier = Modifier.weight(1f)
                )

                // Indicador de Itens Totais
                ResumeIndicator(
                    icon = {
                        Icon(
                            imageVector = Icons.Outlined.ShoppingBasket,
                            contentDescription = "Unidades",
                            tint = ListMixColors.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    value = totalItems.toString(),
                    label = if (totalItems == 1) "Unid" else "Unid",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ResumeIndicator(
    icon: @Composable () -> Unit,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    // Box: background primary claro
    Box(
        modifier = modifier
            .background(
                color = ListMixColors.primary.copy(alpha = 0.10f),
                shape = RoundedCornerShape(8.dp)
            )
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Ícone
            icon()

            // Valor numérico
            Text(
                text = value,
                style = ListMixTypography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp
                ),
                color = ListMixColors.grayDark
            )

            // Label descritiva
            Text(
                text = label,
                style = ListMixTypography.bodySmall.copy(
                    fontSize = 12.sp
                ),
                color = ListMixColors.syncGray
            )
        }
    }
}