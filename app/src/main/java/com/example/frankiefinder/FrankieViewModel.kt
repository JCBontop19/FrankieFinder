package com.example.frankiefinder

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.StringBufferInputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * The single ViewModel for Frankie Finder, shared by every screen.
 * Holds the timeline's posts and the post currently open on the detail screen.
 * Only the ViewModel talks to the Database.
 */
class FrankieViewModel : ViewModel() {
    private val database = Database()
    var pendingUri: Uri? = null

    /** All posts shown on the timeline, newest first. Only changed by the ViewModel. */
    var posts by mutableStateOf(emptyList<Post>())
        private set

    /** The selected post from the timeline. */
    var post by mutableStateOf(EMPTY_POST)
        private set

    var newPostPhotoUri by mutableStateOf<Uri?>(null)
        private set
    var newPostCaption by mutableStateOf("")
        private set
    var newPostLocation by mutableStateOf("")
        private set
    var currentUsername by mutableStateOf("")
        private set
    fun setNewPostPhoto(uri: Uri) { newPostPhotoUri = uri }
    fun onCaptionChange(text: String) { newPostCaption = text }
    fun onLocationChange(text: String) { newPostLocation = text }
    fun onUserChange(text: String) { currentUsername = text }
    /** Loads the timeline as soon as the ViewModel is created. */
    init {
        loadPosts()
    }

    /**
     * Gets every post from the Database and stores them in posts, newest first.
     * @return (Unit) nothing; updates the posts state.
     */
    fun loadPosts() {
        /*viewModelScope.launch {
            posts = database.loadPosts().sortedByDescending { it.timestamp }
        }*/

        posts = database.loadSampleJSONPosts().sortedByDescending { it.timestamp }
    }

    /**
     * Gets one post from the Database and stores it in post.
     * Stores EMPTY_POST if no post has that ID.
     * @param postID (Int) the ID of the post to load.
     * @return (Unit) nothing; updates the post state.
     */
    fun loadPostCard(postID: Int) {
        post = database.getPostById(postID)
    }

    fun submitPost(
        context: Context,
        onResult: (Boolean) -> Unit
    ) {
        val uri = newPostPhotoUri ?: return onResult(false)

        viewModelScope.launch {
            val success = withContext(Dispatchers.IO) {
                try {
                    val bytes =
                        context.contentResolver.openInputStream(uri)!!.use { it.readBytes() }

                    val filename = uploadPhoto(bytes) ?: return@withContext false

                    val timestamp = SimpleDateFormat("yyy-MM-dd HH:mm:ss", Locale.US).format(Date())
                    insertPost(filename, currentUsername, newPostCaption, newPostLocation, timestamp)
                } catch (e: Exception) {
                    Log.e("Frankie", "Post failed", e)
                    false
                }
            }
            onResult(success)
        }
    }

    private fun uploadPhoto(bytes: ByteArray): String? {

        val body = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart(
                "photo",
                "frankie.jpg",
                bytes.toRequestBody("image/jpeg".toMediaType())
            )
            .build()

        val request = Request.Builder()
            .url("http://frankie.desales.edu/courses/CS-333/projects26/findFrankie/uploadPhotos.php")
            .post(body)
            .build()

        OkHttpClient().newCall(request).execute().use { response ->
            val text = response.body?.string() ?: return null
            Log.d("Frankie", "Upload response: $text")
            val json = JSONObject(text)
            return if (json.optBoolean("success")) json.getString("filename") else null
        }
    }

    private fun insertPost(
        filename: String,
        username: String,
        caption: String,
        location: String,
        timestamp: String
    ): Boolean {
        val body = FormBody.Builder()
            .add("username", username)
            .add("photo", filename)
            .add("caption", caption)
            .add("location", location)
            .add("timestamp", timestamp)
            .build()

        val request = Request.Builder()
            .url("http://frankie.desales.edu/courses/CS-333/projects26/findFrankie/insertPhotos.php")
            .post(body)
            .build()

        OkHttpClient().newCall(request).execute().use { response ->
            val text = response.body?.string() ?: return false
            Log.d("Frankie", "Insert response: $text")
            return JSONObject(text).optBoolean("success")
        }
    }
}
