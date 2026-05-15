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
import com.ahnafojan.bebasasap.ui.components.StatCard
import com.ahnafojan.bebasasap.model.UserSettings
import com.ahnafojan.bebasasap.util.calculateDaysBetween
import com.ahnafojan.bebasasap.util.calculatePricePerCigarette
import com.ahnafojan.bebasasap.util.formatRupiah
import com.ahnafojan.bebasasap.util.isValidDate
import com.ahnafojan.bebasasap.util.parseRupiahInput
import androidx.compose.ui.tooling.preview.Preview
import com.ahnafojan.bebasasap.ui.theme.BebasAsapTheme

@Preview(
    name = "Settings Screen",
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun SettingsScreenPreview() {
    BebasAsapTheme {
        SettingsScreen(
            settings = UserSettings(
                startDate = "2026-05-15",
                targetQuitDate = "2026-06-15",
                baselineCigarettesPerDay = 12,
                defaultPackPrice = 30000.0,
                defaultCigarettesPerPack = 12
            ),
            onSave = {},
            onBack = {}
        )
    }
}
@Composable
fun SettingsScreen(
    settings: UserSettings,
    onSave: (UserSettings) -> Unit,
    onBack: () -> Unit
) {
    var startDateText by remember(settings) {
        mutableStateOf(settings.startDate)
    }
    var defaultBrandText by remember(settings) {
        mutableStateOf(settings.defaultCigaretteBrand)
    }

    var targetQuitDateText by remember(settings) {
        mutableStateOf(settings.targetQuitDate)
    }

    var baselineText by remember(settings) {
        mutableStateOf(settings.baselineCigarettesPerDay.toString())
    }

    var defaultPackPriceText by remember(settings) {
        mutableStateOf(settings.defaultPackPrice.toLong().toString())
    }

    var defaultCigarettesPerPackText by remember(settings) {
        mutableStateOf(settings.defaultCigarettesPerPack.toString())
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

    val baseline = baselineText.toIntOrNull() ?: 0
    val packPrice = parseRupiahInput(defaultPackPriceText) ?: 0.0
    val cigarettesPerPack = defaultCigarettesPerPackText.toIntOrNull() ?: 0

    val pricePerCigarette = calculatePricePerCigarette(
        packPrice = packPrice,
        cigarettesPerPack = cigarettesPerPack
    )

    val dailyBaselineCost = baseline * pricePerCigarette

    val targetDays = if (isValidDate(startDateText) && isValidDate(targetQuitDateText)) {
        calculateDaysBetween(startDateText, targetQuitDateText) + 1
    } else {
        0
    }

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
                        text = "Target & Pengaturan",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Data ini dipakai untuk menghitung pengeluaran normal dan estimasi uang yang bisa Anda hemat.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    )
                    {
                        OutlinedTextField(
                            modifier = Modifier.fillMaxWidth(),
                            value = defaultBrandText,
                            onValueChange = { defaultBrandText = it },
                            label = { Text("Merek rokok default") },
                            placeholder = { Text("Contoh: Sampoerna") },
                            singleLine = true
                        )
                        OutlinedTextField(
                            modifier = Modifier.fillMaxWidth(),
                            value = startDateText,
                            onValueChange = { startDateText = it },
                            label = { Text("Tanggal mulai mencatat") },
                            placeholder = { Text("yyyy-MM-dd") },
                            singleLine = true
                        )

                        OutlinedTextField(
                            modifier = Modifier.fillMaxWidth(),
                            value = targetQuitDateText,
                            onValueChange = { targetQuitDateText = it },
                            label = { Text("Target tanggal berhenti") },
                            placeholder = { Text("yyyy-MM-dd") },
                            singleLine = true
                        )

                        OutlinedTextField(
                            modifier = Modifier.fillMaxWidth(),
                            value = baselineText,
                            onValueChange = { baselineText = it.filter { char -> char.isDigit() } },
                            label = { Text("Rokok normal per hari") },
                            placeholder = { Text("Contoh: 12") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )

                        OutlinedTextField(
                            modifier = Modifier.fillMaxWidth(),
                            value = defaultPackPriceText,
                            onValueChange = { defaultPackPriceText = it },
                            label = { Text("Harga default per bungkus") },
                            placeholder = { Text("Contoh: 30000") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )

                        OutlinedTextField(
                            modifier = Modifier.fillMaxWidth(),
                            value = defaultCigarettesPerPackText,
                            onValueChange = { defaultCigarettesPerPackText = it.filter { char -> char.isDigit() } },
                            label = { Text("Isi default per bungkus") },
                            placeholder = { Text("Contoh: 12") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        modifier = Modifier.weight(1f),
                        title = "Per Batang",
                        value = formatRupiah(pricePerCigarette)
                    )

                    StatCard(
                        modifier = Modifier.weight(1f),
                        title = "Normal / Hari",
                        value = formatRupiah(dailyBaselineCost)
                    )
                }
            }

            item {
                StatCard(
                    title = "Durasi Target",
                    value = if (targetDays > 0) "$targetDays hari" else "-",
                    description = "Dari tanggal mulai sampai target berhenti"
                )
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
                            val parsedBaseline = baselineText.toIntOrNull()
                            val parsedPackPrice = parseRupiahInput(defaultPackPriceText)
                            val parsedCigarettesPerPack = defaultCigarettesPerPackText.toIntOrNull()

                            errorMessage = when {
                                !isValidDate(startDateText) -> "Tanggal mulai harus valid dengan format yyyy-MM-dd."
                                !isValidDate(targetQuitDateText) -> "Target tanggal berhenti harus valid dengan format yyyy-MM-dd."
                                calculateDaysBetween(startDateText, targetQuitDateText) < 0 -> "Target berhenti tidak boleh sebelum tanggal mulai."
                                parsedBaseline == null || parsedBaseline <= 0 -> "Rokok normal per hari harus lebih dari 0."
                                parsedPackPrice == null || parsedPackPrice <= 0.0 -> "Harga default harus lebih dari 0."
                                parsedCigarettesPerPack == null || parsedCigarettesPerPack <= 0 -> "Isi per bungkus harus lebih dari 0."
                                else -> null
                            }

                            if (errorMessage == null) {
                                onSave(
                                    UserSettings(
                                        startDate = startDateText,
                                        targetQuitDate = targetQuitDateText,
                                        baselineCigarettesPerDay = parsedBaseline ?: 0,
                                        defaultCigaretteBrand = defaultBrandText.trim(),
                                        defaultPackPrice = parsedPackPrice ?: 0.0,
                                        defaultCigarettesPerPack = parsedCigarettesPerPack ?: 12
                                    )
                                )
                            }
                        }
                    ) {
                        Text("Simpan Pengaturan")
                    }

                    OutlinedButton(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onBack
                    ) {
                        Text("Kembali")
                    }
                }
            }
        }
    }

    // TODO: tambah reminder harian
    // TODO: tambah grafik statistik
    // TODO: tambah export laporan
}