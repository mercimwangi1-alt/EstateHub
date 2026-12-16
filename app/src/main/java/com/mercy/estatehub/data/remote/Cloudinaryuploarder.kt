package com.mercy.estatehub.data.remote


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

object CloudinaryUploader {

    private const val CLOUD_NAME = "tjxfpg7q"

    // Must exactly match your unsigned upload preset name.
    private const val UPLOAD_PRESET = "estatehub_upload"

    private val client = OkHttpClient()

    suspend fun uploadImage(
        context: Context,
        imageUri: Uri
    ): String = withContext(Dispatchers.IO) {

        val resolver = context.contentResolver

        val imageBytes = resolver.openInputStream(imageUri)?.use {
            it.readBytes()
        } ?: throw Exception("Could not read selected image")

        val mimeType = resolver.getType(imageUri) ?: "image/jpeg"

        val requestBody = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("upload_preset", UPLOAD_PRESET)
            .addFormDataPart(
                "file",
                "estatehub_${System.currentTimeMillis()}",
                imageBytes.toRequestBody(
                    mimeType.toMediaTypeOrNull()
                )
            )
            .build()

        val request = Request.Builder()
            .url("https://api.cloudinary.com/v1_1/$CLOUD_NAME/image/upload")
            .post(requestBody)
            .build()

        client.newCall(request).execute().use { response ->

            val responseText = response.body?.string().orEmpty()

            if (!response.isSuccessful) {
                throw Exception("Cloudinary upload failed: $responseText")
            }

            JSONObject(responseText).getString("secure_url")
        }
    }
}
