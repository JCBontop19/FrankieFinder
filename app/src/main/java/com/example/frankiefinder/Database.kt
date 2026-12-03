package com.example.frankiefinder

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

/** Milliseconds in one minute, hour, and day, used to build sample timestamps. */
private const val MINUTE = 60 * 1000L
private const val HOUR = 60 * MINUTE
private const val DAY = 24 * HOUR
private val client = OkHttpClient()
/** Prefix for loading a drawable from inside the app as an image address (used by Coil). */
private const val DRAWABLE_PREFIX = "android.resource://com.example.frankiefinder/drawable/"

/**
 * The post returned when a requested post doesn't exist.
 * Text fields are blank; the screens show resource strings for ID -1 instead.
 * The blank photo makes Coil fall back to its error image (missingphoto).
 */
val EMPTY_POST = Post(-1, "", "", "", "", 0L)

/**
 * The data source for Frankie posts, currently hardcoded, accessed by only the ViewModels
 */
class Database {

    suspend fun loadPosts() = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url("http://frankie.desales.edu/courses/CS-333/projects26/findFrankie/getPosts.php")
            .build()

        try {
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (response.isSuccessful) {
                    Log.d("Database", body)
                } else {
                    Log.e("Database", "HTTP ${response.code}: $body")
                }
            }
        } catch (e: Exception) {
            Log.e("Database", "Failed to load posts", e)
        }
    }

    /** The time the Database was created, in milliseconds. */
    private val now = System.currentTimeMillis()

    /**
     * Builds an image address for a drawable bundled with the app.
     * @param name (String) the drawable's file name without extension, e.g. "photo1".
     * @return (String) an android.resource address Coil can load.
     */
    private fun drawable(name: String): String = DRAWABLE_PREFIX + name


    /**
     * A MutableList<Post> of posts holding all Frankie sighting posts made by users,
     *      built once so changes persist while the app is running
     */
    private val posts = mutableListOf(
        Post(1, "JDavis", drawable("photo1"), "Frankie napping by the fountain", "DeSales University Center (DUC)", now - 25 * MINUTE),
        Post(2, "RVPerez", drawable("photo2"), "Caught Frankie sneaking a snack", "Billera Hall", now - 3 * HOUR),
        Post(3, "CSmoker", drawable("photo3"), "Frankie on his way to class", "Dooling Hall", now - 1 * DAY - 2 * HOUR),
        Post(4, "VTran", drawable("photo4"), "Frankie at the theater rehearsal", "Labuda Center for the Performing Arts", now - 2 * DAY),
        Post(5, "LJames", drawable("photo5"), "Throwback: Frankie at the pep rally", "Hurd Science Center", now - 40 * DAY),
        Post(6, "JacobD", drawable("photo6"), "Lunch break with Frankie", "DeSales University Center (DUC)", now - 4 * DAY),
        Post(7, "RaymondVP", drawable("photo7"), "Frankie guarding the front doors", "Billera Hall", now - 6 * DAY),
        Post(8, "ClaytonS", drawable("photo8"), "Throwback: first Frankie sighting of the year", "Dooling Hall", now - 75 * DAY),
        Post(9, "VincentT", drawable("photo9"), "Frankie studying harder than me", "Labuda Center for the Performing Arts", now - 12 * DAY),
        Post(10, "LeBronJ", drawable("photo10"), "Frankie warming up before the game", "Hurd Science Center", now - 20 * DAY)
    )

    /**
     * Returns all stored Frankie posts.
     * @return posts (List<Post>) all posts in the app.
     */
    fun loadPostTest(): List<Post> {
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

