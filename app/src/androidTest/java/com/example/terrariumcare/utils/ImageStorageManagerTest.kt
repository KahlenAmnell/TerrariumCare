package com.example.terrariumcare.utils

import android.content.Context
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class ImageStorageManagerTest {

    private lateinit var context: Context
    private lateinit var imageStorageManager: ImageStorageManager

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        imageStorageManager = ImageStorageManagerImpl(context)
    }

    @Test
    fun saveImageToInternalStorage_returnsNullForBlankUri() {
        val result = imageStorageManager.saveImageToInternalStorage("")
        assertNull(result)
    }

    @Test
    fun deleteImageFromInternalStorage_returnsFalseForNullOrBlankPath() {
        assertFalse(imageStorageManager.deleteImageFromInternalStorage(null))
        assertFalse(imageStorageManager.deleteImageFromInternalStorage(""))
    }

    @Test
    fun deleteImageFromInternalStorage_returnsFalseForNonExistentFile() {
        val nonExistentPath = File(context.filesDir, "non_existent_file.jpg").absolutePath
        val result = imageStorageManager.deleteImageFromInternalStorage(nonExistentPath)
        assertFalse(result)
    }

    @Test
    fun saveImageToInternalStorage_copiesFileIntoImagesDir() {
        val source = File(context.cacheDir, "source_${System.nanoTime()}.jpg").apply { writeBytes(byteArrayOf(1, 2, 3)) }

        val savedPath = imageStorageManager.saveImageToInternalStorage(Uri.fromFile(source).toString())

        assertNotNull(savedPath)
        val saved = File(savedPath!!)
        assertTrue(saved.exists())
        assertEquals(File(context.filesDir, "images").canonicalFile, saved.canonicalFile.parentFile)
        assertArrayEquals(byteArrayOf(1, 2, 3), saved.readBytes())
        assertTrue(source.exists())
        saved.delete()
        source.delete()
    }

    @Test
    fun deleteImageFromInternalStorage_deletesOwnCopy() {
        val dir = File(context.filesDir, "images").apply { mkdirs() }
        val file = File(dir, "own_${System.nanoTime()}.jpg").apply { writeBytes(byteArrayOf(1)) }

        assertTrue(imageStorageManager.deleteImageFromInternalStorage(file.absolutePath))
        assertFalse(file.exists())
    }

    @Test
    fun deleteImageFromInternalStorage_neverDeletesFilesOutsideImagesDir() {
        val foreign = File(context.cacheDir, "foreign_${System.nanoTime()}.jpg").apply { writeBytes(byteArrayOf(1)) }

        assertFalse(imageStorageManager.deleteImageFromInternalStorage(foreign.absolutePath))
        assertTrue(foreign.exists())
        foreign.delete()
    }
}
