package com.chiko0085.buncis

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import java.io.File
import java.io.FileOutputStream

object CloudinaryHelper {
    
    // DATA ASLI DARI DASHBOARD CLOUDINARY ANDA
    private const val CLOUD_NAME = "w7kqjyeq" 
    private const val API_KEY = "112233234775136"      
    private const val UPLOAD_PRESET = "glqafv9f" // Preset Unsigned Anda

    fun init(context: Context) {
        val config = mapOf(
            "cloud_name" to CLOUD_NAME,
            "api_key" to API_KEY
        )
        try {
            MediaManager.init(context, config)
        } catch (e: Exception) {
            // Already initialized
        }
    }

    fun uploadImage(
        context: Context,
        bitmap: Bitmap,
        username: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        val file = File(context.cacheDir, "upload_${System.currentTimeMillis()}.jpg")
        val out = FileOutputStream(file)
        bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
        out.close()

        // FOR UNSIGNED UPLOAD, WE MUST USE THE .unsigned() method
        MediaManager.get().upload(file.absolutePath)
            .unsigned(UPLOAD_PRESET) // This is the crucial part for Unsigned
            .option("folder", "user_buncis/$username")
            .callback(createCallback(onSuccess, onError))
            .dispatch()
    }

    fun uploadUri(
        uri: Uri,
        username: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        // FOR UNSIGNED UPLOAD, WE MUST USE THE .unsigned() method
        MediaManager.get().upload(uri)
            .unsigned(UPLOAD_PRESET) // This is the crucial part for Unsigned
            .option("folder", "user_buncis/$username")
            .callback(createCallback(createOnSuccess(onSuccess), onError))
            .dispatch()
    }

    private fun createOnSuccess(onSuccess: (String) -> Unit): (String) -> Unit = { url ->
        onSuccess(url)
    }

    private fun createCallback(
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) = object : UploadCallback {
        override fun onStart(requestId: String) {}
        override fun onProgress(requestId: String, bytes: Long, totalBytes: Long) {}
        
        override fun onSuccess(requestId: String, resultData: Map<*, *>) {
            val imageUrl = resultData["secure_url"] as String
            onSuccess(imageUrl)
        }

        override fun onError(requestId: String, error: ErrorInfo) {
            onError(error.description)
        }

        override fun onReschedule(requestId: String, error: ErrorInfo) {}
    }
}
