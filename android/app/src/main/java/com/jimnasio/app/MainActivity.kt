package com.jimnasio.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.jimnasio.app.ui.theme.JimnasioTheme
import com.jimnasio.app.ui.screen.LoginScreen
import com.jimnasio.app.ui.screen.HomeScreen
import com.jimnasio.app.ui.screen.PerfilScreen
import com.jimnasio.app.ui.navigation.AppNavigator

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            JimnasioTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigator()
                }
            }
        }
    }
}

@Composable
fun PlaceholderScreen(title: String) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = androidx.compose.material3.MaterialTheme.colorScheme.surface
    ) {
        Text(text = title, modifier = androidx.compose.ui.Modifier.align(androidx.compose.ui.Alignment.Center))
    }
}
