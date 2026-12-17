// Database.kt: Loads the posts from the Frankie server and turns them into Post objects.
package com.example.frankiefinder

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

/**
 * The post returned when a requested post doesn't exist.
 * Text fields are blank; the screens show resource strings for ID -1 instead.
 * The blank photo makes Coil fall back to its error image (missingphoto).
 */
val EMPTY_POST = Post(-1, "", "", "", "", 0L)

/**
 * The data source for Frankie posts, loaded from the Frankie server.
 * Accessed by only the ViewModel.
 */
class Database {

    /** The last posts loaded, kept so a failed request doesn't clear the timeline. */
    private var posts: List<Post> = emptyList()

    /**
     * Gets every post from the server.
     * @return (List<Post>) the posts from the server, or the last loaded posts if it fails.
     */
    suspend fun loadPosts(): List<Post> = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url("http://frankie.desales.edu/courses/CS-333/projects26/findFrankie/getPosts.php")
            .build()

        try {
            OkHttpClient().newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (response.isSuccessful) {
                    posts = parsePosts(body)
                    Log.d("Database", "Parsed ${posts.size} posts")
                    posts
                } else {
                    Log.e("Database", "HTTP ${response.code}: $body")
                    posts
                }
            }
        } catch (e: Exception) {
            Log.e("Database", "Failed to load posts", e)
            posts
        }
    }

    /**
     * Turns the server's JSON into a list of posts.
     * @param json (String) a JSON array of posts.
     * @return (List<Post>) the posts, in the same order as the JSON.
     */
    fun parsePosts(json: String): List<Post> {
        // Created here instead of shared, because SimpleDateFormat isn't safe to use
        // from two loads running at the same time
        val timestampFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("America/New_York")
        }
        val posts = mutableListOf<Post>()
        val array = JSONArray(json)

        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            posts.add(
                Post(
                    obj.getString("postID").toInt(),
                    obj.getString("username"),
                    // The server only stores the filename, so build the photo's full URL
                    "http://frankie.desales.edu/courses/CS-333/projects26/findFrankie/getPhoto.php?filename="
                            + obj.getString("photo"),
                    obj.getString("caption"),
                    obj.getString("location"),
                    timestampFormat.parse(obj.getString("timestamp"))?.time ?: 0L
                )
            )
        }
        return posts
    }

    /**
     * Searches the posts list for the input ID.
     * @param postID (Int) the ID of the post to find.
     * @return post (Post) the post with the matching ID, or EMPTY_POST if none exists.
     */
    fun getPostById(postID: Int): Post {
        for (post in posts) {
            if (postID == post.postID) { return post }
        }
        return EMPTY_POST
    }

}

