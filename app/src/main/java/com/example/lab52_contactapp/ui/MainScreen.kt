package com.example.lab52_contactapp.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.lab52_contactapp.ui.theme.AppBlueDark
import com.example.lab52_contactapp.viewmodel.ContactViewModel
import com.example.lab52_contactapp.viewmodel.SortOrder

@Composable
fun MainScreen(
    viewModel: ContactViewModel,
    onOpenDetail: (Int) -> Unit,
    onAddContact: () -> Unit
) {
    // Quan sát LiveData: Room báo thay đổi -> ViewModel -> Compose tự vẽ lại danh sách
    val contacts by viewModel.contacts.observeAsState(emptyList())
    val total by viewModel.totalCount.observeAsState(0)
    val query by viewModel.searchQuery.observeAsState("")
    val sortOrder by viewModel.sortOrder.observeAsState(SortOrder.NAME_ASC)
    val favoritesOnly by viewModel.favoritesOnly.observeAsState(false)

    Scaffold(
        topBar = { AppHeader(title = "Contacts", subtitle = "MainScreen · $total liên hệ") },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddContact,
                containerColor = AppBlueDark,
                contentColor = Color.White,
                modifier = Modifier.navigationBarsPadding()
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Thêm liên hệ")
            }
        }
    ) { innerPadding ->
        Column(Modifier.fillMaxSize().padding(innerPadding)) {
            OutlinedTextField(
                value = query,
                onValueChange = viewModel::setSearchQuery,
                placeholder = { Text("Search contacts...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { viewModel.setSearchQuery("") }) {
                            Icon(Icons.Filled.Clear, contentDescription = "Xóa tìm kiếm")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 12.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(onClick = viewModel::cycleSortOrder) {
                    Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(sortOrder.label)
                }
                FilterChip(
                    selected = favoritesOnly,
                    onClick = viewModel::toggleFavoritesOnly,
                    label = { Text("Yêu thích") },
                    leadingIcon = { Icon(Icons.Filled.Star, contentDescription = null) }
                )
                Spacer(Modifier.weight(1f))
                Text("${contacts.size} kết quả", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            HorizontalDivider()

            if (contacts.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = when {
                            query.isNotBlank() -> "Không tìm thấy liên hệ phù hợp"
                            favoritesOnly -> "Chưa có liên hệ yêu thích"
                            else -> "Chưa có liên hệ nào. Bấm + để thêm."
                        },
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(Modifier.fillMaxSize()) {
                    // key ổn định theo id để Compose không vẽ nhầm dòng khi danh sách thay đổi
                    items(contacts, key = { it.id }) { contact ->
                        ContactItem(
                            contact = contact,
                            onClick = { onOpenDetail(contact.id) },
                            onToggleFavorite = { viewModel.toggleFavorite(contact) }
                        )
                        HorizontalDivider(Modifier.padding(start = 78.dp))
                    }
                }
            }
        }
    }
}
