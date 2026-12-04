package com.example.terrariumcare.navigation

sealed class Screen(val route: String) {
    object Dashboard : Screen("dashboard")
    object AddTerrarium : Screen("add_terrarium")
    object TerrariumDetails : Screen("terrarium_details/{terrariumId}") {
        fun createRoute(terrariumId: Long) = "terrarium_details/$terrariumId"
    }
    object EditTerrarium : Screen("edit_terrarium/{terrariumId}") {
        fun createRoute(terrariumId: Long) = "edit_terrarium/$terrariumId"
    }
    object Animals : Screen("animals")
    object AddAnimal : Screen("add_animal?terrariumId={terrariumId}") {
        fun createRoute(terrariumId: Long? = null) =
            if (terrariumId == null) "add_animal" else "add_animal?terrariumId=$terrariumId"
    }
    object EditAnimal : Screen("edit_animal/{animalId}") {
        fun createRoute(animalId: Long) = "edit_animal/$animalId"
    }
    object Animal : Screen("animal/{animalId}") {
        fun createRoute(animalId: Long) = "animal/$animalId"
    }
    object Calendar : Screen("calendar")
    object AddCareEvent : Screen("add_care_event")
    object Settings : Screen("settings")
}
