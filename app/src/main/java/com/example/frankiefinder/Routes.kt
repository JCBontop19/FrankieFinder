package com.example.frankiefinder

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Every destination in the app, kept in one place so route names
 *      are never typed as loose strings.
 */

object Routes {
    const val TIMELINE = "timeline"
    const val POST = "post"
    const val PROFILE = "profile"

    /** The name of the post ID argument in the detail route */
    const val POST_ID_ARG = "postID"

    /** The detail route pattern, with a placeholder for the post ID. */
    const val DETAIL = "detail/{$POST_ID_ARG}"

    /**
     * Builds the detail route for one specific post.
     * @param postID (Int) the ID of the post to open.
     * @return (String) the route, e.g. "detail/3"
     */
    fun detail(postID: Int): String = "detail/$postID"
}

/**
 * One tab in the bottom navigation bar.
 * @property route (String) the route the tab opens.
 * @property label (Int) string resource ID for the tab's label.
 * @property icon (ImageVector) the tab's icon.
 */
data class BottomNavItem(
    val route: String,
    @StringRes val label: Int,
    val icon: ImageVector
)

/** The three tabs shown in the bottom bar, in order */
val bottomNavItems = listOf(
    BottomNavItem(Routes.TIMELINE, R.string.nav_timeline, Icons.Filled.Home),
    BottomNavItem(Routes.POST, R.string.nav_post, Icons.Filled.Add),
    BottomNavItem(Routes.PROFILE, R.string.nav_profile, Icons.Filled.Person)
    )