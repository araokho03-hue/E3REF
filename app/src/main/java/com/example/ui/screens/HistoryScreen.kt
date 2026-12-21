package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.DiscoveryCategory
import com.example.data.local.DiscoveryEntity
import com.example.ui.components.DiscoveryListCard
import com.example.ui.components.EmptyStateView

@Composable
fun HistoryScreen(
    discoveries: List<DiscoveryEntity>,
    query: String,
    selectedCategory: DiscoveryCategory,
    onQueryChange: (String) -> Unit,
    onSelectCategory: (DiscoveryCategory) -> Unit,
    onOpenDiscovery: (Long) -> Unit,
    onToggleFavorite: (DiscoveryEntity) -> Unit,
    onDeleteDiscovery: (Long) -> Unit,
    onClearAll: () -> Unit,
    onRestoreExamples: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showClearDialog by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "سجل الاكتشافات",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${discoveries.size} نتيجة محفوظة محلياً على جهازك",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (discoveries.isNotEmpty()) {
                    IconButton(
                        onClick = { showClearDialog = true },
                        modifier = Modifier.testTag("history_clear_all_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteSweep,
                            contentDescription = "مسح السجل بالكامل",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text("ابحث بالاسم أو النص أو الوصف...") },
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
                    .testTag("history_search_input")
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(DiscoveryCategory.entries, key = { it.id }) { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { onSelectCategory(category) },
                        label = { Text(category.labelAr) },
                        modifier = Modifier.testTag("history_filter_${category.id}")
                    )
                }
            }

            if (discoveries.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Rounded.History,
                    title = if (query.isBlank() && selectedCategory == DiscoveryCategory.ALL) {
                        "السجل فارغ حالياً"
                    } else {
                        "لا توجد نتائج مطابقة"
                    },
                    subtitle = if (query.isBlank() && selectedCategory == DiscoveryCategory.ALL) {
                        "ستُحفظ هنا كل صورك وتحليلاتك السابقة للرجوع إليها في أي وقت."
                    } else {
                        "جرّب تغيير كلمة البحث أو اختيار تصنيف آخر."
                    },
                    actionLabel = if (query.isBlank() && selectedCategory == DiscoveryCategory.ALL) {
                        "استعادة الأمثلة التوضيحية"
                    } else null,
                    onAction = if (query.isBlank() && selectedCategory == DiscoveryCategory.ALL) {
                        onRestoreExamples
                    } else null
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(discoveries, key = { it.id }) { item ->
                        DiscoveryListCard(
                            discovery = item,
                            onClick = { onOpenDiscovery(item.id) },
                            onToggleFavorite = { onToggleFavorite(item) },
                            trailingAction = {
                                IconButton(
                                    onClick = { onDeleteDiscovery(item.id) },
                                    modifier = Modifier.testTag("history_delete_${item.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "حذف العنصر",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("مسح سجل الاكتشافات؟") },
            text = { Text("سيتم حذف جميع الاكتشافات والمفضلة والمحادثات المحفوظة محلياً.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDialog = false
                        onClearAll()
                    }
                ) {
                    Text("مسح الكل", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }
}
