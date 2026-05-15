package com.ahnafojan.bebasasap.state

import com.ahnafojan.bebasasap.model.CigaretteLog
import com.ahnafojan.bebasasap.model.UserSettings
import com.ahnafojan.bebasasap.navigation.Screen

data class BebasAsapState(
    val logs: List<CigaretteLog> = emptyList(),
    val settings: UserSettings = UserSettings(),
    val currentScreen: Screen = Screen.Home,
    val editingLog: CigaretteLog? = null
)