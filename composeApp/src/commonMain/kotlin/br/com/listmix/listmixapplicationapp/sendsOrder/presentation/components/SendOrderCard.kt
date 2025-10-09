package br.com.listmix.listmixapplicationapp.sendsOrder.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.com.listmix.listmixapplicationapp.core.presentation.components.ui.ListMixColors
import br.com.listmix.listmixapplicationapp.core.presentation.components.ui.ListMixDimension
import br.com.listmix.listmixapplicationapp.core.presentation.components.ui.ListMixTypography
import br.com.listmix.listmixapplicationapp.core.utils.formatLocalDate
import br.com.listmix.listmixapplicationapp.core.utils.formatLocalTime
import br.com.listmix.listmixapplicationapp.order.data.ProductItemOrder
import br.com.listmix.listmixapplicationapp.sendsOrder.data.SendOrder

@Composable
fun SendOrderCard(
    sendOrder: SendOrder,
    onViewOrder: () -> Unit = {},
) {
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = ListMixColors.white),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(ListMixDimension.space16),
            verticalArrangement = Arrangement.spacedBy(ListMixDimension.verticalSpacingMedium)
        ) {
            // Header clicável para expandir/recolher
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (sendOrder.products.isNotEmpty()) {
                            Modifier.clickable { isExpanded = !isExpanded }
                        } else {
                            Modifier
                        }
                    ),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(ListMixDimension.space12)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {

                        Text(
                            text = "Núm.pedido: ${sendOrder.id}",
                            style = ListMixTypography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )

                        Box(
                            modifier = Modifier
                                .background(
                                    color = ListMixColors.greenD.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(ListMixDimension.space20)
                                )
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Finalizado",
                                style = ListMixTypography.labelSmall,
                                color = ListMixColors.greenD
                            )
                        }
                    }

                    Text(
                        text = "Data: ${formatLocalDate(sendOrder.date)}",
                        style = ListMixTypography.bodyMedium
                    )

                    Text(
                        text = "Horário: ${formatLocalTime(sendOrder.time)}",
                        style = ListMixTypography.bodyMedium
                    )
                }

            }

            // Linha de "Detalhes" com o botão expansivo alinhado
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Detalhes:",
                    style = ListMixTypography.bodyMedium,
                )

                if (sendOrder.products.isNotEmpty()) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (isExpanded) "Recolher detalhes" else "Expandir detalhes",
                        tint = ListMixColors.primary,
                        modifier = Modifier
                            .padding(start = 4.dp)
                            .size(20.dp)
                            .clickable { isExpanded = !isExpanded }
                    )
                }
            }

            // Linha com quantidade de produtos e itens
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(ListMixDimension.space8),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${sendOrder.productCount} produto(s) • ",
                    style = ListMixTypography.bodyMedium,
                    color = ListMixColors.primary
                )
                Text(
                    text = "${sendOrder.itemCount} itens",
                    style = ListMixTypography.bodyMedium,
                    color = ListMixColors.primary
                )
            }

            // Seção de produtos expandível
            AnimatedVisibility(
                visible = isExpanded && sendOrder.products.isNotEmpty(),
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = ListMixColors.syncGray.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(ListMixDimension.space12),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Produtos inclusos:",
                        style = ListMixTypography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        sendOrder.products.forEach { productItem ->
                            ProductItemRow(productItem = productItem)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductItemRow(productItem: ProductItemOrder) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = ListMixColors.white,
                shape = RoundedCornerShape(6.dp)
            )
            .padding(8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = productItem.productOrder.name,
                style = ListMixTypography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
            Text(
                text = "PLU: ${productItem.productOrder.pluCode}",
                style = ListMixTypography.bodySmall,
                color = ListMixColors.syncGray
            )
        }

        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "${productItem.quantity}x",
                style = ListMixTypography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = ListMixColors.primary
            )
            if (productItem.weightType != null) {
                Text(
                    text = productItem.weightType.toString(),
                    style = ListMixTypography.bodySmall,
                    color = ListMixColors.syncGray
                )
            }
        }
    }
}