@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.jimnasio.app.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.jimnasio.app.domain.model.ClaseGym
import com.jimnasio.app.ui.theme.JimnasioTheme
import com.jimnasio.app.ui.viewmodel.HomeViewModel
import dagger.hilt.android.lifecycle.HiltViewModel

@HiltViewModel
class HomeViewModelHilt @javax.inject.Inject constructor(
    clasesRepository: com.jimnasio.app.domain.repository.ClasesRepository,
    authRepository: com.jimnasio.app.domain.repository.AuthRepository
) : HomeViewModel(clasesRepository, authRepository)

@Composable
fun HomeScreen(
    onPerfilClick: () -> Unit,
    onLogout: () -> Unit,
    viewModel: HomeViewModelHilt = hiltViewModel()
) {
    val clases by viewModel.clases.collectAsState()
    val cargando by viewModel.cargando.collectAsState()
    val error by viewModel.error.collectAsState()

    JimnasioTheme {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(text = "Jimnasio") },
                    actions = {
                        TextButton(onClick = { viewModel.cerrarSesion(onLogout) }) {
                            Text(text = "Salir")
                        }
                        TextButton(onClick = onPerfilClick) {
                            Text(text = "Mi perfil")
                        }
                    }
                )
            },
            content = { padding ->
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(horizontal = 16.dp),
                ) {
                    item {
                        Text(
                            text = "Clases dirigidas",
                            style = MaterialTheme.typography.displayMedium,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                    }
                    when {
                        cargando && clases.isEmpty() -> item {
                            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                        }
                        error != null -> item {
                            Column {
                                Text(text = error.orEmpty(), color = MaterialTheme.colorScheme.error)
                                TextButton(onClick = { viewModel.cargarClases() }) {
                                    Text("Reintentar")
                                }
                            }
                        }
                        clases.isEmpty() -> item {
                            Text(text = "No hay clases disponibles.")
                        }
                    }
                    items(
                        items = clases,
                        key = { it.id }
                    ) { clase ->
                        TarjetaClase(clase = clase)
                    }
                }
            }
        )
    }
}

@Composable
private fun TarjetaClase(clase: ClaseGym) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = clase.etiqueta, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Text(text = clase.duracion, style = MaterialTheme.typography.labelLarge)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = clase.nombre, style = MaterialTheme.typography.titleLarge, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = clase.descripcion, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = "Intensidad: ${clase.intensidad}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(text = "Entrenador: ${clase.entrenador}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
