package com.ahnafojan.bebasasap

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.ahnafojan.bebasasap.model.CigaretteLog
import com.ahnafojan.bebasasap.model.UserSettings
import com.ahnafojan.bebasasap.navigation.Screen
import com.ahnafojan.bebasasap.state.BebasAsapState
import com.ahnafojan.bebasasap.ui.components.AppTopBar
import com.ahnafojan.bebasasap.ui.components.BebasAsapBottomBar
import com.ahnafojan.bebasasap.ui.screens.HistoryScreen
import com.ahnafojan.bebasasap.ui.screens.HomeScreen
import com.ahnafojan.bebasasap.ui.screens.InputScreen
import com.ahnafojan.bebasasap.ui.screens.SettingsScreen
import com.ahnafojan.bebasasap.ui.theme.BebasAsapTheme
import com.ahnafojan.bebasasap.util.getTodayDate

@Composable
fun BebasAsapApp() {
    var appState by remember {
        mutableStateOf(
            BebasAsapState(
                settings = UserSettings(
                    startDate = getTodayDate(),
                    targetQuitDate = "",
                    baselineCigarettesPerDay = 12,
                    defaultCigaretteBrand = "WIN Filter",
                    defaultPackPrice = 30000.0,
                    defaultCigarettesPerPack = 12
                )
            )
        )
    }

    BebasAsapTheme {
        Scaffold(
            topBar = {
                AppTopBar(
                    title = appState.currentScreen.title,
                    subtitle = getTopBarSubtitle(appState.currentScreen)
                )
            },
            bottomBar = {
                BebasAsapBottomBar(
                    currentScreen = appState.currentScreen,
                    onScreenSelected = { selectedScreen ->
                        appState = appState.copy(
                            currentScreen = selectedScreen,
                            editingLog = null
                        )
                    }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (appState.currentScreen) {
                    Screen.Home -> {
                        HomeScreen(
                            logs = appState.logs,
                            settings = appState.settings,
                            onQuickAddToday = {
                                appState = appState.copy(
                                    logs = addOneCigaretteToday(
                                        logs = appState.logs,
                                        settings = appState.settings
                                    )
                                )
                            },
                            onQuickRemoveToday = {
                                appState = appState.copy(
                                    logs = removeOneCigaretteToday(
                                        logs = appState.logs
                                    )
                                )
                            },
                            onEditToday = {
                                val today = getTodayDate()
                                val todayLog = appState.logs.find { it.date == today }

                                appState = appState.copy(
                                    currentScreen = Screen.Input,
                                    editingLog = todayLog
                                )
                            },
                            onInputClick = {
                                appState = appState.copy(
                                    currentScreen = Screen.Input,
                                    editingLog = null
                                )
                            },
                            onHistoryClick = {
                                appState = appState.copy(
                                    currentScreen = Screen.History
                                )
                            },
                            onSettingsClick = {
                                appState = appState.copy(
                                    currentScreen = Screen.Settings
                                )
                            }
                        )
                    }

                    Screen.Input -> {
                        InputScreen(
                            settings = appState.settings,
                            editingLog = appState.editingLog,
                            onSave = { log, newDefaultSettings ->
                                val updatedLogs = if (appState.editingLog == null) {
                                    upsertDailyLog(
                                        logs = appState.logs,
                                        newLog = log
                                    )
                                } else {
                                    val logsWithoutOld = appState.logs.filterNot {
                                        it.id == appState.editingLog?.id
                                    }

                                    upsertDailyLog(
                                        logs = logsWithoutOld,
                                        newLog = log
                                    )
                                }

                                appState = appState.copy(
                                    logs = updatedLogs,
                                    settings = newDefaultSettings ?: appState.settings,
                                    editingLog = null,
                                    currentScreen = Screen.History
                                )

                                // TODO: simpan data ke Room Database
                            },
                            onCancel = {
                                appState = appState.copy(
                                    editingLog = null,
                                    currentScreen = Screen.Home
                                )
                            }
                        )
                    }

                    Screen.History -> {
                        HistoryScreen(
                            logs = appState.logs,
                            onBack = {
                                appState = appState.copy(
                                    currentScreen = Screen.Home
                                )
                            },
                            onAdd = {
                                appState = appState.copy(
                                    currentScreen = Screen.Input,
                                    editingLog = null
                                )
                            },
                            onEdit = { log ->
                                appState = appState.copy(
                                    editingLog = log,
                                    currentScreen = Screen.Input
                                )
                            },
                            onDelete = { log ->
                                appState = appState.copy(
                                    logs = appState.logs.filterNot {
                                        it.id == log.id
                                    }
                                )
                            }
                        )
                    }

                    Screen.Settings -> {
                        SettingsScreen(
                            settings = appState.settings,
                            onSave = { settings ->
                                appState = appState.copy(
                                    settings = settings,
                                    currentScreen = Screen.Home
                                )

                                // TODO: simpan pengaturan ke DataStore
                            },
                            onBack = {
                                appState = appState.copy(
                                    currentScreen = Screen.Home
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Opsi A:
 * Satu tanggal hanya punya satu CigaretteLog.
 * Kalau tanggal sudah ada, data lama diganti data baru.
 */
private fun upsertDailyLog(
    logs: List<CigaretteLog>,
    newLog: CigaretteLog
): List<CigaretteLog> {
    val hasSameDate = logs.any { it.date == newLog.date }

    return if (hasSameDate) {
        logs.map { oldLog ->
            if (oldLog.date == newLog.date) {
                newLog.copy(id = oldLog.id)
            } else {
                oldLog
            }
        }
    } else {
        logs + newLog
    }
}

/**
 * Quick tap +1 rokok untuk hari ini.
 * Jika catatan hari ini belum ada, buat baru.
 * Jika sudah ada, tambah jumlah batang.
 */
private fun addOneCigaretteToday(
    logs: List<CigaretteLog>,
    settings: UserSettings
): List<CigaretteLog> {
    val today = getTodayDate()
    val todayLog = logs.find { it.date == today }

    return if (todayLog == null) {
        logs + CigaretteLog(
            id = System.currentTimeMillis(),
            date = today,
            cigaretteBrand = settings.defaultCigaretteBrand,
            cigaretteCount = 1,
            packPrice = settings.defaultPackPrice,
            cigarettesPerPack = settings.defaultCigarettesPerPack,
            note = ""
        )
    } else {
        logs.map { log ->
            if (log.date == today) {
                log.copy(
                    cigaretteCount = log.cigaretteCount + 1
                )
            } else {
                log
            }
        }
    }
}

/**
 * Quick tap -1 / Undo untuk hari ini.
 * Jika jumlah tinggal 1 lalu dikurangi, catatan hari ini dihapus.
 */
private fun removeOneCigaretteToday(
    logs: List<CigaretteLog>
): List<CigaretteLog> {
    val today = getTodayDate()
    val todayLog = logs.find { it.date == today } ?: return logs

    return if (todayLog.cigaretteCount <= 1) {
        logs.filterNot { it.date == today }
    } else {
        logs.map { log ->
            if (log.date == today) {
                log.copy(
                    cigaretteCount = log.cigaretteCount - 1
                )
            } else {
                log
            }
        }
    }
}

private fun getTopBarSubtitle(screen: Screen): String {
    return when (screen) {
        Screen.Home -> "Pantau progres, pengeluaran, dan uang yang berhasil dihemat."
        Screen.Input -> "Catat manual jika lupa, salah input, atau ingin koreksi data."
        Screen.History -> "Lihat, edit, atau hapus catatan yang pernah dibuat."
        Screen.Settings -> "Atur target berhenti dan kebiasaan normal Anda."
    }
}