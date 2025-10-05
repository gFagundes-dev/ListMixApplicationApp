package br.com.listmix.listmixapplicationapp.core.presentation.components.searchbar


import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import br.com.listmix.listmixapplicationapp.core.presentation.components.ui.ListMixColors
import br.com.listmix.listmixapplicationapp.core.presentation.components.ui.ListMixDimension
import br.com.listmix.listmixapplicationapp.core.presentation.components.ui.ListMixTypography

/**
 * Barra de pesquisa com sugestões e suporte a múltiplos botões de ação (como filtros ou ordenação)
 *
 * @param placeholder Texto exibido como placeholder no campo de busca
 * @param actions Slot opcional para botões de ação (ex: filtro, ordenação)
 * @param onSearchChange Callback chamado quando o texto de pesquisa muda
 * @param initialValue Valor inicial do campo de busca
 * @param suggestions Lista de sugestões de busca
 * @param onSuggestionClick Callback chamado quando uma sugestão é clicada
 * @param modifier Modificador opcional para personalização externa
 */
@Composable
fun SearchListMixBar(
    placeholder: String,
    actions: (@Composable () -> Unit)? = null,
    onSearchChange: (String) -> Unit,
    initialValue: String = "",
    suggestions: List<String> = emptyList(),
    onSuggestionClick: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var searchText by remember { mutableStateOf(initialValue) }
    var isFocused by remember { mutableStateOf(false) }

    val filteredSuggestions = remember(searchText, suggestions) {
        if (searchText.isEmpty()) {
            suggestions
        } else {
            suggestions.filter { it.contains(searchText, ignoreCase = true) }
        }
    }

    val showSuggestions = isFocused && filteredSuggestions.isNotEmpty()

    Box(
        modifier = modifier.fillMaxWidth()
    ) {
        Column {
            // Campo de busca com ícone
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(ListMixDimension.searchBarHeight)
                    .shadow(
                        elevation = ListMixDimension.cardElevation,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .background(
                        color = ListMixColors.surface,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = ListMixDimension.contentPadding)
            ) {
                Row(
                    modifier = Modifier.fillMaxHeight(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(ListMixDimension.horizontalSpacingSmall)
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Buscar",
                        tint = Color.LightGray
                    )

                    BasicTextField(
                        value = searchText,
                        onValueChange = {
                            searchText = it
                            onSearchChange(it)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .onFocusChanged { focusState ->
                                isFocused = focusState.isFocused
                            },
                        singleLine = true,
                        textStyle = ListMixTypography.bodyMedium,
                        decorationBox = { innerTextField ->
                            Box(contentAlignment = Alignment.CenterStart) {
                                if (searchText.isEmpty()) {
                                    Text(
                                        text = placeholder,
                                        style = ListMixTypography.searchPlaceholder
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )

                    // Botões de ação
                    actions?.let {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(ListMixDimension.horizontalSpacingSmall),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            it()
                        }
                    }
                }
            }

            // Lista de sugestões
            if (showSuggestions) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = ListMixDimension.cardElevation,
                            shape = RoundedCornerShape(12.dp)
                        ),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = ListMixColors.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = ListMixDimension.cardElevation)
                ) {
                    LazyColumn(modifier = Modifier.fillMaxWidth()) {
                        items(filteredSuggestions) { suggestion ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        searchText = suggestion
                                        onSearchChange(suggestion)
                                        onSuggestionClick(suggestion)
                                        isFocused = false
                                    }
                                    .padding(
                                        horizontal = ListMixDimension.contentPadding,
                                        vertical = ListMixDimension.verticalSpacingSmall
                                    ),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = null,
                                    tint = ListMixColors.textSecondary,
                                    modifier = Modifier.size(ListMixDimension.iconSizeSmall)
                                )

                                Spacer(modifier = Modifier.width(ListMixDimension.horizontalSpacingSmall))

                                Text(
                                    text = suggestion,
                                    style = ListMixTypography.bodyMedium,
                                    color = ListMixColors.textPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}