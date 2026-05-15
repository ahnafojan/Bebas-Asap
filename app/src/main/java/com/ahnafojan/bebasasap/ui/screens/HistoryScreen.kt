package com.ahnafojan.bebasasap.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ahnafojan.bebasasap.ui.components.EmptyState
import com.ahnafojan.bebasasap.model.CigaretteLog
import com.ahnafojan.bebasasap.util.calculateLogCost
import com.ahnafojan.bebasasap.util.formatRupiah
import androidx.compose.ui.tooling.preview.Preview
import com.ahnafojan.bebasasap.ui.theme.BebasAsapTheme
@Preview(
    name = "History Screen",
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun HistoryScreenPreview() {
    BebasAsapTheme {
        HistoryScreen(
            logs = listOf(
                CigaretteLog(
                    id = 1L,
                    date = "2026-05-15",
                    cigaretteBrand = "WIN Filter",
                    cigaretteCount = 8,
                    packPrice = 30000.0,
                    cigarettesPerPack = 12,
                    note = "Setelah makan siang"
                ),
                CigaretteLog(
                    id = 2L,
                    date = "2026-05-14",
                    cigaretteBrand = "WIN Filter",
                    cigaretteCount = 5,
                    packPrice = 30000.0,
                    cigarettesPerPack = 12,
                    note = "Saat ngopi"
                )
            ),
            onBack = {},
            onAdd = {},
            onEdit = {},
            onDelete = {}
        )
    }
}
@Composable
fun HistoryScreen(
    logs: List<CigaretteLog>,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onEdit: (CigaretteLog) -> Unit,
    onDelete: (CigaretteLog) -> Unit
) {
    Scaffold { innerPadding ->
        if (logs.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                verticalArrangement = Arrangement.Center
            ) {
                EmptyState(
                    title = "Belum ada riwayat",
                    message = "Mulai catat konsumsi rokok agar Anda bisa melihat pola dan pengeluaran.",
                    buttonText = "Catat Sekarang",
                    onButtonClick = onAdd
                )

                OutlinedButton(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    onClick = onBack
                ) {
                    Text("Kembali")
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Riwayat Catatan",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Anda bisa mengedit jika ada data yang salah atau lupa dicatat.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                item {
                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onAdd
                    ) {
                        Text("Tambah Catatan")
                    }
                }

                items(
                    items = logs.sortedWith(
                        compareByDescending<CigaretteLog> { it.date }
                            .thenByDescending { it.id }
                    ),
                    key = { it.id }
                ) { log ->
                    HistoryItem(
                        log = log,
                        onEdit = { onEdit(log) },
                        onDelete = { onDelete(log) }
                    )
                }

                item {
                    OutlinedButton(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onBack
                    ) {
                        Text("Kembali ke Dashboard")
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryItem(
    log: CigaretteLog,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val cost = calculateLogCost(log)

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = log.cigaretteBrand,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = "${log.cigaretteCount} batang • ${formatRupiah(log.packPrice)} / ${log.cigarettesPerPack} batang",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "Biaya: ${formatRupiah(cost)}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )

            if (log.note.isNotBlank()) {
                Text(
                    text = log.note,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    modifier = Modifier.weight(1f),
                    onClick = onEdit
                ) {
                    Text("Edit")
                }

                OutlinedButton(
                    modifier = Modifier.weight(1f),
                    onClick = onDelete
                ) {
                    Text("Hapus")
                }
            }
        }
    }
}