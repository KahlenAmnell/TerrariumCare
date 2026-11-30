package com.example.terrariumcare.utils

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.MediaStore

/**
 * Tworzy pusty wpis w galerii użytkownika (Pictures/TerrariumCare), do którego aparat
 * zapisze zdjęcie. Zdjęcie zostaje w galerii - aplikacja nigdy go stamtąd nie usuwa.
 */
fun createGalleryImageUri(context: Context): Uri? {
    val values = ContentValues().apply {
        put(MediaStore.Images.Media.DISPLAY_NAME, "terrarium_${System.currentTimeMillis()}.jpg")
        put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/TerrariumCare")
        }
    }
    return try {
        context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

/** Usuwa pusty wpis utworzony przez [createGalleryImageUri], gdy zdjęcie nie powstało. */
fun deleteEmptyGalleryEntry(context: Context, uri: Uri) {
    try {
        context.contentResolver.delete(uri, null, null)
    } catch (e: Exception) {
        e.printStackTrace()
    }
}
