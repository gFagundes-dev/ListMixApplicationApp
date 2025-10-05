package br.com.listmix.listmixapplicationapp.settings.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.listmix.listmixapplicationapp.core.presentation.components.ui.ListMixColors
import br.com.listmix.listmixapplicationapp.core.presentation.components.ui.ListMixTypography
import br.com.listmix.listmixapplicationapp.settings.data.SettingsOptionsItem

@Composable
fun CardSettingsOptions(
    item: SettingsOptionsItem
){
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        onClick = item.onClick,
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = item.title,
                color = Color(0xFF374151),
                fontSize = 16.sp
            )
            item.icon?.let {
                Icon(
                    imageVector = it,
                    contentDescription = null,
                    tint = ListMixColors.primary
                )
            }
        }
    }

}

// Componente para seção do menu
@Composable
fun SettingsSection(
    title: String? = null,
    items: List<SettingsOptionsItem>,
) {
    Column(modifier = Modifier) {
        title?.let {
            Text(
                text = it,
                modifier = Modifier
                    .padding(start = 4.dp, bottom = 12.dp),
                style = ListMixTypography.labelMedium,
                color = ListMixColors.syncGray
            )
        }
        items.forEach { itemMenu ->
            CardSettingsOptions(item = itemMenu)
        }
    }
}
