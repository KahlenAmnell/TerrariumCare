package com.example.terrariumcare.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import com.example.terrariumcare.data.local.entities.AnimalEntity
import com.example.terrariumcare.data.local.entities.TerrariumEntity
import com.example.terrariumcare.data.remote.api.SpeciesApi
import com.example.terrariumcare.data.remote.dto.SpeciesDto
import com.example.terrariumcare.data.repository.AnimalRepository
import com.example.terrariumcare.data.repository.SpeciesRepository
import com.example.terrariumcare.data.repository.TerrariumRepository
import com.example.terrariumcare.domain.compatibility.CompatibilityIssueType
import com.example.terrariumcare.domain.model.AnimalSex
import com.example.terrariumcare.domain.model.Species
import com.example.terrariumcare.testing.FakeAnimalDao
import com.example.terrariumcare.testing.FakeImageStorageManager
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
import java.io.IOException
import java.time.LocalDate
import java.time.YearMonth

@OptIn(ExperimentalCoroutinesApi::class)
class AddAnimalViewModelTest {

    private class FakeSpeciesApi : SpeciesApi {
        var fail = false
        override suspend fun getSpecies(): List<SpeciesDto> {
            if (fail) throw IOException("brak sieci")
            return listOf(
                SpeciesDto(
                    id = 2, name = "Crested Gecko", namePl = "Gekon orzęsiony",
                    scientificName = "Correlophus ciliatus", sourceUrl = "",
                    minEnclosureSize = "45x45x90 cm (pionowe)",
                    baskingTempC = 26.0, warmSideTempC = 24.0, coolSideTempC = 21.0, nightTempC = 18.0,
                    humidityMinPercent = 60, humidityMaxPercent = 80,
                    fergusonZoneUvb = "", dietType = "", description = ""
                )
            )
        }
    }

    private lateinit var speciesApi: FakeSpeciesApi
    private lateinit var animalDao: FakeAnimalDao
    private lateinit var terrariumDao: FakeTerrariumDao
    private lateinit var imageManager: FakeImageStorageManager

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        speciesApi = FakeSpeciesApi()
        animalDao = FakeAnimalDao()
        terrariumDao = FakeTerrariumDao()
        imageManager = FakeImageStorageManager()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(savedState: Map<String, Any> = emptyMap()): AddAnimalViewModel {
        val vm = AddAnimalViewModel(
            AnimalRepository(animalDao, FakeLogEntryDao()),
            SpeciesRepository(speciesApi),
            TerrariumRepository(terrariumDao),
            imageManager,
            SavedStateHandle(savedState)
        )
        vm.terrariums.onEach { }.launchIn(CoroutineScope(Dispatchers.Main))
        vm.compatibilityIssues.onEach { }.launchIn(CoroutineScope(Dispatchers.Main))
        return vm
    }

    private fun terrarium(
        id: Long = 1L,
        width: Int = 45,
        depth: Int = 45,
        height: Int = 90,
        tempMax: Double? = 25.0
    ) = TerrariumEntity(
        id = id, name = "Rainforest retreat", habitatType = "Tropikalne", location = "Pracownia",
        width = width, depth = depth, height = height,
        targetTempMin = 20.0, targetTempMax = tempMax, targetHumidityMin = 65, targetHumidityMax = 75
    )

    private fun AddAnimalViewModel.loadedSpecies(): Species =
        (speciesState.value as SpeciesLoadState.Loaded).species.single()

    private fun AddAnimalViewModel.fillValidForm() {
        terrariumDao.terrariums.value = listOf(terrarium())
        onNameChange("Olive")
        onSpeciesSelected(loadedSpecies())
        onTerrariumSelected(1L)
    }

    @Test
    fun init_loadsSpecies() {
        val vm = createViewModel()

        assertEquals("Gekon orzęsiony", vm.loadedSpecies().name)
    }

    @Test
    fun speciesLoadFailure_setsErrorState_andRetryRecovers() {
        speciesApi.fail = true
        val vm = createViewModel()
        assertEquals(SpeciesLoadState.Error, vm.speciesState.value)

        speciesApi.fail = false
        vm.loadSpecies()

        assertTrue(vm.speciesState.value is SpeciesLoadState.Loaded)
    }

    @Test
    fun selectingSpecies_autofillsClimateRequirements() {
        val vm = createViewModel()

        vm.onSpeciesSelected(vm.loadedSpecies())

        assertEquals("26", vm.baskingTemp.value)
        assertEquals("24", vm.warmSideTemp.value)
        assertEquals("21", vm.coolSideTemp.value)
        assertEquals("18", vm.nightTemp.value)
        assertEquals("60", vm.minHumidity.value)
        assertEquals("80", vm.maxHumidity.value)
        assertFalse(vm.isCustomSpecies.value)
    }

    @Test
    fun selectingCustomSpecies_clearsAutofilledValues() {
        val vm = createViewModel()
        vm.onSpeciesSelected(vm.loadedSpecies())

        vm.onCustomSpeciesSelected()

        assertTrue(vm.isCustomSpecies.value)
        assertNull(vm.selectedSpecies.value)
        assertEquals("", vm.baskingTemp.value)
        assertEquals("", vm.maxHumidity.value)
    }

    @Test
    fun save_withoutRequiredFields_setsErrorsAndSavesNothing() {
        val vm = createViewModel()
        var succeeded = false

        vm.saveAnimal { succeeded = true }

        val errors = vm.errors.value
        assertEquals("Podaj imię zwierzęcia", errors.name)
        assertEquals("Wybierz gatunek", errors.species)
        assertEquals("Wybierz terrarium", errors.terrarium)
        assertFalse(succeeded)
        assertTrue(animalDao.animals.value.isEmpty())
    }

    @Test
    fun save_withSpecies_storesAnimalWithSpeciesData() {
        val vm = createViewModel()
        vm.fillValidForm()
        vm.onNameChange("  Olive ")
        vm.onBirthMonthChange(YearMonth.of(2025, 5))
        vm.onSexChange(AnimalSex.FEMALE)
        vm.onWeightChange("18,5")
        vm.onJoinedDateChange(LocalDate.of(2026, 10, 31))
        vm.onNotesChange("  Spokojna ")
        var succeeded = false

        vm.saveAnimal { succeeded = true }

        assertTrue(succeeded)
        val saved = animalDao.animals.value.single()
        assertEquals("Olive", saved.name)
        assertEquals("Gekon orzęsiony", saved.species)
        assertEquals("Correlophus ciliatus", saved.scientificName)
        assertEquals(1L, saved.terrariumId)
        assertEquals("2025-05-01", saved.birthDate)
        assertEquals("FEMALE", saved.sex)
        assertEquals(18.5, saved.currentWeight, 0.0)
        assertEquals("2026-10-31", saved.joinedDate)
        assertEquals("Spokojna", saved.notes)
        assertEquals(26.0, saved.baskingTemp!!, 0.0)
        assertEquals(18.0, saved.nightTemp!!, 0.0)
        assertEquals(60, saved.minHumidity)
        assertEquals(80, saved.maxHumidity)
    }

    @Test
    fun save_optionalFieldsLeftBlank_useDefaults() {
        val vm = createViewModel()
        vm.fillValidForm()

        vm.saveAnimal {}

        val saved = animalDao.animals.value.single()
        assertEquals("", saved.birthDate)
        assertEquals("UNKNOWN", saved.sex)
        assertEquals(0.0, saved.currentWeight, 0.0)
        assertNull(saved.notes)
        assertNull(saved.photoUri)
    }

    @Test
    fun save_customSpeciesWithoutClimate_isAllowed() {
        terrariumDao.terrariums.value = listOf(terrarium())
        val vm = createViewModel()
        vm.onNameChange("Rex")
        vm.onCustomSpeciesSelected()
        vm.onCustomSpeciesNameChange(" Gekon liściogoniasty ")
        vm.onTerrariumSelected(1L)

        vm.saveAnimal {}

        val saved = animalDao.animals.value.single()
        assertEquals("Gekon liściogoniasty", saved.species)
        assertEquals("", saved.scientificName)
        assertNull(saved.baskingTemp)
        assertNull(saved.minHumidity)
        assertNull(saved.maxHumidity)
    }

    @Test
    fun save_customSpeciesWithoutName_isRejected() {
        terrariumDao.terrariums.value = listOf(terrarium())
        val vm = createViewModel()
        vm.onNameChange("Rex")
        vm.onCustomSpeciesSelected()
        vm.onTerrariumSelected(1L)

        vm.saveAnimal {}

        assertEquals("Podaj nazwę gatunku", vm.errors.value.species)
        assertTrue(animalDao.animals.value.isEmpty())
    }

    @Test
    fun save_customSpeciesWithEnteredClimate_storesIt() {
        terrariumDao.terrariums.value = listOf(terrarium())
        val vm = createViewModel()
        vm.onNameChange("Rex")
        vm.onCustomSpeciesSelected()
        vm.onCustomSpeciesNameChange("Gekon")
        vm.onTerrariumSelected(1L)
        vm.onNightTempChange("19,5")
        vm.onMinHumidityChange("50")

        vm.saveAnimal {}

        val saved = animalDao.animals.value.single()
        assertEquals(19.5, saved.nightTemp!!, 0.0)
        assertEquals(50, saved.minHumidity)
        assertNull(saved.maxHumidity)
    }

    @Test
    fun incompatibleTerrarium_showsWarnings_butAnimalCanStillBeSaved() {
        val vm = createViewModel()
        terrariumDao.terrariums.value = listOf(terrarium(width = 60, depth = 45, height = 60, tempMax = 30.0))
        vm.onNameChange("Olive")
        vm.onSpeciesSelected(vm.loadedSpecies())
        vm.onTerrariumSelected(1L)

        assertEquals(
            listOf(CompatibilityIssueType.SIZE, CompatibilityIssueType.TEMPERATURE),
            vm.compatibilityIssues.value.map { it.type }
        )

        vm.saveAnimal {}

        assertEquals(1, animalDao.animals.value.size)
    }

    @Test
    fun compatibleTerrarium_hasNoWarnings() {
        val vm = createViewModel()
        vm.fillValidForm()

        assertTrue(vm.compatibilityIssues.value.isEmpty())
    }

    @Test
    fun editingClimateValues_updatesWarnings() {
        val vm = createViewModel()
        vm.fillValidForm()

        vm.onBaskingTempChange("22")
        assertTrue(vm.compatibilityIssues.value.any { it.type == CompatibilityIssueType.TEMPERATURE })

        vm.onBaskingTempChange("26")
        assertTrue(vm.compatibilityIssues.value.isEmpty())
    }

    @Test
    fun terrariumId_fromSavedState_isPreselected() {
        val vm = createViewModel(mapOf("terrariumId" to 3L))

        assertEquals(3L, vm.selectedTerrariumId.value)
    }

    @Test
    fun invalidWeight_blocksSave() {
        val vm = createViewModel()
        vm.fillValidForm()
        vm.onWeightChange("abc")

        vm.saveAnimal {}

        assertEquals("Waga musi być dodatnią liczbą", vm.errors.value.weight)
        assertTrue(animalDao.animals.value.isEmpty())
    }

    @Test
    fun invalidHumidityRange_blocksSave() {
        val vm = createViewModel()
        vm.fillValidForm()
        vm.onMinHumidityChange("80")
        vm.onMaxHumidityChange("60")

        vm.saveAnimal {}

        assertEquals("Wilgotność minimalna nie może być większa od maksymalnej", vm.errors.value.humidity)
        assertTrue(animalDao.animals.value.isEmpty())
    }

    @Test
    fun nonNumericTemperature_blocksSave() {
        val vm = createViewModel()
        vm.fillValidForm()
        vm.onWarmSideTempChange("gorąco")

        vm.saveAnimal {}

        assertEquals("Temperatura musi być liczbą", vm.errors.value.temperature)
        assertTrue(animalDao.animals.value.isEmpty())
    }

    @Test
    fun futureBirthMonth_blocksSave() {
        val vm = createViewModel()
        vm.fillValidForm()
        vm.onBirthMonthChange(YearMonth.now().plusMonths(1))

        vm.saveAnimal {}

        assertEquals("Data urodzenia nie może być z przyszłości", vm.errors.value.birthDate)
        assertTrue(animalDao.animals.value.isEmpty())
    }

    @Test
    fun onlyTerrarium_isSelectedAutomatically() {
        val vm = createViewModel()

        terrariumDao.terrariums.value = listOf(terrarium(id = 4))

        assertEquals(4L, vm.selectedTerrariumId.value)
        assertFalse(vm.hasUnsavedChanges())
    }

    @Test
    fun severalTerrariums_areNotSelectedAutomatically() {
        val vm = createViewModel()

        terrariumDao.terrariums.value = listOf(terrarium(id = 1), terrarium(id = 2))

        assertNull(vm.selectedTerrariumId.value)
    }

    @Test
    fun autoSelection_doesNotOverridePreselectedTerrarium() {
        val vm = createViewModel(mapOf("terrariumId" to 9L))

        terrariumDao.terrariums.value = listOf(terrarium(id = 4))

        assertEquals(9L, vm.selectedTerrariumId.value)
    }

    private fun storedAnimal(
        species: String = "Gekon orzęsiony",
        terrariumId: Long? = 1L,
        photo: String? = null
    ) = AnimalEntity(
        id = 5L, terrariumId = terrariumId, name = "Fern", species = species,
        scientificName = "Correlophus ciliatus", birthDate = "2023-03-01", sex = "FEMALE",
        currentWeight = 42.0, joinedDate = "2023-06-01", notes = "Spokojna", photoUri = photo,
        baskingTemp = 27.0, warmSideTemp = 24.0, coolSideTemp = 21.0, nightTemp = 18.0,
        minHumidity = 60, maxHumidity = 80
    )

    private fun editViewModel(animal: AnimalEntity = storedAnimal()): AddAnimalViewModel {
        animalDao.animals.value = listOf(animal)
        terrariumDao.terrariums.value = listOf(terrarium(), terrarium(id = 2L))
        return createViewModel(mapOf("animalId" to animal.id))
    }

    @Test
    fun editMode_loadsAnimalIntoForm() {
        val vm = editViewModel()

        assertTrue(vm.isEditMode)
        assertEquals("Fern", vm.name.value)
        assertEquals(YearMonth.of(2023, 3), vm.birthMonth.value)
        assertEquals(AnimalSex.FEMALE, vm.sex.value)
        assertEquals("42", vm.weight.value)
        assertEquals(LocalDate.of(2023, 6, 1), vm.joinedDate.value)
        assertEquals("Spokojna", vm.notes.value)
        assertEquals("27", vm.baskingTemp.value)
        assertEquals("60", vm.minHumidity.value)
        assertEquals(1L, vm.selectedTerrariumId.value)
    }

    @Test
    fun editMode_matchesKnownSpeciesWithoutOverwritingClimate() {
        val vm = editViewModel()

        assertEquals("Gekon orzęsiony", vm.selectedSpecies.value?.name)
        assertFalse(vm.isCustomSpecies.value)
        assertEquals("27", vm.baskingTemp.value)
    }

    @Test
    fun editMode_unknownSpeciesBecomesCustomSpecies() {
        val vm = editViewModel(storedAnimal(species = "Gekon liściogoniasty"))

        assertTrue(vm.isCustomSpecies.value)
        assertEquals("Gekon liściogoniasty", vm.customSpeciesName.value)
    }

    @Test
    fun editMode_loadedFormHasNoUnsavedChanges() {
        assertFalse(editViewModel().hasUnsavedChanges())
    }

    @Test
    fun editMode_changingNameCountsAsUnsavedChange() {
        val vm = editViewModel()

        vm.onNameChange("Moss")

        assertTrue(vm.hasUnsavedChanges())
    }

    @Test
    fun editMode_save_updatesExistingAnimalInsteadOfAddingNew() {
        val vm = editViewModel()
        vm.onNameChange("Moss")
        vm.onTerrariumSelected(2L)
        var succeeded = false

        vm.saveAnimal { succeeded = true }

        assertTrue(succeeded)
        val saved = animalDao.animals.value.single()
        assertEquals(5L, saved.id)
        assertEquals("Moss", saved.name)
        assertEquals(2L, saved.terrariumId)
        assertEquals("2023-03-01", saved.birthDate)
        assertEquals(27.0, saved.baskingTemp!!, 0.0)
    }

    @Test
    fun editMode_animalWithoutTerrarium_canBeSavedWithoutChoosingOne() {
        val vm = editViewModel(storedAnimal(terrariumId = null))
        vm.onNameChange("Moss")
        var succeeded = false

        vm.saveAnimal { succeeded = true }

        assertTrue(succeeded)
        assertNull(animalDao.animals.value.single().terrariumId)
    }

    @Test
    fun editMode_doesNotAutoSelectOnlyTerrarium() {
        animalDao.animals.value = listOf(storedAnimal(terrariumId = null))
        terrariumDao.terrariums.value = listOf(terrarium())

        val vm = createViewModel(mapOf("animalId" to 5L))

        assertNull(vm.selectedTerrariumId.value)
    }

    @Test
    fun editMode_unchangedPhotoIsKeptWithoutCopying() {
        val vm = editViewModel(storedAnimal(photo = "/files/images/a.jpg"))
        vm.onNameChange("Moss")

        vm.saveAnimal {}

        assertEquals("/files/images/a.jpg", animalDao.animals.value.single().photoUri)
        assertTrue(imageManager.saved.isEmpty())
        assertTrue(imageManager.deleted.isEmpty())
    }

    @Test
    fun editMode_replacedPhotoIsStoredAndOldCopyDeleted() {
        val vm = editViewModel(storedAnimal(photo = "/files/images/a.jpg"))

        vm.onPhotoUriChange("content://new")
        vm.saveAnimal {}

        assertEquals("internal/content://new", animalDao.animals.value.single().photoUri)
        assertEquals(listOf<String?>("/files/images/a.jpg"), imageManager.deleted)
    }

    @Test
    fun addMode_isNotEditMode() {
        assertFalse(createViewModel().isEditMode)
    }

    @Test
    fun hasUnsavedChanges_isFalseForUntouchedForm() {
        assertFalse(createViewModel().hasUnsavedChanges())
    }

    @Test
    fun hasUnsavedChanges_isFalseWhenOnlyTerrariumIsPreselected() {
        assertFalse(createViewModel(mapOf("terrariumId" to 3L)).hasUnsavedChanges())
    }

    @Test
    fun hasUnsavedChanges_isTrueAfterEditingAField() {
        val vm = createViewModel()

        vm.onNameChange("Olive")

        assertTrue(vm.hasUnsavedChanges())
    }

    @Test
    fun hasUnsavedChanges_isTrueAfterSelectingSpecies() {
        val vm = createViewModel()

        vm.onSpeciesSelected(vm.loadedSpecies())

        assertTrue(vm.hasUnsavedChanges())
    }

    @Test
    fun hasUnsavedChanges_isFalseAfterChangeIsReverted() {
        val vm = createViewModel()

        vm.onNameChange("Olive")
        vm.onNameChange("")

        assertFalse(vm.hasUnsavedChanges())
    }

    @Test
    fun errorsClear_whenFieldIsFixed() {
        val vm = createViewModel()
        vm.saveAnimal {}
        assertEquals("Podaj imię zwierzęcia", vm.errors.value.name)

        vm.onNameChange("Olive")

        assertNull(vm.errors.value.name)
    }

    @Test
    fun save_copiesPhotoToInternalStorage() {
        val vm = createViewModel()
        vm.fillValidForm()
        vm.onPhotoUriChange("content://picked/photo")

        vm.saveAnimal {}

        assertEquals(listOf("content://picked/photo"), imageManager.saved)
        assertEquals("internal/content://picked/photo", animalDao.animals.value.single().photoUri)
    }
}
