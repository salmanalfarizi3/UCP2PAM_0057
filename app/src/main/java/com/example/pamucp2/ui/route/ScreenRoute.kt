package com.example.pamucp2.ui.route

sealed class ScreenRoute(val route: String) {
    data object Login : ScreenRoute("login")
    data object Register : ScreenRoute("register")
    data object Dashboard : ScreenRoute("dashboard")
    data object Katalog : ScreenRoute("katalog")
    data object TambahTernak : ScreenRoute("tambah_ternak")
    data object Profil : ScreenRoute("profil")

    data object DetailTernak : ScreenRoute("detail_ternak/{ternakId}") {
        fun createRoute(ternakId: Int) = "detail_ternak/$ternakId"
    }

    data object EditTernak : ScreenRoute("edit_ternak/{ternakId}") {
        fun createRoute(ternakId: Int) = "edit_ternak/$ternakId"
    }
}