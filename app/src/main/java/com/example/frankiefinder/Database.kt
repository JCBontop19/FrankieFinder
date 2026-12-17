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

/** Sample posts in the same format as getPosts.php, for testing without the server. */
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
        print(timestampFormat)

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
     * Loads the sample posts instead of using the server, for testing.
     * @return (List<Post>) the sample posts.
     */
    fun loadSampleJSONPosts(): List<Post>{
        posts = parsePosts(SAMPLE_JSON)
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

