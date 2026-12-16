@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.jimnasio.app.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import com.jimnasio.app.domain.model.PantallaUsuarioData
import com.jimnasio.app.ui.theme.JimnasioTheme
import com.jimnasio.app.ui.viewmodel.PerfilViewModel
import dagger.hilt.android.lifecycle.HiltViewModel

@HiltViewModel
class PerfilViewModelHilt @javax.inject.Inject constructor(
    perfilRepository: com.jimnasio.app.domain.repository.PerfilRepository
) : PerfilViewModel(perfilRepository)

@Composable
fun PerfilScreen(
    onHomeClick: () -> Unit,
    viewModel: PerfilViewModelHilt = viewModel()
) {
    JimnasioTheme {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(text = "Mi perfil") }
                )
            },
            content = { padding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                ) {
                    val estadoCargando = viewModel.cargando
                    val error = viewModel.error
                    val datos = viewModel.datos

                    if (estadoCargando) {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    } else if (error != null) {
                        Text(text = error, color = MaterialTheme.colorScheme.error)
                    } else if (datos != null) {
                        PerfilContenido(datos = datos)
                    } else {
                        Text(text = "Cargando perfil...")
                    }
                }
            }
        )
    }
}

@Composable
private fun PerfilContenido(datos: PantallaUsuarioData) {
    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = datos.usuario.nombre, style = MaterialTheme.typography.displayMedium, modifier = Modifier.padding(bottom = 4.dp))
        Text(text = "${datos.usuario.nivel} • ${datos.usuario.ciudad}", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(bottom = 24.dp))

        // Estadísticas
        LazyColumn(
            modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
        ) {
            items(items = datos.estadisticas, key = { it.id }) { stat ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = stat.etiqueta, style = MaterialTheme.typography.bodyMedium)
                    Text(text = stat.valor, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                }
            }
        }

        // Objetivo mensual
        Card(
            modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Objetivo mensual", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = "Días entrenados este mes", style = MaterialTheme.typography.bodyMedium)
                    Text(text = "${datos.objetivoMensual.diasMes} / ${datos.objetivoMensual.meta}", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                }
            }
        }

        // Datos personales
        Text(text = "Datos personales", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 8.dp))
        LazyColumn(
            modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
        ) {
            items(items = datos.datosPersonales, key = { it.etiqueta }) { dato ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                ) {
                    Text(text = "${dato.icono}  ", style = MaterialTheme.typography.bodyMedium)
                    Column {
                        Text(text = dato.etiqueta, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(text = dato.valor, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        // Membresía
        Card(
            modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Membresía", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = "Plan", style = MaterialTheme.typography.bodyMedium)
                    Text(text = datos.usuario.plan, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = "Estado de la cuota", style = MaterialTheme.typography.bodyMedium)
                    Text(text = datos.membresia.estadoCuota, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = "Próxima renovación", style = MaterialTheme.typography.bodyMedium)
                    Text(text = datos.membresia.proximaRenovacion, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}
