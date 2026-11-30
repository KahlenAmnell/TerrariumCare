package com.example.terrariumcare.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import com.example.terrariumcare.data.local.entities.TerrariumEntity
import com.example.terrariumcare.data.repository.TerrariumRepository
import com.example.terrariumcare.testing.FakeImageStorageManager
import com.example.terrariumcare.testing.FakeTerrariumDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AddTerrariumViewModelTest {

    private lateinit var dao: FakeTerrariumDao
    private lateinit var images: FakeImageStorageManager
    private lateinit var repository: TerrariumRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        dao = FakeTerrariumDao()
        images = FakeImageStorageManager()
        repository = TerrariumRepository(dao)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun addViewModel() = AddTerrariumViewModel(repository, images, SavedStateHandle())

    private fun editViewModel(id: Long) =
        AddTerrariumViewModel(repository, images, SavedStateHandle(mapOf("terrariumId" to id)))

    private suspend fun seed(photo: String? = null): Long = repository.insertTerrarium(
        TerrariumEntity(
            name = "Stare", habitatType = "Pustynne", location = "Salon",
            width = 60, depth = 45, height = 90, photoUri = photo,
            targetTempMin = 22.0, targetTempMax = 26.0,
            targetHumidityMin = 65, targetHumidityMax = 80
        )
    )

    @Test
    fun saveTerrarium_withBlankName_setsErrorAndDoesNotSave() {
        var successCalled = false
        val vm = addViewModel()

        vm.saveTerrarium { successCalled = true }

        assertTrue(vm.isError.value)
        assertFalse(successCalled)
    }

    @Test
    fun saveTerrarium_withValidName_insertsAndTriggersSuccess() = runBlocking {
        var successCalled = false
        val vm = addViewModel()
        vm.onNameChange("Tropikalne 60x45")
        vm.onWidthChange("60")

        vm.saveTerrarium { successCalled = true }

        assertTrue(successCalled)
        val list = repository.allTerrariums.first()
        assertEquals(1, list.size)
        assertEquals("Tropikalne 60x45", list[0].name)
        assertEquals(60, list[0].width)
    }

    @Test
    fun onNameChange_clearsErrorWhenValidTextEntered() {
        val vm = addViewModel()
        vm.saveTerrarium {}
        assertTrue(vm.isError.value)

        vm.onNameChange("Nowe terrarium")

        assertFalse(vm.isError.value)
    }

    @Test
    fun hasUnsavedChanges_isFalseInitiallyAndTrueAfterEdit() {
        val vm = addViewModel()
        assertFalse(vm.hasUnsavedChanges())

        vm.onLocationChange("Gabinet")

        assertTrue(vm.hasUnsavedChanges())
    }

    @Test
    fun resetForm_clearsFieldsAndUnsavedChanges() {
        val vm = addViewModel()
        vm.onNameChange("Test")
        vm.onPhotoUriChange("content://photo/1")
        vm.onHabitatTypeChange("Pustynne")

        vm.resetForm()

        assertEquals("", vm.name.value)
        assertEquals("Tropikalne", vm.habitatType.value)
        assertNull(vm.photoUri.value)
        assertFalse(vm.hasUnsavedChanges())
    }

    @Test
    fun saveTerrarium_inAddMode_resetsFormAfterSave() {
        val vm = addViewModel()
        vm.onNameChange("Test")

        vm.saveTerrarium {}

        assertEquals("", vm.name.value)
        assertFalse(vm.hasUnsavedChanges())
    }

    @Test
    fun editMode_loadsExistingTerrarium() = runBlocking {
        val id = seed(photo = "/files/images/a.jpg")

        val vm = editViewModel(id)

        assertTrue(vm.isEditMode)
        assertEquals("Stare", vm.name.value)
        assertEquals("Pustynne", vm.habitatType.value)
        assertEquals("60", vm.width.value)
        assertEquals("22", vm.targetTempMin.value)
        assertEquals("80", vm.targetHumidityMax.value)
        assertEquals("/files/images/a.jpg", vm.photoUri.value)
        assertFalse(vm.hasUnsavedChanges())
    }

    @Test
    fun editMode_saveUpdatesExistingRowInsteadOfInserting() = runBlocking {
        val id = seed()
        val vm = editViewModel(id)
        vm.onNameChange("Nowe")

        vm.saveTerrarium {}

        val list = repository.allTerrariums.first()
        assertEquals(1, list.size)
        assertEquals(id, list[0].id)
        assertEquals("Nowe", list[0].name)
    }

    @Test
    fun editMode_unchangedPhoto_isNotCopiedAgainNorDeleted() = runBlocking {
        val id = seed(photo = "/files/images/a.jpg")
        val vm = editViewModel(id)
        vm.onNameChange("Nowe")

        vm.saveTerrarium {}

        assertTrue(images.saved.isEmpty())
        assertTrue(images.deleted.isEmpty())
        assertEquals("/files/images/a.jpg", repository.getTerrariumById(id)?.photoUri)
    }

    @Test
    fun editMode_changedPhoto_copiesNewAndDeletesOldInternalCopy() = runBlocking {
        val id = seed(photo = "/files/images/a.jpg")
        val vm = editViewModel(id)
        vm.onPhotoUriChange("content://media/42")

        vm.saveTerrarium {}

        assertEquals(listOf("content://media/42"), images.saved)
        assertEquals(listOf<String?>("/files/images/a.jpg"), images.deleted)
        assertEquals("internal/content://media/42", repository.getTerrariumById(id)?.photoUri)
    }

    @Test
    fun saveTerrarium_withTempMinGreaterThanMax_setsTemperatureErrorAndDoesNotSave() = runBlocking {
        var successCalled = false
        val vm = addViewModel()
        vm.onNameChange("Test")
        vm.onTargetTempMinChange("30")
        vm.onTargetTempMaxChange("20")

        vm.saveTerrarium { successCalled = true }

        assertFalse(successCalled)
        assertNotNull(vm.temperatureError.value)
        assertTrue(repository.allTerrariums.first().isEmpty())
    }

    @Test
    fun saveTerrarium_withHumidityAbove100_setsHumidityError() {
        val vm = addViewModel()
        vm.onNameChange("Test")
        vm.onTargetHumidityMaxChange("120")

        vm.saveTerrarium {}

        assertNotNull(vm.humidityError.value)
    }

    @Test
    fun saveTerrarium_withHumidityMinGreaterThanMax_setsHumidityError() {
        val vm = addViewModel()
        vm.onNameChange("Test")
        vm.onTargetHumidityMinChange("80")
        vm.onTargetHumidityMaxChange("60")

        vm.saveTerrarium {}

        assertNotNull(vm.humidityError.value)
    }

    @Test
    fun saveTerrarium_withZeroOrNonNumericDimension_setsDimensionsError() {
        val vm = addViewModel()
        vm.onNameChange("Test")
        vm.onWidthChange("0")

        vm.saveTerrarium {}
        assertNotNull(vm.dimensionsError.value)

        vm.onWidthChange("abc")
        vm.saveTerrarium {}
        assertNotNull(vm.dimensionsError.value)
    }

    @Test
    fun saveTerrarium_withEmptyOptionalFields_isValid() = runBlocking {
        var successCalled = false
        val vm = addViewModel()
        vm.onNameChange("Tylko nazwa")

        vm.saveTerrarium { successCalled = true }

        assertTrue(successCalled)
        assertNull(vm.dimensionsError.value)
        assertNull(vm.temperatureError.value)
        assertNull(vm.humidityError.value)
    }

    @Test
    fun editingField_clearsItsError() {
        val vm = addViewModel()
        vm.onNameChange("Test")
        vm.onTargetTempMinChange("30")
        vm.onTargetTempMaxChange("20")
        vm.saveTerrarium {}
        assertNotNull(vm.temperatureError.value)

        vm.onTargetTempMaxChange("35")

        assertNull(vm.temperatureError.value)
    }
}
