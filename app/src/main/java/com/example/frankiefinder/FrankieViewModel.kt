package com.example.frankiefinder

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch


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
    var post by mutableStateOf(EMPTY_POST)
        private set

    /** Loads the timeline as soon as the ViewModel is created. */
    init {
        loadPosts()
    }

    /**
     * Gets every post from the Database and stores them in posts, newest first.
     * @return (Unit) nothing; updates the posts state.
     */
    fun loadPosts() {
        //posts = database.loadPostTest().sortedByDescending { it.timestamp }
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
    fun loadPost(postID: Int) {
        post = database.getPostById(postID)
    }
}
