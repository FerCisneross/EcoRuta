package com.example.ecoruta.feature.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ecoruta.core.datastore.AjustesUsuario
import com.example.ecoruta.core.model.TemaApp
import com.example.ecoruta.feature.auth.SessionState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AjustesScreen(
    session: SessionState,
    ajustes: AjustesUsuario,
    onCambiarTema: (TemaApp) -> Unit,
    onCambiarAlertas: (incidentes: Boolean?, saturacion: Boolean?, resumen: Boolean?) -> Unit,
    onSolicitarInicioSesion: () -> Unit,
    onCerrarSesion: () -> Unit,
    onRegresar: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Perfil y ajustes") },
                navigationIcon = {
                    IconButton(onClick = onRegresar) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Tarjeta de perfil y contador de reportes confirmados
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AccountCircle,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        when (session) {
                            is SessionState.Autenticado -> {
                                Text(
                                    text = session.usuario.nombre,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = session.usuario.correo,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Reportes confirmados: ${session.usuario.reportesConfirmados}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            else -> {
                                Text(
                                    text = "Modo invitado (solo lectura)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Inicia sesión para enviar y confirmar reportes.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Selector de Tema (Claro, Oscuro, Sistema)
            Text(
                text = "Apariencia",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TemaApp.entries.forEach { opcion ->
                    val etiqueta = when (opcion) {
                        TemaApp.CLARO -> "Claro"
                        TemaApp.OSCURO -> "Oscuro"
                        TemaApp.SISTEMA -> "Sistema"
                    }
                    FilterChip(
                        selected = ajustes.tema == opcion,
                        onClick = { onCambiarTema(opcion) },
                        label = { Text(etiqueta) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            HorizontalDivider()

            // Preferencias de Notificación
            Text(
                text = "Notificaciones",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )

            FilaSwitch(
                titulo = "Incidentes en mi ruta",
                subtitulo = "Alertas de retrasos, tren detenido o fallas",
                checked = ajustes.alertaIncidentes,
                onCheckedChange = { onCambiarAlertas(it, null, null) }
            )
            FilaSwitch(
                titulo = "Saturación alta a mi hora",
                subtitulo = "Aviso si tus estaciones habituales se llenan",
                checked = ajustes.alertaSaturacionMiHora,
                onCheckedChange = { onCambiarAlertas(null, it, null) }
            )
            FilaSwitch(
                titulo = "Resumen antes de salir",
                subtitulo = "Estado breve previo a tu horario guardado",
                checked = ajustes.alertaResumenAntesSalir,
                onCheckedChange = { onCambiarAlertas(null, null, it) }
            )

            HorizontalDivider()

            // Botón de cierre de sesión / inicio de sesión
            if (session is SessionState.Autenticado) {
                OutlinedButton(
                    onClick = onCerrarSesion,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Cerrar sesión")
                }
            } else {
                Button(
                    onClick = onSolicitarInicioSesion,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Iniciar sesión")
                }
            }
        }
    }
}

@Composable
private fun FilaSwitch(
    titulo: String,
    subtitulo: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = titulo, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = subtitulo,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}