package com.example.pamucp2.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.pamucp2.modeldata.HewanDto
import com.example.pamucp2.ui.component.TernakTextField
import com.example.pamucp2.ui.component.TernakTopBar
import com.example.pamucp2.ui.theme.*

@Composable
fun EditTernakScreen(
    hewanAwal: HewanDto,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onNavigateBack: () -> Unit = {},
    onUpdateClick: (id: Int, nama: String, jenis: String, tanggalLahir: String?, harga: Int, status: String) -> Unit
) {
    var nama by remember(hewanAwal) { mutableStateOf(hewanAwal.nama) }
    var jenis by remember(hewanAwal) { mutableStateOf(hewanAwal.jenis) }
    var tanggalLahir by remember(hewanAwal) { mutableStateOf(hewanAwal.tanggalLahir ?: "") }
    var harga by remember(hewanAwal) { mutableStateOf(hewanAwal.harga.toString()) }
    var status by remember(hewanAwal) { mutableStateOf(hewanAwal.status) }

    val jenisOptions = listOf("Sapi", "Kambing", "Domba", "Ayam", "Bebek")
    val statusOptions = listOf("tersedia", "terjual")

    Scaffold(
        containerColor = BackgroundLight,
        topBar = {
            TernakTopBar(
                title = "Edit Data Ternak",
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            TernakTextField(
                value = nama,
                onValueChange = { nama = it },
                label = "Nama Hewan",
                leadingIcon = Icons.Filled.Pets
            )

            Text("Jenis Hewan", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(jenisOptions) { item ->
                    FilterChip(
                        selected = jenis == item,
                        onClick = { jenis = item },
                        label = { Text(item) },
                        shape = RoundedCornerShape(50),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GreenPrimary,
                            selectedLabelColor = SurfaceWhite,
                            containerColor = SurfaceWhite
                        )
                    )
                }
            }

            TernakTextField(
                value = harga,
                onValueChange = { harga = it.filter { ch -> ch.isDigit() } },
                label = "Harga (Rp)",
                leadingIcon = Icons.Filled.Payments,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            TernakTextField(
                value = tanggalLahir,
                onValueChange = { tanggalLahir = it },
                label = "Tanggal Lahir (YYYY-MM-DD, opsional)",
                leadingIcon = Icons.Filled.CalendarToday
            )

            Text("Status", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(statusOptions) { item ->
                    FilterChip(
                        selected = status == item,
                        onClick = { status = item },
                        label = { Text(item.replaceFirstChar { it.uppercase() }) },
                        shape = RoundedCornerShape(50),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrownAccent,
                            selectedLabelColor = SurfaceWhite,
                            containerColor = SurfaceWhite
                        )
                    )
                }
            }

            if (!errorMessage.isNullOrBlank()) {
                Surface(color = StatusSickBg, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = errorMessage,
                        color = StatusSickText,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    onUpdateClick(
                        hewanAwal.id,
                        nama.trim(),
                        jenis,
                        tanggalLahir.trim().ifBlank { null },
                        harga.toIntOrNull() ?: 0,
                        status
                    )
                },
                enabled = !isLoading && nama.isNotBlank() && (harga.toIntOrNull() ?: 0) > 0,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = SurfaceWhite, modifier = Modifier.size(22.dp))
                } else {
                    Text("Perbarui Data", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}