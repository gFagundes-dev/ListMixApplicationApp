package br.com.listmix.listmixapplicationapp.order.presentation.components

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NoPhotography
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.com.listmix.listmixapplicationapp.core.presentation.components.ui.ListMixColors
import br.com.listmix.listmixapplicationapp.core.presentation.components.ui.ListMixTypography
import br.com.listmix.listmixapplicationapp.order.data.ProductItemOrder
import com.seiko.imageloader.rememberImagePainter

@Composable
fun CardDetailsProductOrder(
    productItemOrder: ProductItemOrder,
    onRemoveClick: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = ListMixColors.white),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFFB0B0B0).copy(alpha = 0.7f),
                                        Color(0xFF707070).copy(alpha = 0.9f)
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!productItemOrder.productOrder.imageUrl.isNullOrBlank()) {
                            Image(
                                painter = rememberImagePainter(productItemOrder.productOrder.imageUrl),
                                contentDescription = productItemOrder.productOrder.name,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.NoPhotography,
                                contentDescription = "Sem imagem disponível",
                                tint = ListMixColors.white,
                                modifier = Modifier.size(40.dp)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = productItemOrder.productOrder.name,
                        style = ListMixTypography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        color = ListMixColors.textPrimary
                    )

                    Text(
                        text = "PLU: ${productItemOrder.productOrder.pluCode}",
                        style = ListMixTypography.bodyMedium,
                        color = Color(0xFF9CA3AF)
                    )

                    Text(
                        text = "Quantidade: ${productItemOrder.quantity}",
                        style = ListMixTypography.bodyMedium,
                        color = ListMixColors.textPrimary
                    )

                    productItemOrder.weightType?.let { weightType ->
                        Text(
                            text = "Tipo: ${weightType.displayName}",
                            style = ListMixTypography.bodyMedium,
                            color = ListMixColors.primary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Button(
                    onClick = { onRemoveClick() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 1.5.dp,
                            color = ListMixColors.error,
                            shape = RoundedCornerShape(8.dp)
                        ),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ListMixColors.white,
                        contentColor = ListMixColors.error
                    ),
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(
                        text = "Remover",
                        fontWeight = FontWeight.Medium,
                        style = ListMixTypography.bodyMedium
                    )
                }
            }
        }
    }
}