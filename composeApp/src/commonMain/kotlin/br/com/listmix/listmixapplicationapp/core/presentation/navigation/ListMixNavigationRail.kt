package br.com.listmix.listmixapplicationapp.core.presentation.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import br.com.listmix.listmixapplicationapp.core.presentation.navigation.DestinationRoute.Home
import br.com.listmix.listmixapplicationapp.core.presentation.navigation.DestinationRoute.Order
import br.com.listmix.listmixapplicationapp.core.presentation.navigation.DestinationRoute.Products
import br.com.listmix.listmixapplicationapp.core.presentation.navigation.DestinationRoute.Sends_Order
import br.com.listmix.listmixapplicationapp.core.presentation.navigation.DestinationRoute.Settings

@Composable
fun ListMixNavigationRail(
    selectedIndex: Int,
    onNavigationClick: (DestinationRoute, Int) -> Unit,
    modifier: Modifier = Modifier
) {

    // Obter o estado atual da hierarquia de telas
    val currentHierarchy by ScreenIndex.currentMainScreen.collectAsState()

    Box(
        modifier = modifier.fillMaxHeight()
    ) {
        NavigationRail(
            containerColor = Color.Transparent,
            contentColor = Color.White,
            modifier = Modifier
                .fillMaxHeight()
                .background(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF333333)
                )
                .padding(vertical = 16.dp, horizontal = 2.dp),
        ) {

            Spacer(modifier = Modifier.height(8.dp).weight(1f))

            TopLevelDestinations.entries.forEachIndexed { index, destination ->

                // CORREÇÃO: Verificar se este item deve estar selecionado usando a hierarquia atual
                val hierarchyForIndex = when (index) {
                    0 -> ScreenIndex.ScreenHierarchy.HOME
                    1 -> ScreenIndex.ScreenHierarchy.PRODUCTS
                    2 -> ScreenIndex.ScreenHierarchy.ORDER
                    3 -> ScreenIndex.ScreenHierarchy.SENDS_ORDER
                    4 -> ScreenIndex.ScreenHierarchy.SETTINGS
                    else -> ScreenIndex.ScreenHierarchy.NONE
                }

                // O item está selecionado se corresponder à hierarquia atual
                val isSelected = currentHierarchy == hierarchyForIndex

                NavigationRailItem(
                    icon = {
                        destination.icon()
                    },
                    label = {
                        Text(
                            text = destination.displayName,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    },
                    selected = isSelected, // CORREÇÃO: Usar o estado de seleção correto
                    onClick = {
                        val route = when (destination) {
                            TopLevelDestinations.HOME -> Home
                            TopLevelDestinations.ORDER -> Order
                            TopLevelDestinations.PRODUCTS -> Products
                            TopLevelDestinations.SENDS_ORDER -> Sends_Order
                            TopLevelDestinations.SETTINGS -> Settings
                        }
                        onNavigationClick(route, index)
                    },
                    colors = NavigationRailItemDefaults.colors(
                        selectedIconColor = Color.Red,
                        selectedTextColor = Color.Red,
                        unselectedIconColor = Color.White.copy(alpha = 0.4f),
                        unselectedTextColor = Color.White.copy(alpha = 0.4f),
                        indicatorColor = Color.Gray
                    ),
                    modifier = Modifier.padding(vertical = 16.dp)
                )

                if (index < TopLevelDestinations.entries.size - 1) {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            Spacer(modifier = Modifier.height(8.dp).weight(1f))
        }
    }

}