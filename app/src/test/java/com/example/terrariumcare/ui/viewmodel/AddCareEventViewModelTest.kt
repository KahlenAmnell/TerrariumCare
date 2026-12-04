package com.example.terrariumcare.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import com.example.terrariumcare.data.local.entities.AnimalEntity
import com.example.terrariumcare.data.local.entities.TerrariumEntity
import com.example.terrariumcare.data.local.enums.CareEventType
import com.example.terrariumcare.data.local.enums.LogParentType
import com.example.terrariumcare.data.repository.AnimalRepository
import com.example.terrariumcare.data.repository.LogRepository
import com.example.terrariumcare.data.repository.TerrariumRepository
import com.example.terrariumcare.domain.model.Appetite
import com.example.terrariumcare.testing.FakeAnimalDao
import com.example.terrariumcare.testing.FakeLogEntryDao
import com.example.terrariumcare.testing.FakeTerrariumDao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

@OptIn(ExperimentalCoroutinesApi::class)
class AddCareEventViewModelTest {

    private lateinit var logDao: FakeLogEntryDao
    private lateinit var animalDao: FakeAnimalDao
    private lateinit var terrariumDao: FakeTerrariumDao

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        logDao = FakeLogEntryDao()
        animalDao = FakeAnimalDao()
        terrariumDao = FakeTerrariumDao()
        animalDao.animals.value = listOf(
            AnimalEntity(
                id = 1L, terrariumId = 1L, name = "Fern", species = "Gekon", scientificName = "C. ciliatus",
                birthDate = "2023-03-01", sex = "FEMALE", currentWeight = 40.0, joinedDate = "2023-06-01"
            )
        )
        terrariumDao.terrariums.value = listOf(
            TerrariumEntity(id = 1L, name = "Leśna oaza", habitatType = "T", location = "L", width = 60, depth = 45, height = 90)
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(savedState: Map<String, Any> = emptyMap()): AddCareEventViewModel {
        val vm = AddCareEventViewModel(
            LogRepository(logDao, animalDao),
            AnimalRepository(animalDao, logDao),
            TerrariumRepository(terrariumDao),
            SavedStateHandle(savedState)
        )
        vm.animals.onEach { }.launchIn(CoroutineScope(Dispatchers.Main))
        vm.terrariums.onEach { }.launchIn(CoroutineScope(Dispatchers.Main))
        vm.reminderAt.onEach { }.launchIn(CoroutineScope(Dispatchers.Main))
        return vm
    }

    private fun AddCareEventViewModel.save(): Boolean {
        var succeeded = false
        saveEvent { succeeded = true }
        return succeeded
    }

    @Test
    fun defaults_areFeedingForAnimalAtCurrentMoment() {
        val vm = createViewModel()

        assertEquals(CareEventType.FEEDING, vm.eventType.value)
        assertEquals(LogParentType.ANIMAL, vm.target.value)
        assertEquals(LocalDate.now(), vm.date.value)
        assertNull(vm.selectedAnimalId.value)
    }

    @Test
    fun animalId_fromSavedState_isPreselected() {
        val vm = createViewModel(mapOf("animalId" to 1L))

        assertEquals(1L, vm.selectedAnimalId.value)
        assertEquals(LogParentType.ANIMAL, vm.target.value)
    }

    @Test
    fun terrariumId_fromSavedState_switchesTargetToTerrarium() {
        val vm = createViewModel(mapOf("terrariumId" to 1L))

        assertEquals(1L, vm.selectedTerrariumId.value)
        assertEquals(LogParentType.TERRARIUM, vm.target.value)
    }

    @Test
    fun eventType_fromSavedState_isUsed() {
        assertEquals(CareEventType.MISTING, createViewModel(mapOf("eventType" to "MISTING")).eventType.value)
    }

    @Test
    fun preselection_isNotAnUnsavedChange() {
        assertFalse(createViewModel(mapOf("animalId" to 1L)).hasUnsavedChanges())
    }

    @Test
    fun editingAField_isAnUnsavedChange() {
        val vm = createViewModel()

        vm.onNotesChange("Uwaga")

        assertTrue(vm.hasUnsavedChanges())
    }

    @Test
    fun selectingTypeThatNeedsAnimal_switchesTargetFromTerrarium() {
        val vm = createViewModel(mapOf("terrariumId" to 1L))

        vm.onEventTypeSelected(CareEventType.WEIGHT)

        assertEquals(LogParentType.ANIMAL, vm.target.value)
    }

    @Test
    fun targetNotAllowedForType_isIgnored() {
        val vm = createViewModel()
        vm.onEventTypeSelected(CareEventType.WEIGHT)

        vm.onTargetSelected(LogParentType.TERRARIUM)

        assertEquals(LogParentType.ANIMAL, vm.target.value)
    }

    @Test
    fun save_withoutTarget_setsErrorAndDoesNotSave() {
        val vm = createViewModel()

        assertFalse(vm.save())

        assertEquals("Wybierz zwierzę", vm.errors.value.target)
        assertTrue(logDao.logs.value.isEmpty())
    }

    @Test
    fun save_withoutTerrarium_asksForTerrarium() {
        val vm = createViewModel()
        vm.onEventTypeSelected(CareEventType.MISTING)
        vm.onTargetSelected(LogParentType.TERRARIUM)

        vm.save()

        assertEquals("Wybierz terrarium", vm.errors.value.target)
    }

    @Test
    fun save_feeding_storesFoodDetails() {
        val vm = createViewModel(mapOf("animalId" to 1L))
        vm.onFoodTypeChange(" Dieta dla gekonów ")
        vm.onAmountChange("2,5")
        vm.onAppetiteChange(Appetite.ATE_WELL)
        vm.onNotesChange("  Aktywny ")

        assertTrue(vm.save())

        val saved = logDao.logs.value.single()
        assertEquals("ANIMAL", saved.parentType)
        assertEquals(1L, saved.parentId)
        assertEquals("FEEDING", saved.eventType)
        assertEquals("Dieta dla gekonów", saved.foodType)
        assertEquals(2.5, saved.amountOffered!!, 0.0)
        assertEquals("Zjadło chętnie", saved.appetite)
        assertEquals("Aktywny", saved.notes)
        assertEquals(LocalDate.now().toString(), saved.date)
    }

    @Test
    fun save_nonFeeding_ignoresFoodFields() {
        val vm = createViewModel(mapOf("animalId" to 1L))
        vm.onFoodTypeChange("Dieta")
        vm.onAmountChange("2")
        vm.onEventTypeSelected(CareEventType.SHEDDING)

        vm.save()

        val saved = logDao.logs.value.single()
        assertNull(saved.foodType)
        assertNull(saved.amountOffered)
        assertNull(saved.appetite)
    }

    @Test
    fun save_weight_requiresPositiveValue() {
        val vm = createViewModel(mapOf("animalId" to 1L))
        vm.onEventTypeSelected(CareEventType.WEIGHT)

        assertFalse(vm.save())
        assertEquals("Podaj wagę większą od zera", vm.errors.value.weight)

        vm.onWeightChange("0")
        assertFalse(vm.save())
    }

    @Test
    fun save_weight_storesWeightAndUpdatesAnimal() {
        val vm = createViewModel(mapOf("animalId" to 1L))
        vm.onEventTypeSelected(CareEventType.WEIGHT)
        vm.onWeightChange("44,5")

        assertTrue(vm.save())

        assertEquals(44.5, logDao.logs.value.single().measuredWeight!!, 0.0)
        assertEquals(44.5, animalDao.animals.value.single().currentWeight, 0.0)
    }

    @Test
    fun save_forTerrarium_storesTerrariumParent() {
        val vm = createViewModel(mapOf("terrariumId" to 1L))
        vm.onEventTypeSelected(CareEventType.MISTING)

        assertTrue(vm.save())

        val saved = logDao.logs.value.single()
        assertEquals("TERRARIUM", saved.parentType)
        assertEquals("MISTING", saved.eventType)
    }

    @Test
    fun save_invalidAmount_setsError() {
        val vm = createViewModel(mapOf("animalId" to 1L))
        vm.onAmountChange("abc")

        assertFalse(vm.save())

        assertEquals("Ilość musi być dodatnią liczbą", vm.errors.value.amount)
    }

    @Test
    fun save_futureMoment_isRejected() {
        val vm = createViewModel(mapOf("animalId" to 1L))
        vm.onDateChange(LocalDate.now().plusDays(1))

        assertFalse(vm.save())

        assertEquals("Termin zdarzenia nie może być z przyszłości", vm.errors.value.date)
    }

    @Test
    fun fixingAField_clearsItsError() {
        val vm = createViewModel(mapOf("animalId" to 1L))
        vm.onEventTypeSelected(CareEventType.WEIGHT)
        vm.save()

        vm.onWeightChange("40")

        assertNull(vm.errors.value.weight)
    }

    @Test
    fun reminder_isDateOfEventPlusIntervalOfType() {
        val vm = createViewModel()
        vm.onDateChange(LocalDate.of(2026, 10, 31))
        vm.onTimeChange(LocalTime.of(19, 0))

        assertEquals(LocalDateTime.of(2026, 11, 2, 19, 0), vm.reminderAt.value)

        vm.onEventTypeSelected(CareEventType.SHEDDING)
        assertNull(vm.reminderAt.value)
    }

    @Test
    fun save_withReminder_storesReminderDate() {
        val vm = createViewModel(mapOf("animalId" to 1L))
        vm.onReminderChange(true)

        vm.save()

        val saved = logDao.logs.value.single()
        assertTrue(saved.reminderEnabled)
        assertEquals(vm.reminderAt.value.toString(), saved.reminderDate)
    }

    @Test
    fun save_withoutReminder_storesNoReminderDate() {
        val vm = createViewModel(mapOf("animalId" to 1L))

        vm.save()

        val saved = logDao.logs.value.single()
        assertFalse(saved.reminderEnabled)
        assertNull(saved.reminderDate)
    }

    @Test
    fun save_reminderForTypeWithoutInterval_isNotStored() {
        val vm = createViewModel(mapOf("animalId" to 1L))
        vm.onEventTypeSelected(CareEventType.HEALTH)
        vm.onReminderChange(true)

        vm.save()

        assertFalse(logDao.logs.value.single().reminderEnabled)
    }
}
