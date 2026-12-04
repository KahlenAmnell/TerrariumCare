package com.example.terrariumcare.navigation

fun tabRouteFor(route: String?, hasAnimalArgument: Boolean = false): String {
    val base = route?.substringBefore('/')?.substringBefore('?')
    return when (base) {
        "animals", "animal", "add_animal", "edit_animal" -> Screen.Animals.route
        "settings" -> Screen.Settings.route
        "add_care_event" -> if (hasAnimalArgument) Screen.Animals.route else Screen.Dashboard.route
        else -> Screen.Dashboard.route
    }
}
