package com.example.frankiefinder

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import android.net.Uri
import android.content.Context
/**
 * The single ViewModel for Frankie Finder, shared by every screen.
 * Holds the timeline's posts and the post currently open on the detail screen.
 * Only the ViewModel talks to the Database.
 */
class FrankieViewModel : ViewModel() {
    private val database = Database()

    /** All posts shown on the timeline, newest first. Only changed by the ViewModel. */
    var posts by mutableStateOf(emptyList<Post>())
        private set

    /** The selected post from the timeline. */
    var post by mutableStateOf(EMPTY_POST)
        private set

    /** The caption made by the user for their new post. */
    var newPostCaption by mutableStateOf("")
        private set

    /** The location selected by the user for their new post. */
    var locationText by mutableStateOf("")
        private set
    var selectedLocation by mutableStateOf<CampusLocation?>(null)
        private set

    /** The photo the user took for their new post. */
    var newPostPhotoUri by mutableStateOf<Uri?>(null)
        private set

    var isPosting by mutableStateOf(false)
        private set

    fun onPhotoChange(uri: Uri?) { newPostPhotoUri = uri }
    /** The username that the user logged in with. */
    var currentUsername by mutableStateOf("")
        private set

    val userPosts: List<Post>
        get() = posts.filter { it.username.equals(currentUsername, ignoreCase = true) }

    /** True to show the newest posts first on the timeline, false for oldest first. */
    var newestFirst by mutableStateOf(true)
        private set

    /** The location the timeline is filtered to, or null to show every location. */
    var locationFilter by mutableStateOf<String?>(null)
        private set

    /** The posts shown on the timeline, after the location filter and sort order are applied. */
    val timelinePosts: List<Post>
        get() {
            val filtered = locationFilter?.let { location ->
                posts.filter { it.location == location }
            } ?: posts
            // posts is already newest first, so reversing gives oldest first
            return if (newestFirst) filtered else filtered.reversed()
        }

    /** Every location that has at least one post, alphabetically, for the filter menu. */
    val postLocations: List<String>
        get() = posts.map { it.location }.filter { it.isNotBlank() }.distinct().sorted()

    /**
     * Switches the timeline between newest first and oldest first.
     * @return (Unit) nothing; flips the newestFirst state.
     */
    fun onSortToggle() { newestFirst = !newestFirst }

    /**
     * Filters the timeline to one location.
     * @param location (String?) the location to show, or null to show every location.
     * @return (Unit) nothing; updates the locationFilter state.
     */
    fun onLocationFilterChange(location: String?) { locationFilter = location }

    private val uploader = PhotoUploader()
    var lastUploadedFileStatus by mutableStateOf<String?>(null)
        private set

    var lastUploadedFileName by mutableStateOf<String?>(null)
        private set

    /**
     * Updates the username of the person using the app.
     * Set from the login screen, and from the intent extra in MainActivity and CreatePostActivity.
     * @param text (String) the username to post as.
     * @return (Unit) nothing; updates the currentUsername state.
     */
    fun onUserChange(text: String) { currentUsername = text }

    /**
     * Updates the caption for the post being created.
     * @param text (String) the caption the user typed.
     * @return (Unit) nothing; updates the newPostCaption state.
     */
    fun onCaptionChange(text: String) { newPostCaption = text }

    /**
     * Updates the campus location for the post being created.
     * @param text (String) the location the user entered.
     * @return (Unit) nothing; updates the newPostLocation state.
     */
    fun onLocationChange(text: String) {
        locationText = text
        selectedLocation = null
    }

    fun onLocationSelected(location: CampusLocation, locationLabel: String) {
        locationText = locationLabel
        selectedLocation = location
    }

    fun logout() {
        currentUsername = ""
        posts = emptyList()
    }

    /** Loads the timeline as soon as the ViewModel is created. */
    init {
        loadPosts()
    }

    /**
     * Gets every post from the Database and stores them in posts, newest first.
     * @return (Unit) nothing; updates the posts state.
     */
    fun loadPosts() {
        viewModelScope.launch {
            posts = database.loadPosts().sortedByDescending { it.timestamp }
        }

        //posts = database.loadSampleJSONPosts().sortedByDescending { it.timestamp }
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

    fun submitPost(context: Context, onPosted: () -> Unit) {
        val uri = newPostPhotoUri ?: return
        val location = selectedLocation ?: return
        if (isPosting) return

        viewModelScope.launch {
            isPosting = true
            lastUploadedFileStatus = "Uploading photo…"

            // Step 1: upload the photo
            val filename = uploader.upload(context.applicationContext, uri).getOrElse { e ->
                lastUploadedFileStatus = "Upload failed: ${e.message}"
                isPosting = false
                return@launch
            }
            lastUploadedFileName = filename

            // Step 2: create the post using that filename
            lastUploadedFileStatus = "Creating post…"
            uploader.insertPost(currentUsername, filename, newPostCaption, locationText)
                .onSuccess {
                    lastUploadedFileStatus = "Posted!"
                    onPosted()
                }
                .onFailure { e -> lastUploadedFileStatus = "Post Failed: ${e.message}" }

            isPosting = false
        }
    }
}
