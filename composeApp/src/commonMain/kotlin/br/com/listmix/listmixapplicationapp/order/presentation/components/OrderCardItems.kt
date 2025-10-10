package br.com.listmix.listmixapplicationapp.order.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.com.listmix.listmixapplicationapp.core.presentation.components.buttonActions.ButtonMoreOptionsDropdown
import br.com.listmix.listmixapplicationapp.core.presentation.components.buttonActions.DropdownOption
import br.com.listmix.listmixapplicationapp.core.presentation.components.ui.ListMixColors
import br.com.listmix.listmixapplicationapp.core.presentation.components.ui.ListMixDimension
import br.com.listmix.listmixapplicationapp.core.presentation.components.ui.ListMixTypography
import br.com.listmix.listmixapplicationapp.core.utils.formatLocalDate
import br.com.listmix.listmixapplicationapp.core.utils.formatLocalTime
import br.com.listmix.listmixapplicationapp.order.data.OrderInfo

@Composable
fun OrderCardItems(
    orderInfo: OrderInfo,
    productCount: Int = 0,
    itemCount: Int = 0,
    onActivateOrder: () -> Unit,
    onDeleteOrder: () -> Unit,
    onViewOrder: () -> Unit,
    onSendPDF: () -> Unit,
    onFinalizeOrder: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (orderInfo.isActive) {
                    Modifier.border(
                        2.dp,
                        ListMixColors.primary,
                        RoundedCornerShape(8.dp)
                    )
                } else Modifier
            ),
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
            // Cabeçalho: Nome + Status + Menu
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(ListMixDimension.space12)
                ) {

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(ListMixDimension.space8),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Box(
                            modifier = Modifier
                                .size(40.dp) // tamanho do círculo
                                .background(color = Color.LightGray, shape = CircleShape),
                            contentAlignment = Alignment.Center
                        ) {

                            Icon(
                                imageVector = Icons.Outlined.ReceiptLong,
                                contentDescription = null,
                                modifier = Modifier.size(ListMixDimension.iconSize)
                            )
                        }

                        Text(
                            text = "Núm.pedido: ${orderInfo.id}",
                            style = ListMixTypography.titleLarge,
                            color = ListMixColors.black
                        )
                    }

                    Text(
                        text = "Data de pedido: ${formatLocalDate(orderInfo.createdDate)}",
                        style = ListMixTypography.bodyMedium,
                        color = ListMixColors.textSecondary
                    )

                    Text(
                        text = "Horário: ${formatLocalTime(orderInfo.createdTime)}",
                        style = ListMixTypography.bodyMedium,
                        color = ListMixColors.textSecondary
                    )
                }

                ButtonMoreOptionsDropdown(
                    options = listOf(
                        DropdownOption(
                            text = "Visualizar Pedido",
                            icon = {
                                Icon(
                                    imageVector = Icons.Outlined.Visibility,
                                    contentDescription = null,
                                    tint = ListMixColors.syncGray
                                )
                            },
                            onClick = onViewOrder
                        ),
                        DropdownOption(
                            text = "Excluir",
                            icon = {
                                Icon(
                                    imageVector = Icons.Outlined.Delete,
                                    contentDescription = null,
                                    tint = ListMixColors.actionRed
                                )
                            },
                            onClick = onDeleteOrder
                        )
                    )
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Status
                if (orderInfo.isActive) {
                    Box(
                        modifier = Modifier
                            .background(
                                color = ListMixColors.greenD.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(ListMixDimension.space20)
                            )
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Ativo",
                            style = ListMixTypography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color =  ListMixColors.greenD
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .background(
                                color = ListMixColors.error.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(ListMixDimension.space20)
                            )
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Inativo",
                            style = ListMixTypography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = ListMixColors.error
                        )
                    }
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(ListMixDimension.verticalSpacingSmall),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "$productCount item"
                                + " • "
                                + (if (itemCount == 1) "1 produto" else "$itemCount produtos"),
                        style = ListMixTypography.bodyMedium,
                        color = if (orderInfo.isActive) ListMixColors.primary else ListMixColors.textSecondary,
                    )

                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ListMixColors.syncGray.copy(alpha = 0.1f))
        ) {
            // Botões de ação
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(ListMixDimension.space16),
                horizontalArrangement = Arrangement.spacedBy(ListMixDimension.space8)
            ) {
                var showFinalizeOrderDialog by remember { mutableStateOf(false) }
                //var showFinalizeDialog by remember { mutableStateOf(false) }

                if (showFinalizeOrderDialog) {
                    AlertDialog(
                        onDismissRequest = { showFinalizeOrderDialog = false },
                        title = {
                            Text(
                                text = "Finalizar Pedido",
                                style = ListMixTypography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        text = {
                            Text(
                                text = "Deseja finalizar este pedido? Ele será movido para a lista de pedidos enviados.",
                                style = ListMixTypography.bodyMedium
                            )
                        },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    onFinalizeOrder()
                                    showFinalizeOrderDialog = false
                                }
                            ) {
                                Text(
                                    text = "Confirmar",
                                    color = ListMixColors.primary
                                )
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showFinalizeOrderDialog = false }) {
                                Text(
                                    text = "Cancelar",
                                    color = ListMixColors.error
                                )
                            }
                        }
                    )
                }


                if (orderInfo.isActive) {
                    // Carrinho Ativo - Botões "Finalizar pedido" e "Envia PDF"
                    Button(
                        onClick = { showFinalizeOrderDialog = true },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (productCount > 0) ListMixColors.greenD else Color.LightGray
                        ),
                        shape = RoundedCornerShape(8.dp),
                        enabled = productCount > 0
                    ) {
                        Text(
                            text = "Finalizar pedido",
                            style = ListMixTypography.bodyMedium,
                            color = if (productCount > 0) ListMixColors.white else ListMixColors.textPrimary
                        )
                    }

                    Button(
                        onClick = onSendPDF,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (productCount > 0) ListMixColors.grayDark else Color.LightGray
                        ),
                        shape = RoundedCornerShape(8.dp),
                        enabled = productCount > 0
                    ) {
                        Text(
                            text = "Enviar PDF",
                            style = ListMixTypography.bodyMedium,
                            color =  if (productCount > 0) ListMixColors.white else ListMixColors.textPrimary
                        )
                    }


                } else {
                    Button(
                        onClick = onActivateOrder,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ListMixColors.primary
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "Ativar pedido",
                            style = ListMixTypography.bodyMedium,
                            color = ListMixColors.white
                        )
                    }
                }
            }
        }
    }
}