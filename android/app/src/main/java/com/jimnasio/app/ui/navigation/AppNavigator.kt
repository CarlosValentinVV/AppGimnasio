package com.jimnasio.app.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.jimnasio.app.ui.screen.LoginScreen
import com.jimnasio.app.ui.screen.HomeScreen
import com.jimnasio.app.ui.screen.PerfilScreen

enum class AppRoute {
    LOGIN, HOME, PERFIL
}

@Composable
fun AppNavigator() {
    val routeState = remember { mutableStateOf(AppRoute.LOGIN) }
    var route by routeState

    Surface(modifier = Modifier.fillMaxSize()) {
        when (route) {
            AppRoute.LOGIN -> LoginScreen(onAuthenticated = { route = AppRoute.HOME })
            AppRoute.HOME -> HomeScreen(onPerfilClick = { route = AppRoute.PERFIL }, onLogout = { route = AppRoute.LOGIN })
            AppRoute.PERFIL -> PerfilScreen(onHomeClick = { route = AppRoute.HOME })
        }
    }
}
