package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.DiscoveryEntity
import com.example.ui.ShareUtils
import com.example.ui.components.DiscoveryListCard
import com.example.ui.components.EmptyStateView

@Composable
fun FavoritesScreen(
    favorites: List<DiscoveryEntity>,
    query: String,
    onQueryChange: (String) -> Unit,
    onOpenDiscovery: (Long) -> Unit,
    onToggleFavorite: (DiscoveryEntity) -> Unit,
    onExploreHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "المفضلة",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "${favorites.size} اكتشاف مهم محفوظ للرجوع السريع",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text("ابحث داخل مفضلاتك...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Rounded.Clear, contentDescription = "مسح البحث")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("favorites_search_input")
            )

            if (favorites.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Rounded.FavoriteBorder,
                    title = if (query.isBlank()) "لا توجد عناصر مفضلة بعد" else "لا توجد نتائج مطابقة",
                    subtitle = if (query.isBlank()) {
                        "اضغط على أيقونة القلب في أي اكتشاف لحفظه هنا والوصول إليه بسهولة لاحقاً."
                    } else {
                        "جرّب البحث بكلمة مختلفة."
                    },
                    actionLabel = if (query.isBlank()) "استكشاف الأشياء" else null,
                    onAction = if (query.isBlank()) onExploreHome else null
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(favorites, key = { it.id }) { item ->
                        DiscoveryListCard(
                            discovery = item,
                            onClick = { onOpenDiscovery(item.id) },
                            onToggleFavorite = { onToggleFavorite(item) },
                            trailingAction = {
                                IconButton(
                                    onClick = { ShareUtils.shareDiscovery(context, item) }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Share,
                                        contentDescription = "مشاركة",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
