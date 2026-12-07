package com.example.pamucp2.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pamucp2.modeldata.HewanDto
import com.example.pamucp2.ui.component.TernakBottomBar
import com.example.pamucp2.ui.component.TernakCard
import com.example.pamucp2.ui.theme.*

@Composable
fun DashboardScreen(
    namaPengguna: String,
    daftarHewan: List<HewanDto>,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onRetry: () -> Unit = {},
    onNavigateTab: (String) -> Unit = {},
    onNavigateTambah: () -> Unit = {},
    onNavigateKatalog: () -> Unit = {},
    onSelectHewan: (HewanDto) -> Unit = {}
) {
    val totalTernak = daftarHewan.size
    val totalTersedia = daftarHewan.count { it.status.equals("tersedia", ignoreCase = true) }
    val totalTerjual = totalTernak - totalTersedia

    Scaffold(
        containerColor = BackgroundLight,
        bottomBar = { TernakBottomBar(currentRoute = "dashboard", onNavigate = onNavigateTab) },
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = GreenPrimary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Halo, $namaPengguna",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = SurfaceWhite
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Pantau populasi dan status penjualan ternak Anda.",
                                style = MaterialTheme.typography.bodySmall,
                                color = GreenContainer
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .background(GreenDark, RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Grass,
                                contentDescription = null,
                                tint = SurfaceWhite,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        title = "Total Ternak",
                        value = totalTernak.toString(),
                        icon = Icons.Filled.Pets,
                        containerColor = GreenContainer,
                        accentColor = GreenPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Tersedia",
                        value = totalTersedia.toString(),
                        icon = Icons.Filled.Verified,
                        containerColor = StatusHealthyBg,
                        accentColor = StatusHealthyText,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Terjual",
                        value = totalTerjual.toString(),
                        icon = Icons.Filled.Sell,
                        containerColor = BrownContainer,
                        accentColor = BrownAccent,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Ternak Terbaru",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    TextButton(onClick = onNavigateKatalog) {
                        Text("Lihat Semua", color = GreenPrimary, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            when {
                isLoading && daftarHewan.isEmpty() -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = GreenPrimary)
                        }
                    }
                }
                !errorMessage.isNullOrBlank() && daftarHewan.isEmpty() -> {
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = StatusSickBg)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(errorMessage, color = StatusSickText)
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedButton(onClick = onRetry) {
                                    Text("Coba Lagi")
                                }
                            }
                        }
                    }
                }
                daftarHewan.isEmpty() -> {
                    item {
                        Text(
                            text = "Belum ada data ternak. Tekan + untuk menambahkan.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
                else -> {
                    items(daftarHewan.take(5), key = { it.id }) { hewan ->
                        TernakCard(hewan = hewan, onClick = { onSelectHewan(hewan) })
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    icon: ImageVector,
    containerColor: Color,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, OutlineSubtle)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(containerColor, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
    }
}