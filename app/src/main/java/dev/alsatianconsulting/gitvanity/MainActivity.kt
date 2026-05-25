package dev.alsatianconsulting.gitvanity

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dagger.hilt.android.AndroidEntryPoint
import dev.alsatianconsulting.gitvanity.ui.navigation.AppNavigation
import dev.alsatianconsulting.gitvanity.ui.theme.GitVanityTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GitVanityTheme {
                AppNavigation()
            }
        }
    }
}
