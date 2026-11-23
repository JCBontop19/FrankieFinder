package com.example.frankiefinder

import java.lang.System.currentTimeMillis

/**
 * The data source for Frankie posts, currently hardcoded, accessed by only the ViewModels
 * Will eventually load data from the Frankie Server
 */
class Database {
    /** The time the Database was created, in milliseconds. Used as each post's timestamp. */
    private val now = currentTimeMillis()
    /**
     * A MutableList<Post> of posts holding all Frankie sighting posts made by users,
     *      built once so changes persist while the app is running
    */
    private val posts = mutableListOf(
        Post(-1, "Unknown", R.drawable.missingphoto, "Image unavailable", "No location set", now),
        Post(1, "JDavis", R.drawable.photo1, "Photo1", "The DUC", now),
        Post(2, "RVPerez", R.drawable.photo2, "Photo2", "Bilera Hall", now),
        Post(3, "CSmoker", R.drawable.photo3, "Photo3", "Dooling Hall", now),
        Post(4, "VTran", R.drawable.photo4, "Photo4", "Labuda Hall", now),
        Post(5, "LJames", R.drawable.photo5, "Photo5", "The Hurd", now),
        Post(6, "JacobD", R.drawable.photo6, "Photo6", "The DUC", now),
        Post(7, "RaymondVP", R.drawable.photo7, "Photo7", "Bilera Hall", now),
        Post(8, "ClaytonS", R.drawable.photo8, "Photo8", "Dooling Hall", now),
        Post(9, "VincentT", R.drawable.photo9, "Photo9", "Labuda Hall", now),
        Post(10, "LeBronJ", R.drawable.photo10, "Photo10", "The Hurd", now)
    )

    /**
     * Returns all stored Frankie posts.
     * @return posts (List<Post>) all posts in the app.
     */
    fun loadPostItems(): List<Post> {
        return posts
    }

    /**
     * Searches the posts list for the input ID.
     * @param postID (Int) the ID of the post to find.
     * @return post (Post?) the post with the matching ID, or null if none exists.
     */
    fun getPostById(postID: Int): Post? {
        for (post in posts) {
            if (postID == post.postID) { return post }
        }
        return null
    }
}