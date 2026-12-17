// StartActivity.kt: The first screen of the app, where the user enters a username.
package com.example.frankiefinder

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.frankiefinder.ui.theme.FrankieFinderTheme

/**
 * The entry screen of Frankie Finder.
 * Shows the app's title, a username field, and a button that opens
 * MainActivity using an explicit intent.
 */
class StartActivity : ComponentActivity() {
    private val viewModel: FrankieViewModel by viewModels()
    /**
     * Shows the start screen and connects the button to an explicit intent for MainActivity.
     * @param savedInstanceState (Bundle?) saved state if the activity is being recreated.
     * @return (Unit) nothing; displays the start screen.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FrankieFinderTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    StartScreen(
                        modifier = Modifier.padding(innerPadding),
                        onStartClick = {
                            // EXPLICIT intent: open the main app (timeline, detail, profile)
                            val intent = Intent(this, MainActivity::class.java)
                            intent.putExtra("username", viewModel.currentUsername)
                            startActivity(intent)
                            // Close the start screen so Back from the timeline exits the app
                            finish()
                        }
                    )
                }
            }
        }
    }

    /**
     * Displays the start screen: the app title, a username field, and a button.
     * The button is disabled until a username is entered.
     * @param modifier (Modifier) layout modifier passed in from the parent.
     * @param onStartClick (() -> Unit) called when the start button is tapped.
     * @return (Unit) nothing; draws the start screen.
     */
    @Composable
    fun StartScreen(modifier: Modifier = Modifier, onStartClick: () -> Unit) {
        Column(
            modifier = modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.app_title),
                style = MaterialTheme.typography.headlineLarge
            )
            OutlinedTextField(
                value = viewModel.currentUsername,
                onValueChange = viewModel::onUserChange,
                label = { Text(stringResource(R.string.username_label)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onStartClick,
                enabled = viewModel.currentUsername.isNotBlank()
            ) {
                Text(text = stringResource(R.string.start_button))
            }
        }
    }
}

