package br.com.listmix.listmixapplicationapp.core.presentation.components.ui

import androidx.compose.ui.unit.dp

/**
 * Sistema de espaçamentos padronizados para o app TrovataOffline.
 * Segue uma progressão harmoniosa com base em múltiplos.
 */
object ListMixDimension {
    // Espaçamentos base
    val space1 = 1.dp
    val space2 = 2.dp
    val space4 = 4.dp
    val space6 = 6.dp
    val space8 = 8.dp
    val space12 = 12.dp
    val space16 = 16.dp
    val space20 = 20.dp
    val space24 = 24.dp
    val space32 = 32.dp
    val space48 = 48.dp
    val space80 = 80.dp
    val space120 = 120.dp // Adicionado para o illustrationSize

    // Margens e Paddings de tela
    val screenHorizontalMargin = space16
    val horizontalScreenPadding = space16 // Sinônimo para padronização em novos componentes
    val screenVerticalMargin = space16 // Margem vertical padrão para as telas
    val screenBottomPadding = space48 // Espaçamento extra no fim das listas para não colidir com botões flutuantes
    val fabBottomSpace = space80 // Espaço reservado na parte inferior para acomodar FAB
    val space34 = 34.dp // Adicionado para o statusBarPadding
    val statusBarPadding = space34 // Espaçamento específico para o topo das telas (StatusBar)

    // Espaçamentos verticais
    val verticalSpacingExtraSmall = space2 // Espaçamento mínimo vertical
    val verticalSpacingSmall = space8 // Pequeno espaçamento vertical
    val verticalSpacingMedium = space16 // Espaçamento vertical médio
    val verticalSpacingLarge = space24 // Grande espaçamento vertical
    val verticalSpacingXLarge = space32 // Espaçamento vertical extra grande (adicionado)

    // Espaçamentos horizontais
    val horizontalSpacingExtraSmall = space4 // Espaçamento horizontal extra pequeno
    val horizontalSpacingSmall = space8 // Pequeno espaçamento horizontal
    val horizontalSpacingMedium = space16 // Espaçamento horizontal médio
    val horizontalSpacingLarge = space24 // Espaçamento horizontal grande


    // Paddings internos
    val contentPadding = space16 // Padding interno de conteúdo padrão
    val contentPaddingSmall = space8 // Padding interno pequeno
    val contentPaddingMedium = space12 // Padding médio para conteúdos
    val contentPaddingLarge = space24 // Padding grande para conteúdos


    val buttonPadding = space12 // Padding interno horizontal de botões




    // Elevações
    val cardElevation = 4.dp // Elevação padrão para cards
    val buttonElevation = 2.dp // Elevação padrão para botões

    // Raios de borda
    val cornerRadiusSmall = 4.dp // Raio de borda pequeno


    // Tamanhos específicos
    val iconSize = 24.dp
    val iconSizeSmall = 20.dp
    val iconSizeMedium = 24.dp // Adicionado para clareza, mesmo valor do iconSize padrão
    val iconSizeLarge = 32.dp
    val iconButtonSize = 40.dp // Tamanho padrão para botões circulares com ícone

    val searchBarHeight = 48.dp

    val buttonHeight = 40.dp
    val buttonHeightLarge = 48.dp

    // Espessuras
    val dividerThickness = space1 // Adicionado para espessura padrão de divisores

    val borderStrokeWidth = 1.5.dp // Adicionado para espessura padrão de bordas
}
