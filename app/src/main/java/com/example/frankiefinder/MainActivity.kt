package com.example.frankiefinder

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.frankiefinder.ui.theme.FrankieFinderTheme

/**
 * The entry screen of Frankie Finder.
 * Shows the app's title and a button to open the timeline (PostListActivity)
 *      using explicit intent
 */
class MainActivity : ComponentActivity() {
    /**
     * Makes the start screen when the activity is created and connects the
     *      start button to an explicit intent to launch PostListActivity.
     * @param savedInstanceState (Bundle?) saved state if the activity is being recreated.
     * @return (Unit) nothing; displays the start screen.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FrankieFinderTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MainScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

/**
 * Displays the start screen: the app title and a button.
 * Tapping the button starts PostListActivity using an explicit intent.
 * @param modifier (Modifier) layout modifier passed in from the parent.
 * @return (Unit) nothing; draws the start screen.
 */
@Composable
fun MainScreen(modifier: Modifier = Modifier) {
    // An intent needs a context: the activity that is launching it
    val context = LocalContext.current

    Column(modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally)
    {
        Text(
            text = stringResource(R.string.app_title),
            style = MaterialTheme.typography.headlineLarge
        )
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = {
                // EXPLICIT intent
                val intent = Intent(context, PostListActivity::class.java)
                context.startActivity(intent)
            }
        ){
            Text(text = stringResource(R.string.start_button))
        }
    }
}

