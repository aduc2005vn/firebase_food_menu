package com.example.foodmenu.firebase

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object LocalImageStorage {
    private const val TAG = "LocalImageStorage"
    private const val IMAGES_DIR = "food_images"
    private const val MAX_WIDTH = 600
    private const val MAX_HEIGHT = 600
    private const val QUALITY = 70

    private fun getImagesDir(context: Context): File {
        val dir = File(context.filesDir, IMAGES_DIR)
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }

    suspend fun saveImage(context: Context, imageUri: Uri, imageName: String): String? {
        return withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "Saving image: $imageName")
                
                // Decode and compress
                val inputStream = context.contentResolver.openInputStream(imageUri)
                    ?: return@withContext null
                
                val bitmap = BitmapFactory.decodeStream(inputStream)
                inputStream.close()
                
                if (bitmap == null) {
                    Log.e(TAG, "Failed to decode bitmap")
                    return@withContext null
                }
                
                // Resize
                val resizedBitmap = resizeBitmap(bitmap)
                
                // Save to internal storage
                val imagesDir = getImagesDir(context)
                val imageFile = File(imagesDir, imageName)
                
                val fos = FileOutputStream(imageFile)
                resizedBitmap.compress(Bitmap.CompressFormat.JPEG, QUALITY, fos)
                fos.close()
                
                Log.d(TAG, "Image saved: ${imageFile.absolutePath} (${imageFile.length()} bytes)")
                
                imageName // Return just the filename
            } catch (e: Exception) {
                Log.e(TAG, "Save failed: ${e.message}", e)
                null
            }
        }
    }

    fun loadImage(context: Context, imageName: String): Bitmap? {
        return try {
            val imagesDir = getImagesDir(context)
            val imageFile = File(imagesDir, imageName)
            
            if (!imageFile.exists()) {
                Log.w(TAG, "Image file not found: $imageName")
                return null
            }
            
            val bitmap = BitmapFactory.decodeFile(imageFile.absolutePath)
            Log.d(TAG, "Image loaded: $imageName")
            bitmap
        } catch (e: Exception) {
            Log.e(TAG, "Load failed: ${e.message}")
            null
        }
    }

    fun deleteImage(context: Context, imageName: String): Boolean {
        return try {
            val imagesDir = getImagesDir(context)
            val imageFile = File(imagesDir, imageName)
            
            if (imageFile.exists()) {
                val deleted = imageFile.delete()
                Log.d(TAG, "Image deleted: $imageName (success: $deleted)")
                deleted
            } else {
                Log.w(TAG, "Image not found to delete: $imageName")
                true
            }
        } catch (e: Exception) {
            Log.e(TAG, "Delete failed: ${e.message}")
            false
        }
    }

    private fun resizeBitmap(bitmap: Bitmap): Bitmap {
        var width = bitmap.width
        var height = bitmap.height
        
        if (width > MAX_WIDTH || height > MAX_HEIGHT) {
            val ratio = Math.min(MAX_WIDTH.toFloat() / width, MAX_HEIGHT.toFloat() / height)
            width = (width * ratio).toInt()
            height = (height * ratio).toInt()
            return Bitmap.createScaledBitmap(bitmap, width, height, true)
        }
        
        return bitmap
    }
}
