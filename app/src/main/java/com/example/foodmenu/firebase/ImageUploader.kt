package com.example.foodmenu.firebase

import android.content.Context
import android.net.Uri
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object ImageUploader {
    private const val TAG = "ImageUploader"

    /**
     * Save image to local storage and return the filename
     * This works like SmartNote - store images locally, only filename in database
     */
    suspend fun uploadImage(context: Context, imageUri: Uri, foodId: String): String? {
        return withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "Starting upload for foodId: $foodId from URI: $imageUri")
                
                // Generate unique filename
                val fileName = "food_${foodId}_${System.currentTimeMillis()}.jpg"
                
                // Save to local storage
                val saved = LocalImageStorage.saveImage(context, imageUri, fileName)
                
                if (saved != null) {
                    Log.d(TAG, "Image saved successfully: $saved")
                    saved  // Return filename
                } else {
                    Log.e(TAG, "Failed to save image")
                    null
                }
            } catch (e: Exception) {
                Log.e(TAG, "Upload failed: ${e.message}", e)
                e.printStackTrace()
                null
            }
        }
    }

    /**
     * Delete image file from local storage
     */
    suspend fun deleteImage(context: Context, imageName: String) {
        if (imageName.isEmpty()) return
        
        withContext(Dispatchers.IO) {
            try {
                val deleted = LocalImageStorage.deleteImage(context, imageName)
                Log.d(TAG, "Image deletion result: $deleted for $imageName")
            } catch (e: Exception) {
                Log.e(TAG, "Delete failed: ${e.message}", e)
            }
        }
    }
}
