package br.com.listmix.listmixapplicationapp.core.presentation.navigation

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import br.com.listmix.listmixapplicationapp.core.presentation.components.ui.ListMixColors
import br.com.listmix.listmixapplicationapp.core.presentation.components.ui.ListMixTypography
import br.com.listmix.listmixapplicationapp.core.presentation.navigation.DestinationRoute.Home
import br.com.listmix.listmixapplicationapp.core.presentation.navigation.DestinationRoute.Order
import br.com.listmix.listmixapplicationapp.core.presentation.navigation.DestinationRoute.Products
import br.com.listmix.listmixapplicationapp.core.presentation.navigation.DestinationRoute.Settings
import br.com.listmix.listmixapplicationapp.core.presentation.navigation.DestinationRoute.Sends_Order
import org.jetbrains.compose.resources.vectorResource

@Composable
fun ListMixNavigationBar(
    selectedIndex: Int,
    onNavigationClick: (DestinationRoute, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentHierarchy by ScreenIndex.currentMainScreen.collectAsState()

    NavigationBar(
        //containerColor = ListMixColors.white,
        tonalElevation = 6.dp,
        modifier = modifier
    ) {
        TopLevelDestinations.entries.forEachIndexed { index, destination ->
            val hierarchyForIndex = when (index) {
                0 -> ScreenIndex.ScreenHierarchy.HOME
                1 -> ScreenIndex.ScreenHierarchy.PRODUCTS
                2 -> ScreenIndex.ScreenHierarchy.ORDER
                3 -> ScreenIndex.ScreenHierarchy.SENDS_ORDER
                4 -> ScreenIndex.ScreenHierarchy.SETTINGS
                else -> ScreenIndex.ScreenHierarchy.NONE
            }

            val isSelected = currentHierarchy == hierarchyForIndex

            NavigationBarItem(
                icon = {
                    destination.icon()
                },
                label = {
                    Text(
                        text = destination.displayName,
                        color = if (isSelected) ListMixColors.primary else Color.Gray,
                        style = ListMixTypography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                selected = isSelected,
                onClick = {
                    val route = when (destination) {
                        TopLevelDestinations.HOME -> Home
                        TopLevelDestinations.PRODUCTS -> Products
                        TopLevelDestinations.ORDER -> Order
                        TopLevelDestinations.SENDS_ORDER -> Sends_Order
                        TopLevelDestinations.SETTINGS -> Settings
                    }
                    onNavigationClick(route, index)
                },
                alwaysShowLabel = true,
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = Color.Transparent
                ),
                // << NOVA ABORDAGEM AQUI >>
                modifier = Modifier.drawWithContent {
                    drawContent()   // 1. Desenha o conteúdo original (ícone e texto)
                    // 2. Se estiver selecionado, desenha um retângulo no topo
                    if (isSelected) {
                        drawRect(
                            color = ListMixColors.primary,
                            topLeft = Offset(0f, 0f),       // Posição: canto superior esquerdo
                            size = Size(
                                size.width,
                                2.dp.toPx()
                            ) // Tamanho: largura total do item, altura de 2.dp
                        )
                    }
                }
            )
        }
    }
}
