@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.jimnasio.app.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.jimnasio.app.domain.model.ClaseGym
import com.jimnasio.app.ui.theme.JimnasioTheme
import com.jimnasio.app.ui.viewmodel.HomeViewModel
import dagger.hilt.android.lifecycle.HiltViewModel

@HiltViewModel
class HomeViewModelHilt @javax.inject.Inject constructor(
    clasesRepository: com.jimnasio.app.domain.repository.ClasesRepository
) : HomeViewModel(clasesRepository)

@Composable
fun HomeScreen(
    onPerfilClick: () -> Unit,
    onLogout: () -> Unit,
    viewModel: HomeViewModelHilt = viewModel()
) {
    JimnasioTheme {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(text = "Jimnasio") },
                    actions = {
                        TextButton(onClick = onLogout) {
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
                    modifier = Modifier.fillMaxSize().padding(padding),
                ) {
                    item {
                        Text(
                            text = "Clases dirigidas",
                            style = MaterialTheme.typography.displayMedium,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                    }
                    items(
                        items = viewModel.clases,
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
