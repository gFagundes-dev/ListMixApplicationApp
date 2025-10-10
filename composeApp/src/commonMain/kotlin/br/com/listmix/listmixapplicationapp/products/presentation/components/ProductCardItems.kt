package br.com.listmix.listmixapplicationapp.products.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NoPhotography
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import br.com.listmix.listmixapplicationapp.core.presentation.components.ui.ListMixColors
import br.com.listmix.listmixapplicationapp.core.presentation.components.ui.ListMixDimension
import br.com.listmix.listmixapplicationapp.core.presentation.components.ui.ListMixTypography
import br.com.listmix.listmixapplicationapp.products.data.ProductDataPresentation
import br.com.listmix.listmixapplicationapp.products.enums.ViewMode
import co.touchlab.kermit.Logger
import com.seiko.imageloader.rememberImagePainter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import listmixapplicationapp.composeapp.generated.resources.Res
import listmixapplicationapp.composeapp.generated.resources.cart
import org.jetbrains.compose.resources.painterResource

/** Cache estático para rastrear imagens já carregadas

Como funciona:

1. Cache Estático (ImageLoadCache):
Criei um objeto singleton que mantém um registro de todas as URLs de imagens que já foram carregadas durante a sessão do app.
Isso persiste enquanto o app estiver em execução.

2. rememberSaveable com chave: Usa rememberSaveable(productData.imageUrl) para persistir o estado mesmo após navegações.
A chave garante que cada URL única tenha seu próprio estado.

3. Verificação inicial: Antes de mostrar o loading, verifica se a imagem já foi carregada anteriormente através do cache.
Marcação no cache: Após o delay, marca a imagem como carregada no cache para que nas próximas vezes não mostre o loading.

Fluxo:
- Primeira vez que vê a imagem: Mostra loading por 500ms → marca como carregada
- Volta para a tela: Verifica no cache → imagem já foi carregada → não mostra loading
- Mesmo durante a sessão: Se navegar várias vezes, não mostra mais o loading para imagens já carregadas

 */

private object ImageLoadCache {
    private val loadedImages = mutableSetOf<String>()

    fun markAsLoaded(url: String) {
        loadedImages.add(url)
    }

    fun isAlreadyLoaded(url: String): Boolean {
        return loadedImages.contains(url)
    }
}

/**
 * Componente principal que decide qual layout usar baseado no ViewMode
 */
@Composable
fun ProductCardItem(
    productData: ProductDataPresentation,
    onClickProductCard: () -> Unit,
    isInCurrentOrder: Boolean = false,
    viewMode: ViewMode = ViewMode.GRID,
    modifier: Modifier = Modifier
) {
    when (viewMode) {
        ViewMode.GRID -> ProductGridCard(
            productData = productData,
            onClickProductCard = onClickProductCard,
            isInCurrentOrder = isInCurrentOrder,
            modifier = modifier
        )
        ViewMode.LIST -> ProductListCard(
            productData = productData,
            onClickProductCard = onClickProductCard,
            isInCurrentOrder = isInCurrentOrder,
            modifier = modifier
        )
    }
}

/**
 * Layout para visualização em GRID (2 colunas)
 */
@Composable
private fun ProductGridCard(
    productData: ProductDataPresentation,
    onClickProductCard: () -> Unit,
    isInCurrentOrder: Boolean,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val wasAlreadyLoaded = remember(productData.imageUrl) {
        productData.imageUrl?.let { ImageLoadCache.isAlreadyLoaded(it) } ?: false
    }
    var isImageLoading by rememberSaveable(productData.imageUrl) {
        mutableStateOf(!wasAlreadyLoaded && !productData.imageUrl.isNullOrBlank())
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = ListMixDimension.verticalSpacingSmall)
    ) {
        Card(
            onClick = onClickProductCard,
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 2.dp,
                hoveredElevation = 4.dp
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp)
            ) {
                // Imagem do produto
                ProductImage(
                    imageUrl = productData.imageUrl,
                    productName = productData.name,
                    isImageLoading = isImageLoading,
                    onImageLoaded = {
                        isImageLoading = false
                        productData.imageUrl?.let { ImageLoadCache.markAsLoaded(it) }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Nome do produto
                Text(
                    text = productData.name,
                    style = ListMixTypography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Start
                )

                Spacer(modifier = Modifier.height(4.dp))

                // PLU Code
                Text(
                    text = "PLU: ${productData.pluCode}",
                    style = ListMixTypography.bodySmall,
                    color = ListMixColors.syncGray
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Categoria
                Text(
                    text = productData.category,
                    style = ListMixTypography.bodyMedium
                )
            }
        }

        // Ícone de carrinho
        if (isInCurrentOrder) {
            CartIcon(modifier = Modifier.align(Alignment.TopStart))
        }
    }
}

/**
 * Layout para visualização em LISTA (1 coluna)
 */
@Composable
private fun ProductListCard(
    productData: ProductDataPresentation,
    onClickProductCard: () -> Unit,
    isInCurrentOrder: Boolean,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val wasAlreadyLoaded = remember(productData.imageUrl) {
        productData.imageUrl?.let { ImageLoadCache.isAlreadyLoaded(it) } ?: false
    }
    var isImageLoading by rememberSaveable(productData.imageUrl) {
        mutableStateOf(!wasAlreadyLoaded && !productData.imageUrl.isNullOrBlank())
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = ListMixDimension.verticalSpacingSmall)
    ) {
        Card(
            onClick = onClickProductCard,
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 2.dp,
                hoveredElevation = 4.dp
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Imagem do produto (menor na lista)
                ProductImage(
                    imageUrl = productData.imageUrl,
                    productName = productData.name,
                    isImageLoading = isImageLoading,
                    onImageLoaded = {
                        isImageLoading = false
                        productData.imageUrl?.let { ImageLoadCache.markAsLoaded(it) }
                    },
                    modifier = Modifier
                        .size(96.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                // Informações do produto
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(1f),
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    // Nome do produto
                    Text(
                        text = productData.name,
                        style = ListMixTypography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    // PLU Code
                    Text(
                        text = "PLU: ${productData.pluCode}",
                        style = ListMixTypography.bodyMedium,
                        color = ListMixColors.syncGray
                    )

                    // Categoria
                    Text(
                        text = productData.category,
                        style = ListMixTypography.bodyMedium,
                        color = ListMixColors.primary
                    )
                }
            }
        }

        // Ícone de carrinho
        if (isInCurrentOrder) {
            CartIcon(modifier = Modifier.align(Alignment.TopStart))
        }
    }
}

/**
 * Componente reutilizável para exibir a imagem do produto
 */
@Composable
private fun ProductImage(
    imageUrl: String?,
    productName: String,
    isImageLoading: Boolean,
    onImageLoaded: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (!imageUrl.isNullOrBlank()) {
            val painter = rememberImagePainter(imageUrl)

            Image(
                painter = painter,
                contentDescription = productName,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )

            // Loading indicator
            if (isImageLoading) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(Color.LightGray.copy(alpha = 0.3f)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp
                    )
                }

                LaunchedEffect(imageUrl) {
                    scope.launch {
                        delay(500)
                        onImageLoaded()
                    }
                }
            }
        } else {
            // Placeholder quando não há imagem
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.LightGray.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.NoPhotography,
                    contentDescription = "Sem imagem disponível",
                    tint = Color.Gray,
                    modifier = Modifier.size(40.dp)
                )
            }
        }
    }
}

/**
 * Componente reutilizável para o ícone de carrinho
 */
@Composable
private fun CartIcon(modifier: Modifier = Modifier) {
    Icon(
        painter = painterResource(Res.drawable.cart),
        contentDescription = "Produto adicionado à venda",
        modifier = modifier
            .size(85.dp)
            .offset(x = (-24).dp, y = (-30).dp),
        tint = Color.Unspecified
    )
}