package com.example.frankiefinder

import android.R.attr.timeZone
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
import okhttp3.FormBody
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class PhotoUploader() {
    companion object {
        private const val UPLOAD_URL = "http://frankie.desales.edu/courses/CS-333/projects26/findFrankie/uploadPhotos.php"
        private const val INSERT_URL = "http://frankie.desales.edu/courses/CS-333/projects26/findFrankie/insertPost.php"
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

                OkHttpClient().newCall(request).execute().use { response ->
                    val json = JSONObject(response.body?.string().orEmpty())
                    if (json.optBoolean("success")) {
                        json.getString("filename")
                    } else {
                        error(json.optString("error", "HTTP ${response.code}"))
                    }
                }
            }
        }

    suspend fun insertPost(
        username: String,
        filename: String,
        caption: String,
        location: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("America/New_York")
            }.format(Date())

            val body = FormBody.Builder()
                .add("username", username)
                .add("photo", filename)
                .add("caption", caption)
                .add("location", location)
                .add("timestamp", timestamp)
                .build()

            val request = Request.Builder().url(INSERT_URL).post(body).build()

            OkHttpClient().newCall(request).execute().use { response ->
                val text = response.body?.string().orEmpty()
                val json = try{
                    JSONObject(text)
                } catch (e: Exception) {
                    error("Server didn't return JSON: ${text.take(200)}")
                }
                if (!json.optBoolean("success")) {
                    error(json.optString("error", "HTTP ${response.code}"))
                }
            }
        }
    }
}