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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.jimnasio.app.domain.model.PantallaUsuarioData
import com.jimnasio.app.ui.theme.JimnasioTheme
import com.jimnasio.app.ui.viewmodel.PerfilViewModel
import dagger.hilt.android.lifecycle.HiltViewModel

@HiltViewModel
class PerfilViewModelHilt @javax.inject.Inject constructor(
    perfilRepository: com.jimnasio.app.domain.repository.PerfilRepository,
    authRepository: com.jimnasio.app.domain.repository.AuthRepository
) : PerfilViewModel(perfilRepository, authRepository)

@Composable
fun PerfilScreen(
    onHomeClick: () -> Unit,
    viewModel: PerfilViewModelHilt = hiltViewModel()
) {
    val estadoCargando by viewModel.cargando.collectAsState()
    val error by viewModel.error.collectAsState()
    val datos by viewModel.datos.collectAsState()

    JimnasioTheme {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(text = "Mi perfil") },
                    actions = {
                        TextButton(onClick = onHomeClick) { Text(text = "Inicio") }
                    }
                )
            },
            content = { padding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                ) {
                    val datosActuales = datos
                    when {
                        estadoCargando && datosActuales == null -> CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center)
                        )
                        error != null -> Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = error.orEmpty(), color = MaterialTheme.colorScheme.error)
                            TextButton(onClick = { viewModel.cargarPerfil() }) { Text("Reintentar") }
                        }
                        datosActuales != null -> PerfilContenido(datos = datosActuales)
                        else -> Text(text = "Cargando perfil...", modifier = Modifier.align(Alignment.Center))
                    }
                }
            }
        )
    }
}

/**
 * Una sola lista desplazable: anidar varias `LazyColumn` dentro de un `Column`
 * dejaba sin espacio a todo lo que iba después de la primera.
 */
@Composable
private fun PerfilContenido(datos: PantallaUsuarioData) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Text(text = datos.usuario.nombre, style = MaterialTheme.typography.displayMedium, modifier = Modifier.padding(bottom = 4.dp))
            Text(text = "${datos.usuario.nivel} • ${datos.usuario.ciudad}", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(bottom = 24.dp))
        }

        // Estadísticas
        items(items = datos.estadisticas, key = { it.id }) { stat ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = stat.etiqueta, style = MaterialTheme.typography.bodyMedium)
                Text(text = stat.valor, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
            }
        }

        // Objetivo mensual
        item {
            Card(
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 24.dp),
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
            Text(
                text = "Datos personales",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            )
        }

        // Datos personales
        items(items = datos.datosPersonales, key = { it.etiqueta }) { dato ->
            Row(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                Text(text = "${dato.icono}  ", style = MaterialTheme.typography.bodyMedium)
                Column {
                    Text(text = dato.etiqueta, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(text = dato.valor, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        // Membresía
        item {
            Card(
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 24.dp),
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
}
