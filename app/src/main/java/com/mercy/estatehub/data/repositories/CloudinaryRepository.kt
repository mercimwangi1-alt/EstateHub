package com.mercy.estatehub.data.repositories

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.InputStream
import java.util.concurrent.TimeUnit

object CloudinaryConfig {
    var cloudName: String = "demo"
    var uploadPreset: String = "docs_upload_example_preset"
}

class CloudinaryRepository {
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    fun configure(cloudName: String, uploadPreset: String) {
        if (cloudName.isNotBlank()) CloudinaryConfig.cloudName = cloudName.trim()
        if (uploadPreset.isNotBlank()) CloudinaryConfig.uploadPreset = uploadPreset.trim()
    }

    suspend fun uploadImage(context: Context, imageUri: Uri): String = withContext(Dispatchers.IO) {
        try {
            val inputStream: InputStream = context.contentResolver.openInputStream(imageUri)
                ?: return@withContext imageUri.toString()

            val bytes = inputStream.use { it.readBytes() }

            val requestBody = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("upload_preset", CloudinaryConfig.uploadPreset)
                .addFormDataPart(
                    "file",
                    "upload_${System.currentTimeMillis()}.jpg",
                    bytes.toRequestBody("image/*".toMediaTypeOrNull())
                )
                .build()

            val url = "https://api.cloudinary.com/v1_1/${CloudinaryConfig.cloudName}/image/upload"

            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                val responseBody = response.body?.string()
                if (response.isSuccessful && responseBody != null) {
                    val json = JSONObject(responseBody)
                    val secureUrl = json.optString("secure_url", json.optString("url"))
                    if (secureUrl.isNotBlank()) {
                        return@withContext secureUrl
                    }
                }
            }
        } catch (_: Exception) {}

        // Fallback to Uri string if network/preset is unavailable
        imageUri.toString()
    }
}
