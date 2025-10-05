package br.com.listmix.listmixapplicationapp.products.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.NoPhotography
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.listmix.listmixapplicationapp.core.presentation.components.buttonActions.ButtonGoBack
import br.com.listmix.listmixapplicationapp.core.presentation.components.ui.ListMixColors
import br.com.listmix.listmixapplicationapp.core.presentation.components.ui.ListMixDimension
import br.com.listmix.listmixapplicationapp.core.presentation.components.ui.ListMixTypography
import br.com.listmix.listmixapplicationapp.core.utils.ToastMessage
import br.com.listmix.listmixapplicationapp.products.data.ProductDataPresentation
import br.com.listmix.listmixapplicationapp.products.enums.WeightType
import br.com.listmix.listmixapplicationapp.products.presentation.components.WeightTypeButton
import br.com.listmix.listmixapplicationapp.products.state.ProductOrderViewModel
import com.seiko.imageloader.rememberImagePainter
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductsOrderScreen(
    product: ProductDataPresentation,
    onBackClick: () -> Unit,
    productOrderViewModel: ProductOrderViewModel = koinInject()
) {
    val uiState by productOrderViewModel.uiState.collectAsStateWithLifecycle()

    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }

    var showQuantityModal by remember { mutableStateOf(false) }
    var quantityInput by remember { mutableStateOf("") }
    var showNoActiveOrderDialog by remember { mutableStateOf(false) }

    LaunchedEffect(product) {
        productOrderViewModel.initializeProduct(product)
    }

    LaunchedEffect(showQuantityModal) {
        if (showQuantityModal) {
            quantityInput = uiState.quantity.toString()
            focusRequester.requestFocus()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ButtonGoBack(
                onClickBack = onBackClick,
                icon = Icons.Default.KeyboardArrowLeft,
                iconColor = ListMixColors.primary,
                iconSize = ListMixDimension.iconSize
            )
            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "Voltar",
                style = ListMixTypography.bodyMedium,
                color = ListMixColors.primary
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Imagem do produto
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .clip(RoundedCornerShape(16.dp))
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
            if (!uiState.product?.imageUrl.isNullOrBlank()) {
                Image(
                    painter = rememberImagePainter(uiState.product!!.imageUrl!!),
                    contentDescription = uiState.product?.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
            } else {
                Icon(
                    imageVector = Icons.Outlined.NoPhotography,
                    contentDescription = "Sem imagem disponível",
                    tint = Color.White.copy(alpha = 0.8f),
                    modifier = Modifier.size(80.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        uiState.product?.let { product ->
            Text(
                text = product.name,
                style = ListMixTypography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = Color.Black
            )

            Text(
                text = "PLU: ${product.pluCode}",
                style = ListMixTypography.bodyMedium,
                color = Color.Gray
            )
        }
        Spacer(modifier = Modifier.height(24.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Tipo de pesagem:",
                style = ListMixTypography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = ListMixColors.syncGray
            )
            Text(
                text = " *",
                style = ListMixTypography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = ListMixColors.error
            )
        }
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            WeightType.entries.forEach { weightType ->
                WeightTypeButton(
                    text = weightType.displayName,
                    isSelected = weightType == uiState.selectedWeightType,
                    onClick = { productOrderViewModel.onWeightTypeSelected(weightType) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (uiState.selectedWeightType == null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Por favor, selecione o tipo de pesagem",
                style = ListMixTypography.bodySmall,
                color = ListMixColors.error,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
        Spacer(modifier = Modifier.height(48.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { productOrderViewModel.onQuantityDecrease() },
                    modifier = Modifier
                        .size(40.dp)
                        .background(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(8.dp)
                        )
                ) {
                    Text(
                        text = "−",
                        style = ListMixTypography.headlineSmall,
                        color = ListMixColors.white
                    )
                }
                Spacer(modifier = Modifier.width(32.dp))

                Box(
                    modifier = Modifier
                        .width(120.dp)
                        .height(80.dp)
                        .border(
                            width = 1.5.dp,
                            color = ListMixColors.primary.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable { showQuantityModal = true }
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = uiState.quantity.toString(),
                            style = ListMixTypography.displaySmall.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = ListMixColors.black
                        )

                        Text(
                            text = uiState.selectedWeightType?.displayName?.uppercase() ?: " ",
                            style = ListMixTypography.bodyMedium,
                            color = if (uiState.selectedWeightType != null) Color.Gray else Color.Transparent,
                            modifier = Modifier.padding(start = 4.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
                Spacer(modifier = Modifier.width(32.dp))

                IconButton(
                    onClick = { productOrderViewModel.onQuantityIncrease() },
                    modifier = Modifier
                        .size(40.dp)
                        .background(
                            color = ListMixColors.primary,
                            shape = RoundedCornerShape(8.dp)
                        )
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Aumentar quantidade",
                        tint = Color.White
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Divider(color = Color.Gray.copy(alpha = 0.3f))

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = "Total",
                    style = ListMixTypography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color.Black
                )
                Text(
                    text = "${uiState.quantity}",
                    style = ListMixTypography.headlineMedium
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (!productOrderViewModel.canAddToOrder()) {
                        return@Button
                    }

                    if (productOrderViewModel.hasActiveOrder()) {
                        productOrderViewModel.getActiveOrderId()?.let { orderId ->
                            productOrderViewModel.addToActiveOrder(orderId)
                        }
                    } else {
                        showNoActiveOrderDialog = true
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ListMixColors.primary
                ),
                shape = RoundedCornerShape(8.dp),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = ListMixDimension.buttonElevation,
                    pressedElevation = ListMixDimension.buttonElevation * 2
                )
            ) {
                Text(
                    text = "Adicionar",
                    style = ListMixTypography.titleMedium,
                    color = ListMixColors.white
                )
            }
        }
    }

    if (uiState.showToast) {
        Box(
            modifier = Modifier.fillMaxWidth()
        ) {
            ToastMessage(
                message = uiState.toastMessage,
                isVisible = uiState.showToast,
                onDismiss = {
                    productOrderViewModel.onToastDismissed()
                }
            )
        }
    }

    if (showQuantityModal) {
        AlertDialog(
            onDismissRequest = { showQuantityModal = false },
            title = {
                Text(
                    text = "Inserir quantidade",
                    style = ListMixTypography.titleLarge.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = ListMixColors.black
                )
            },
            text = {
                Column {
                    Text(
                        text = "Digite a quantidade desejada:",
                        style = ListMixTypography.bodyMedium,
                        color = Color.Gray,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    OutlinedTextField(
                        value = quantityInput,
                        onValueChange = { input ->
                            val filteredInput = input.filter { it.isDigit() }.take(3)
                            quantityInput = filteredInput
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                val inputQuantity = quantityInput.toIntOrNull()
                                when {
                                    inputQuantity == null || inputQuantity < 1 -> {
                                        productOrderViewModel.updateQuantity(1)
                                    }
                                    inputQuantity > 999 -> {
                                        productOrderViewModel.updateQuantity(999)
                                    }
                                    else -> {
                                        productOrderViewModel.updateQuantity(inputQuantity)
                                    }
                                }
                                showQuantityModal = false
                                focusManager.clearFocus()
                            }
                        ),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ListMixColors.primary,
                            unfocusedBorderColor = ListMixColors.primary.copy(alpha = 0.5f),
                            cursorColor = ListMixColors.primary
                        ),
                        textStyle = ListMixTypography.bodyLarge.copy(
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Medium
                        ),
                        placeholder = {
                            Text(
                                text = "Ex: 5",
                                style = ListMixTypography.bodyLarge,
                                color = Color.Gray.copy(alpha = 0.6f),
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                        }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val inputQuantity = quantityInput.toIntOrNull()
                        when {
                            inputQuantity == null || inputQuantity < 1 -> {
                                productOrderViewModel.updateQuantity(1)
                            }
                            inputQuantity > 999 -> {
                                productOrderViewModel.updateQuantity(999)
                            }
                            else -> {
                                productOrderViewModel.updateQuantity(inputQuantity)
                            }
                        }
                        showQuantityModal = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ListMixColors.primary
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "OK",
                        style = ListMixTypography.titleMedium,
                        color = ListMixColors.white
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showQuantityModal = false }
                ) {
                    Text(
                        text = "Cancelar",
                        style = ListMixTypography.titleMedium,
                        color = ListMixColors.primary
                    )
                }
            },
            containerColor = ListMixColors.white,
            shape = RoundedCornerShape(16.dp)
        )
    }

    if (showNoActiveOrderDialog) {
        AlertDialog(
            onDismissRequest = { showNoActiveOrderDialog = false },
            title = {
                Text(
                    text = "Nenhum pedido ativo",
                    style = ListMixTypography.titleLarge.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = ListMixColors.black
                )
            },
            text = {
                Text(
                    text = "Para adicionar produtos, você precisa ter um pedido ativo. Vá para a seção de pedidos e crie ou ative um pedido.",
                    style = ListMixTypography.bodyMedium,
                    color = ListMixColors.syncGray
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showNoActiveOrderDialog = false
                        onBackClick()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ListMixColors.primary
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "Entendi",
                        style = ListMixTypography.titleMedium,
                        color = ListMixColors.white
                    )
                }
            },
            containerColor = ListMixColors.white,
            shape = RoundedCornerShape(16.dp)
        )
    }
}