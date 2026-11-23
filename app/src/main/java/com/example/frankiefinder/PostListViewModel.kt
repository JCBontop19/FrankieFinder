package com.example.frankiefinder

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

/**
 * ViewModel for timeline screen (PostListActivity).
 * Loads every Frankie post from the Database for the View.
 */
class PostListViewModel : ViewModel() {
    /** The app's data source, only accessible by the ViewModels. */
    private val database = Database()

    /** All posts shown on the timeline as a List of Post. Only changed with the ViewModel. */
    var posts by mutableStateOf(emptyList<Post>())
        private set

    /**
     * Gets every post from the Database and stores the result in posts.
     * Takes no parameters.
     * @return (Unit) nothing, updates the post state.
     */
    fun loadPosts() {
        posts = database.loadPostItems().sortedByDescending { it.timestamp }
    }

    /** Loads the posts as soon as the ViewModel is created. */
    init {
        loadPosts()
    }
}