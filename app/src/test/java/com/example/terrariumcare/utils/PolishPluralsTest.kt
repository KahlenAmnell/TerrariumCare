package com.example.terrariumcare.utils

import org.junit.Assert.assertEquals
import org.junit.Test

class PolishPluralsTest {

    private fun animals(n: Int) = "$n " + pluralPl(n, "zwierzę", "zwierzęta", "zwierząt")

    @Test
    fun zero_usesManyForm() = assertEquals("0 zwierząt", animals(0))

    @Test
    fun one_usesOneForm() = assertEquals("1 zwierzę", animals(1))

    @Test
    fun twoToFour_useFewForm() {
        assertEquals("2 zwierzęta", animals(2))
        assertEquals("4 zwierzęta", animals(4))
        assertEquals("22 zwierzęta", animals(22))
    }

    @Test
    fun fiveToTwentyOne_useManyForm() {
        assertEquals("5 zwierząt", animals(5))
        assertEquals("21 zwierząt", animals(21))
    }

    @Test
    fun twelveToFourteen_useManyForm() {
        assertEquals("12 zwierząt", animals(12))
        assertEquals("14 zwierząt", animals(14))
    }
}
