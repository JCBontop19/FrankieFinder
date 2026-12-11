package com.example.frankiefinder

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

class PhotoUploader(
    private val client: OkHttpClient = OkHttpClient()
) {
    companion object {
        private const val UPLOAD_URL = "http://frankie.desales.edu/courses/CS-333/projects26/findFrankie/uploadPhotos.php"
    }

    /** Returns the server filename on success. */
    suspend fun upload(context: Context, uri: Uri): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val resolver = context.contentResolver
                val bytes = resolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: error("Couldn't open photo")
                val mimeType = resolver.getType(uri) ?: "image/jpeg"

                val body = MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart(
                        "photo",                // must match $_FILES["photo"]
                        "photo.jpg",            // server renames it anyway
                        bytes.toRequestBody(mimeType.toMediaType())
                    )
                    .build()

                val request = Request.Builder()
                    .url(UPLOAD_URL)
                    .post(body)
                    .build()

                client.newCall(request).execute().use { response ->
                    val json = JSONObject(response.body?.string().orEmpty())
                    if (json.optBoolean("success")) {
                        json.getString("filename")
                    } else {
                        error(json.optString("error", "HTTP ${response.code}"))
                    }
                }
            }
        }
}