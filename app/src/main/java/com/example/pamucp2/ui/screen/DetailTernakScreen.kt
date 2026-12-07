package com.example.pamucp2.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pamucp2.modeldata.HewanDto
import com.example.pamucp2.ui.component.*
import com.example.pamucp2.ui.theme.*

@Composable
fun DetailTernakScreen(
    hewan: HewanDto?,
    isLoading: Boolean = false,
    onNavigateBack: () -> Unit = {},
    onNavigateEdit: (HewanDto) -> Unit = {},
    onDeleteConfirm: (HewanDto) -> Unit = {}
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (showDeleteDialog && hewan != null) {
        DeleteConfirmationDialog(
            namaTernak = hewan.nama,
            onConfirm = {
                showDeleteDialog = false
                onDeleteConfirm(hewan)
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    Scaffold(
        containerColor = BackgroundLight,
        topBar = {
            TernakTopBar(
                title = "Detail Ternak",
                canNavigateBack = true,
                onNavigateBack = onNavigateBack,
                actions = {
                    if (hewan != null) {
                        IconButton(onClick = { onNavigateEdit(hewan) }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit", tint = GreenPrimary)
                        }
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = "Hapus", tint = StatusSickText)
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        if (isLoading || hewan == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = GreenPrimary)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                    border = BorderStroke(1.dp, OutlineSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(GreenContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = getIconByJenis(hewan.jenis),
                                contentDescription = hewan.jenis,
                                tint = GreenPrimary,
                                modifier = Modifier.size(40.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = hewan.nama,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        Text(
                            text = hewan.jenis,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        StatusTernakBadge(status = hewan.status)
                    }
                }

                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                    border = BorderStroke(1.dp, OutlineSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Informasi Ternak",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        DetailRow(Icons.Filled.Payments, "Harga", formatRupiah(hewan.harga))
                        DetailRow(
                            Icons.Filled.CalendarToday,
                            "Tanggal Lahir",
                            hewan.tanggalLahir?.ifBlank { "-" } ?: "-"
                        )
                        DetailRow(
                            Icons.Filled.Info,
                            "Status",
                            hewan.status.replaceFirstChar { it.uppercase() }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { showDeleteDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, StatusSickText),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    ) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = null, tint = StatusSickText)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Hapus", color = StatusSickText, fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                        onClick = { onNavigateEdit(hewan) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Edit Data", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailRow(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = BrownAccent, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary, modifier = Modifier.weight(1f))
        Text(text = value, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = TextPrimary)
    }
}