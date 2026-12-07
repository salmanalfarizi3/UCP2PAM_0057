package com.example.pamucp2.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pamucp2.modeldata.HewanDto
import com.example.pamucp2.ui.component.TernakBottomBar
import com.example.pamucp2.ui.component.TernakCard
import com.example.pamucp2.ui.component.TernakTopBar
import com.example.pamucp2.ui.theme.*

@Composable
fun KatalogScreen(
    daftarHewan: List<HewanDto>,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onRetry: () -> Unit = {},
    onNavigateTab: (String) -> Unit = {},
    onNavigateTambah: () -> Unit = {},
    onSelectHewan: (HewanDto) -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("Semua") }
    val filterList = listOf("Semua", "Tersedia", "Terjual", "Sapi", "Kambing", "Domba", "Ayam")

    val filteredList = remember(daftarHewan, searchQuery, selectedFilter) {
        daftarHewan.filter { item ->
            val matchFilter = when (selectedFilter) {
                "Semua" -> true
                "Tersedia", "Terjual" -> item.status.equals(selectedFilter, ignoreCase = true)
                else -> item.jenis.equals(selectedFilter, ignoreCase = true)
            }
            val matchQuery = searchQuery.isBlank() ||
                    item.nama.contains(searchQuery, ignoreCase = true) ||
                    item.jenis.contains(searchQuery, ignoreCase = true)
            matchFilter && matchQuery
        }
    }

    Scaffold(
        containerColor = BackgroundLight,
        topBar = {
            TernakTopBar(
                title = "Katalog Ternak",
                actions = {
                    IconButton(onClick = onRetry) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Refresh", tint = GreenPrimary)
                    }
                }
            )
        },
        bottomBar = { TernakBottomBar(currentRoute = "katalog", onNavigate = onNavigateTab) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateTambah,
                containerColor = GreenPrimary,
                contentColor = SurfaceWhite,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Tambah Ternak")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Cari nama atau jenis hewan...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = GreenPrimary) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = "Hapus Pencarian")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SurfaceWhite,
                    unfocusedContainerColor = SurfaceWhite,
                    focusedBorderColor = GreenPrimary,
                    unfocusedBorderColor = OutlineSubtle
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filterList) { filter ->
                    val selected = selectedFilter == filter
                    FilterChip(
                        selected = selected,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter) },
                        shape = RoundedCornerShape(50),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GreenPrimary,
                            selectedLabelColor = SurfaceWhite,
                            containerColor = SurfaceWhite,
                            labelColor = TextSecondary
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            when {
                isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = GreenPrimary)
                    }
                }
                !errorMessage.isNullOrBlank() && daftarHewan.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(errorMessage, color = StatusSickText)
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = onRetry,
                                colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary)
                            ) {
                                Text("Muat Ulang")
                            }
                        }
                    }
                }
                filteredList.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Filled.Pets,
                                contentDescription = null,
                                tint = TextSecondary.copy(alpha = 0.5f),
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Data ternak tidak ditemukan",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = TextPrimary
                            )
                            Text(
                                text = "Coba ubah kata kunci atau tambahkan data baru.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filteredList, key = { it.id }) { hewan ->
                            TernakCard(hewan = hewan, onClick = { onSelectHewan(hewan) })
                        }
                    }
                }
            }
        }
    }
}