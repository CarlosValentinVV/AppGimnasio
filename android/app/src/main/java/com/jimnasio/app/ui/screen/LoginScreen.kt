package com.jimnasio.app.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.jimnasio.app.domain.model.DatosRegistro
import com.jimnasio.app.ui.theme.JimnasioTheme
import com.jimnasio.app.ui.viewmodel.LoginViewModel
import com.jimnasio.app.ui.viewmodel.LoginUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

@HiltViewModel
class LoginViewModelHilt @javax.inject.Inject constructor(
    authRepository: com.jimnasio.app.domain.repository.AuthRepository
) : LoginViewModel(authRepository)

@Composable
fun LoginScreen(
    onAuthenticated: () -> Unit,
    viewModel: LoginViewModelHilt = viewModel()
) {
    JimnasioTheme {
        Scaffold(
            topBar = {
                TopAppBar(title = { Text(text = "Acceso") }, colors = TopAppBarDefaults.mediumTopAppBarColors())
            },
            content = { padding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (viewModel.uiState.value.modoRegistro) "Crear cuenta" else "Iniciar sesión",
                        style = MaterialTheme.typography.h2,
                        modifier = Modifier.padding(bottom = 24.dp)
                    )

                    if (viewModel.uiState.value.modoRegistro) {
                        RegistroFormulario(viewModel = viewModel)
                    } else {
                        LoginFormulario(viewModel = viewModel)
                    }

                    TextButton(
                        onClick = { viewModel.setModoRegistro(!viewModel.uiState.value.modoRegistro) }
                    ) {
                        Text(
                            text = if (viewModel.uiState.value.modoRegistro)
                                "Ya tengo cuenta. Iniciar sesión"
                            else "¿No tienes cuenta? Regístrate"
                        )
                    }
                }
            }
        )
    }
}

@Composable
private fun LoginFormulario(viewModel: LoginViewModelHilt) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val cargando = viewModel.uiState.value.cargando
    val error = viewModel.uiState.value.error

    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        if (error != null) {
            Text(text = error, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(bottom = 16.dp))
        }

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Correo electrónico") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        )

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Contraseña") },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            singleLine = true,
            visualTransformation = androidx.compose.foundation.text.VisualTransformation.Password,
            modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
        )

        Button(
            onClick = { viewModel.login(email, password) },
            enabled = !cargando,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (cargando) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else {
                Text("Entrar")
            }
        }
    }
}

@Composable
private fun RegistroFormulario(viewModel: LoginViewModelHilt) {
    var nombre by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var confirmarEmail by remember { mutableStateOf("") }
    var fechaNacimiento by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmarPassword by remember { mutableStateOf("") }
    val cargando = viewModel.uiState.value.cargando
    val error = viewModel.uiState.value.error

    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        if (error != null) {
            Text(text = error, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(bottom = 16.dp))
        }

        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text("Nombre completo") },
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        )

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Correo electrónico") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        )

        OutlinedTextField(
            value = confirmarEmail,
            onValueChange = { confirmarEmail = it },
            label = { Text("Repite el correo electrónico") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        )

        OutlinedTextField(
            value = fechaNacimiento,
            onValueChange = { fechaNacimiento = it },
            label = { Text("Fecha de nacimiento (AAAA-MM-DD)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        )

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Contraseña") },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            singleLine = true,
            visualTransformation = androidx.compose.foundation.text.VisualTransformation.Password,
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        )

        OutlinedTextField(
            value = confirmarPassword,
            onValueChange = { confirmarPassword = it },
            label = { Text("Repite la contraseña") },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            singleLine = true,
            visualTransformation = androidx.compose.foundation.text.VisualTransformation.Password,
            modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
        )

        Button(
            onClick = {
                viewModel.registrar(DatosRegistro(
                    nombre = nombre,
                    email = email,
                    fechaNacimiento = fechaNacimiento,
                    password = password
                ))
            },
            enabled = !cargando,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (cargando) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else {
                Text("Crear cuenta")
            }
        }
    }
}
