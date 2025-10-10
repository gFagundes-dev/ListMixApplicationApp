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

@Composable
fun ProductCardItem(
    productData: ProductDataPresentation,
    onClickProductCard: () -> Unit,
    isInCurrentOrder: Boolean = false,
    modifier: Modifier = Modifier
) {
    val logger = Logger.withTag("ProductCardItem")
    val scope = rememberCoroutineScope()

    // Verifica se a imagem já foi carregada antes
    val wasAlreadyLoaded = remember(productData.imageUrl) {
        productData.imageUrl?.let { ImageLoadCache.isAlreadyLoaded(it) } ?: false
    }

    // Se já foi carregada antes, inicia com false, senão com true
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
            modifier = modifier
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
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (!productData.imageUrl.isNullOrBlank()) {
                        val painter = rememberImagePainter(productData.imageUrl)

                        Image(
                            painter = painter,
                            contentDescription = productData.name,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit
                        )

                        // Mostrar loading apenas se ainda estiver carregando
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

                            // Remove o loading após delay e marca como carregada
                            LaunchedEffect(productData.imageUrl) {
                                scope.launch {
                                    delay(500)
                                    isImageLoading = false
                                    productData.imageUrl?.let {
                                        ImageLoadCache.markAsLoaded(it)
                                    }
                                }
                            }
                        }
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.NoPhotography,
                            contentDescription = "Sem imagem disponível",
                            tint = ListMixColors.white,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = productData.name,
                    style = ListMixTypography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Start
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "PLU: ${productData.pluCode}",
                    style = ListMixTypography.bodySmall,
                    color = ListMixColors.syncGray
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = productData.category,
                    style = ListMixTypography.bodyMedium
                )
            }
        }

        if (isInCurrentOrder) {
            Icon(
                painter = painterResource(Res.drawable.cart),
                contentDescription = "Produto adicionado à venda",
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .size(85.dp)
                    .offset(x = (-24).dp, y = (-30).dp),
                tint = Color.Unspecified
            )
        }

    }
}