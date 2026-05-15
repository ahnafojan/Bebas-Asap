package com.ahnafojan.bebasasap.navigation

enum class Screen(
    val label: String,
    val title: String,
    val iconText: String
) {
    Home(
        label = "Dashboard",
        title = "Bebas Asap",
        iconText = "🏠"
    ),
    Input(
        label = "Catat",
        title = "Catat Rokok",
        iconText = "＋"
    ),
    History(
        label = "Riwayat",
        title = "Riwayat",
        iconText = "📋"
    ),
    Settings(
        label = "Pengaturan",
        title = "Target & Pengaturan",
        iconText = "⚙"
    );

    companion object {
        val bottomItems = listOf(
            Home,
            Input,
            History,
            Settings
        )
    }
}