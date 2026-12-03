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

/** Milliseconds in one minute, hour, and day, used to build sample timestamps. */
private const val MINUTE = 60 * 1000L
private const val HOUR = 60 * MINUTE
private const val DAY = 24 * HOUR

private const val SAMPLE_JSON =
    """
    [{"postID":"1","username":"JDavis","photo":"08b0d3781611b7a529a8fd69a01d7709.jpg","caption":"Frankie napping by the fountain","location":"The DUC","timestamp":"2026-11-12 18:26:00"},
    {"postID":"2","username":"RVPerez","photo":"6277dfacfe03213b9d3bdeccfd496e79.jpg","caption":"Caught Frankie sneaking a snack","location":"Bilera Hall","timestamp":"2026-11-20 17:51:00"},
    {"postID":"3","username":"CSmoker","photo":"3222cff8e16f623ed839c6022ba648db.jpg","caption":"Frankie on his way to class","location":"Dooling Hall","timestamp":"2026-11-08 18:26:00"},
    {"postID":"4","username":"VTran","photo":"afdab96cabf3b5e4a6ef316fb5e1c305.jpg","caption":"Frankie at the theater rehearsal","location":"Labuda Hall","timestamp":"2026-11-19 18:26:00"},
    {"postID":"5","username":"LJames","photo":"6277dfacfe03213b9d3bdeccfd496e79.jpg","caption":"Throwback: Frankie at the pep rally","location":"The Hurd","timestamp":"2026-10-11 18:26:00"},
    {"postID":"6","username":"JacobD","photo":"6277dfacfe03213b9d3bdeccfd496e79.jpg","caption":"Lunch break with Frankie","location":"The DUC","timestamp":"2026-11-18 18:26:00"},
    {"postID":"7","username":"RaymondVP","photo":"6277dfacfe03213b9d3bdeccfd496e79.jpg","caption":"Frankie guarding the front doors","location":"Bilera Hall","timestamp":"2026-11-20 18:21:00"},
    {"postID":"8","username":"ClaytonS","photo":"6277dfacfe03213b9d3bdeccfd496e79.jpg","caption":"Throwback: first Frankie sighting of the year","location":"Dooling Hall","timestamp":"2026-09-06 18:26:00"},
    {"postID":"9","username":"VincentT","photo":"6277dfacfe03213b9d3bdeccfd496e79.jpg","caption":"Frankie studying harder than me","location":"Labuda Hall","timestamp":"2026-11-20 16:56:00"},
    {"postID":"10","username":"LeBronJ","photo":"6277dfacfe03213b9d3bdeccfd496e79.jpg","caption":"Frankie warming up before the game","location":"The Hurd","timestamp":"2026-10-31 18:26:00"},
    {"postID":"11","username":"KRyan","photo":"08b0d3781611b7a529a8fd69a01d7709.jpg","caption":"FrankieInTheGolfCart","location":"The DUC","timestamp":"2026-11-29 20:29:15"},
    {"postID":"12","username":"KRyan2","photo":"08b0d3781611b7a529a8fd69a01d7709.jpg","caption":"FrankieInDL223","location":"Dooling","timestamp":"2026-11-30 14:29:15"},
    {"postID":"13","username":"RayJacob","photo":"08b0d3781611b7a529a8fd69a01d7709.jpg","caption":"FrankieInDL223AGAIN","location":"Dooling","timestamp":"2026-11-30 14:35:15"}]
    """
private val timestampFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).apply {
    timeZone = TimeZone.getTimeZone("America/New_York")
}
private val client = OkHttpClient()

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

    private var posts: List<Post> = emptyList()

    suspend fun loadPosts(): List<Post> = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url("http://frankie.desales.edu/courses/CS-333/projects26/findFrankie/getPosts.php")
            .build()

        try {
            client.newCall(request).execute().use { response ->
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

    fun parsePosts(json: String): List<Post> {
        val posts = mutableListOf<Post>()
        val array = JSONArray(json)

        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)

            posts.add(
                Post(
                    obj.getString("postID").toInt(),
                    obj.getString("username"),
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

    fun loadSampleJSONPosts(): List<Post>{
        posts = parsePosts(SAMPLE_JSON)
        return posts
    }

    /** The time the Database was created, in milliseconds. */
    private val now = System.currentTimeMillis()

    /**
     * Builds an image address for a drawable bundled with the app.
     * @param name (String) the drawable's file name without extension, e.g. "photo1".
     * @return (String) an android.resource address Coil can load.
     */
    private fun drawable(name: String): String = "android.resource://com.example.frankiefinder/drawable/" + name


    /**
     * A MutableList<Post> of posts holding all Frankie sighting posts made by users,
     *      built once so changes persist while the app is running
     */
    /*private val posts = mutableListOf(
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
    )*/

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

