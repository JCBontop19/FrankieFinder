// PhotoUploader.kt: Uploads photos and creates new posts on the Frankie server.
package com.example.frankiefinder

import android.content.Context
import android.net.Uri
import android.util.Log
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

/**
 * Sends new posts to the Frankie server, used by only the ViewModel.
 * Posting takes two requests: upload() sends the photo, then insertPost() saves the post.
 */
class PhotoUploader() {
    companion object {
        /** The PHP scripts that save a photo and create a post. */
        private const val UPLOAD_URL = "http://frankie.desales.edu/courses/CS-333/projects26/findFrankie/uploadPhotos.php"
        private const val INSERT_URL = "http://frankie.desales.edu/courses/CS-333/projects26/findFrankie/insertPost.php"
    }

    /**
     * Shrinks the photo and uploads it to the server.
     * @param context (Context) used to read the photo.
     * @param uri (Uri) the photo to upload.
     * @return (Result<String>) the filename the server gave the photo, or the error if it failed.
     */
    suspend fun upload(context: Context, uri: Uri): Result<String> =
        withContext(Dispatchers.IO) {
            // runCatching turns any error (bad photo, no connection) into a failed Result
            runCatching {
                val bytes = shrinkPhoto(context, uri)

                val body = MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart(
                        "photo",                // must match $_FILES["photo"]
                        "photo.jpg",            // server renames it anyway
                        bytes.toRequestBody("image/jpeg".toMediaType())
                    )
                    .build()

                val request = Request.Builder()
                    .url(UPLOAD_URL)
                    .post(body)
                    .build()

                OkHttpClient().newCall(request).execute().use { response ->
                    val text = response.body?.string().orEmpty()
                    Log.d("Upload", "${bytes.size / 1000} KB, ${response.code}: $text")

                    // A PHP error or login page isn't JSON, so show what the server sent instead
                    val json = try {
                        JSONObject(text)
                    } catch (e: Exception) {
                        error("Server didn't return JSON: ${text.take(200)}")
                    }
                    if (json.optBoolean("success")) {
                        json.getString("filename")
                    } else {
                        error(json.optString("error", "HTTP ${response.code}"))
                    }
                }
            }
        }

    /**
     * Creates a post on the server for a photo that was already uploaded.
     * @param username (String) the user making the post.
     * @param filename (String) the photo's filename returned by upload().
     * @param caption (String) the post's caption.
     * @param location (String) the display name of the campus location.
     * @return (Result<Unit>) success, or the error if the post wasn't created.
     */
    suspend fun insertPost(
        username: String,
        filename: String,
        caption: String,
        location: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            // Same format and time zone that Database uses to read timestamps back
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