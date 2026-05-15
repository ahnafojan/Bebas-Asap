package com.ahnafojan.bebasasap.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.ahnafojan.bebasasap.model.CigaretteLog
import com.ahnafojan.bebasasap.model.UserSettings
import com.ahnafojan.bebasasap.util.calculateLogCost
import com.ahnafojan.bebasasap.util.formatRupiah
import com.ahnafojan.bebasasap.util.getTodayDate
import com.ahnafojan.bebasasap.util.isValidDate
import com.ahnafojan.bebasasap.util.parseRupiahInput
import androidx.compose.ui.tooling.preview.Preview
import com.ahnafojan.bebasasap.ui.theme.BebasAsapTheme
import androidx.compose.ui.Alignment
import androidx.compose.material3.Checkbox

@Preview(
    name = "Input Screen",
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun InputScreenPreview() {
    BebasAsapTheme {
        InputScreen(
            settings = UserSettings(
                startDate = "2026-05-15",
                targetQuitDate = "2026-06-15",
                baselineCigarettesPerDay = 12,
                defaultPackPrice = 30000.0,
                defaultCigarettesPerPack = 12
            ),
            editingLog = null,
            onSave = { _, _ -> },
            onCancel = {}
        )
    }
}
@Composable
fun InputScreen(
    settings: UserSettings,
    editingLog: CigaretteLog?,
    onSave: (CigaretteLog, UserSettings?) -> Unit,
    onCancel: () -> Unit
) {
    val isEditing = editingLog != null

    var dateText by remember(editingLog?.id) {
        mutableStateOf(editingLog?.date ?: getTodayDate())
    }

    var cigaretteCountText by remember(editingLog?.id) {
        mutableStateOf(editingLog?.cigaretteCount?.toString() ?: "0")
    }

    var packPriceText by remember(editingLog?.id, settings.defaultPackPrice) {
        mutableStateOf(
            editingLog?.packPrice?.toLong()?.toString()
                ?: settings.defaultPackPrice.toLong().toString()
        )
    }
    var brandText by remember(editingLog?.id, settings.defaultCigaretteBrand) {
        mutableStateOf(
            editingLog?.cigaretteBrand ?: settings.defaultCigaretteBrand
        )
    }

    var makeDefault by remember {
        mutableStateOf(false)
    }

    var cigarettesPerPackText by remember(editingLog?.id, settings.defaultCigarettesPerPack) {
        mutableStateOf(
            editingLog?.cigarettesPerPack?.toString()
                ?: settings.defaultCigarettesPerPack.toString()
        )
    }

    var noteText by remember(editingLog?.id) {
        mutableStateOf(editingLog?.note ?: "")
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

    val previewCount = cigaretteCountText.toIntOrNull() ?: 0
    val previewPackPrice = parseRupiahInput(packPriceText) ?: 0.0
    val previewPerPack = cigarettesPerPackText.toIntOrNull() ?: 0
    val previewCost = calculateLogCost(
        cigaretteCount = previewCount,
        packPrice = previewPackPrice,
        cigarettesPerPack = previewPerPack
    )

    Scaffold { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (isEditing) "Edit Catatan" else "Catat Rokok",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Catat dengan jujur, bukan untuk menyalahkan diri sendiri, tapi untuk melihat progres.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            modifier = Modifier.fillMaxWidth(),
                            value = dateText,
                            onValueChange = { dateText = it },
                            label = { Text("Tanggal") },
                            placeholder = { Text("yyyy-MM-dd") },
                            singleLine = true
                        )
                        OutlinedTextField(
                            modifier = Modifier.fillMaxWidth(),
                            value = brandText,
                            onValueChange = { brandText = it },
                            label = { Text("Merek rokok") },
                            placeholder = { Text("Contoh: WIN Filter, POETRI") },
                            singleLine = true
                        )

                        OutlinedTextField(
                            modifier = Modifier.fillMaxWidth(),
                            value = cigaretteCountText,
                            onValueChange = { cigaretteCountText = it.filter { char -> char.isDigit() } },
                            label = { Text("Jumlah batang") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    val current = cigaretteCountText.toIntOrNull() ?: 0
                                    cigaretteCountText = (current - 1).coerceAtLeast(0).toString()
                                }
                            ) {
                                Text("-1")
                            }

                            Button(
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    val current = cigaretteCountText.toIntOrNull() ?: 0
                                    cigaretteCountText = (current + 1).toString()
                                }
                            ) {
                                Text("+1")
                            }
                        }

                        OutlinedTextField(
                            modifier = Modifier.fillMaxWidth(),
                            value = packPriceText,
                            onValueChange = { packPriceText = it },
                            label = { Text("Harga per bungkus") },
                            placeholder = { Text("Contoh: 30000") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )

                        OutlinedTextField(
                            modifier = Modifier.fillMaxWidth(),
                            value = cigarettesPerPackText,
                            onValueChange = { cigarettesPerPackText = it.filter { char -> char.isDigit() } },
                            label = { Text("Isi rokok per bungkus") },
                            placeholder = { Text("Contoh: 12") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = makeDefault,
                                onCheckedChange = { makeDefault = it }
                            )

                            Text(
                                text = "Jadikan merek, harga, dan isi bungkus ini sebagai default",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }

                        OutlinedTextField(
                            modifier = Modifier.fillMaxWidth(),
                            value = noteText,
                            onValueChange = { noteText = it },
                            label = { Text("Catatan opsional") },
                            placeholder = { Text("Contoh: setelah makan, saat stres, saat ngopi") },
                            minLines = 2
                        )
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Estimasi biaya catatan ini",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Text(
                            text = formatRupiah(previewCost),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            if (errorMessage != null) {
                item {
                    Text(
                        text = errorMessage.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            val cigaretteCount = cigaretteCountText.toIntOrNull()
                            val packPrice = parseRupiahInput(packPriceText)
                            val cigarettesPerPack = cigarettesPerPackText.toIntOrNull()

                            errorMessage = when {
                                brandText.isBlank() -> "Merek rokok tidak boleh kosong."
                                !isValidDate(dateText) -> "Tanggal harus format yyyy-MM-dd dan valid."
                                cigaretteCount == null || cigaretteCount < 0 -> "Jumlah batang tidak valid."
                                packPrice == null || packPrice <= 0.0 -> "Harga per bungkus harus lebih dari 0."
                                cigarettesPerPack == null || cigarettesPerPack <= 0 -> "Isi per bungkus harus lebih dari 0."
                                else -> null
                            }

                            if (errorMessage == null) {
                                val log = CigaretteLog(
                                    id = editingLog?.id ?: System.currentTimeMillis(),
                                    date = dateText,
                                    cigaretteBrand = brandText.trim(),
                                    cigaretteCount = cigaretteCount ?: 0,
                                    packPrice = packPrice ?: 0.0,
                                    cigarettesPerPack = cigarettesPerPack ?: 1,
                                    note = noteText.trim()
                                )

                                val newDefaultSettings = if (makeDefault) {
                                    settings.copy(
                                        defaultCigaretteBrand = brandText.trim(),
                                        defaultPackPrice = packPrice ?: settings.defaultPackPrice,
                                        defaultCigarettesPerPack = cigarettesPerPack ?: settings.defaultCigarettesPerPack
                                    )
                                } else {
                                    null
                                }

                                onSave(log, newDefaultSettings)
                            }
                        }
                    ) {
                        Text(text = if (isEditing) "Update" else "Simpan")
                    }

                    OutlinedButton(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onCancel
                    ) {
                        Text("Batal")
                    }
                }
            }
        }
    }
}