package com.ahnafojan.bebasasap.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ahnafojan.bebasasap.model.CigaretteLog
import com.ahnafojan.bebasasap.model.UserSettings
import com.ahnafojan.bebasasap.ui.components.StatCard
import com.ahnafojan.bebasasap.ui.components.SummaryCard
import com.ahnafojan.bebasasap.util.calculateDaysBetween
import com.ahnafojan.bebasasap.util.calculateDaysSince
import com.ahnafojan.bebasasap.util.calculateDaysUntil
import com.ahnafojan.bebasasap.util.calculateLogCost
import com.ahnafojan.bebasasap.util.calculateSavedMoney
import com.ahnafojan.bebasasap.util.calculateTotalCigarettes
import com.ahnafojan.bebasasap.util.calculateTotalCost
import com.ahnafojan.bebasasap.util.formatRupiah
import com.ahnafojan.bebasasap.util.getTodayDate
import com.ahnafojan.bebasasap.util.isValidDate
import kotlin.math.abs

@Composable
fun HomeScreen(
    logs: List<CigaretteLog>,
    settings: UserSettings,
    onQuickAddToday: () -> Unit,
    onQuickRemoveToday: () -> Unit,
    onEditToday: () -> Unit,
    onInputClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val today = getTodayDate()
    val todayLog = logs.find { it.date == today }

    val cigarettesToday = todayLog?.cigaretteCount ?: 0
    val costToday = todayLog?.let { calculateLogCost(it) } ?: 0.0

    val totalCigarettes = calculateTotalCigarettes(logs)
    val totalCost = calculateTotalCost(logs)

    val daysSinceStart = calculateDaysSince(settings.startDate)
    val savedMoney = calculateSavedMoney(
        settings = settings,
        logs = logs,
        daysSinceStart = daysSinceStart
    )

    val savingText = when {
        logs.isEmpty() || settings.baselineCigarettesPerDay <= 0 -> {
            "Mulai catat dulu"
        }

        savedMoney >= 0 -> {
            "Anda hemat ${formatRupiah(savedMoney)}"
        }

        else -> {
            "Lebih boros ${formatRupiah(abs(savedMoney))}"
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            QuickTapCard(
                cigarettesToday = cigarettesToday,
                costToday = costToday,
                baselineCigarettesPerDay = settings.baselineCigarettesPerDay,
                onAdd = onQuickAddToday,
                onRemove = onQuickRemoveToday,
                onEditToday = onEditToday
            )
        }

        item {
            SummaryCard(
                title = "Estimasi Hemat",
                value = savingText,
                description = "Dihitung dari kebiasaan normal, harga rokok default, dan catatan aktual."
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    modifier = Modifier.weight(1f),
                    title = "Hari Ini",
                    value = "$cigarettesToday batang",
                    description = formatRupiah(costToday)
                )

                StatCard(
                    modifier = Modifier.weight(1f),
                    title = "Total Batang",
                    value = "$totalCigarettes",
                    description = "Semua catatan"
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    modifier = Modifier.weight(1f),
                    title = "Total Biaya",
                    value = formatRupiah(totalCost),
                    description = "Pengeluaran aktual"
                )

                StatCard(
                    modifier = Modifier.weight(1f),
                    title = "Hari Tercatat",
                    value = logs.map { it.date }.distinct().size.toString(),
                    description = "Hari unik"
                )
            }
        }

        item {
            TargetProgressCard(settings = settings)
        }

        item {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onInputClick
                ) {
                    Text(text = "Input Manual / Koreksi")
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        modifier = Modifier.weight(1f),
                        onClick = onHistoryClick
                    ) {
                        Text(text = "Riwayat")
                    }

                    OutlinedButton(
                        modifier = Modifier.weight(1f),
                        onClick = onSettingsClick
                    ) {
                        Text(text = "Pengaturan")
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickTapCard(
    cigarettesToday: Int,
    costToday: Double,
    baselineCigarettesPerDay: Int,
    onAdd: () -> Unit,
    onRemove: () -> Unit,
    onEditToday: () -> Unit
) {
    val remainingText = if (baselineCigarettesPerDay > 0) {
        val remaining = baselineCigarettesPerDay - cigarettesToday

        when {
            remaining > 0 -> "Sisa $remaining batang dari batas normal harian Anda."
            remaining == 0 -> "Anda sudah mencapai batas normal harian."
            else -> "Melebihi batas normal ${abs(remaining)} batang. Tetap catat dengan jujur."
        }
    } else {
        "Atur kebiasaan normal di menu Pengaturan agar target harian bisa dihitung."
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Catatan Hari Ini",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )

                Text(
                    text = "$cigarettesToday batang",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )

                Text(
                    text = "Estimasi biaya: ${formatRupiah(costToday)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Text(
                text = remainingText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    modifier = Modifier.weight(1f),
                    enabled = cigarettesToday > 0,
                    onClick = onRemove
                ) {
                    Text("-1")
                }

                Button(
                    modifier = Modifier.weight(2f),
                    onClick = onAdd
                ) {
                    Text("+1 Rokok")
                }
            }

            OutlinedButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = onEditToday
            ) {
                Text("Edit Hari Ini")
            }
        }
    }
}

@Composable
private fun TargetProgressCard(
    settings: UserSettings
) {
    val hasValidTarget = isValidDate(settings.startDate) && isValidDate(settings.targetQuitDate)
    val daysSinceStart = calculateDaysSince(settings.startDate)
    val daysUntilTarget = calculateDaysUntil(settings.targetQuitDate)

    val totalTargetDays = if (hasValidTarget) {
        (calculateDaysBetween(settings.startDate, settings.targetQuitDate) + 1)
            .toFloat()
            .coerceAtLeast(1f)
    } else {
        1f
    }

    val progress = if (hasValidTarget) {
        (daysSinceStart / totalTargetDays).coerceIn(0f, 1f)
    } else {
        0f
    }

    val targetMessage = when {
        !hasValidTarget -> "Atur tanggal mulai dan target berhenti di halaman pengaturan."
        daysUntilTarget > 0 -> "Sisa $daysUntilTarget hari menuju target berhenti."
        daysUntilTarget == 0 -> "Hari ini adalah target berhenti Anda."
        else -> "Target sudah lewat ${abs(daysUntilTarget)} hari. Anda bisa evaluasi dan atur target baru."
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Progress Target Berhenti",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = targetMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}