package com.example.ecoruta.core.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ecoruta.feature.auth.SessionState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InicioModularScreen(
    session: SessionState,
    onIrAAjustes: () -> Unit,
    onSolicitarLoginParaReportar: () -> Unit
) {
    var mensajePrueba by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("EcoRuta") },
                actions = {
                    IconButton(onClick = onIrAAjustes) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = "Perfil y ajustes"
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    when (session) {
                        is SessionState.Autenticado -> {
                            Text(
                                text = "Sesión activa: ${session.usuario.nombre}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Acceso completo habilitado (consulta, rutas y reportes).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        SessionState.Invitado -> {
                            Text(
                                text = "Modo invitado (funciones limitadas)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Consulta libre de estaciones y rutas. Inicia sesión solo cuando quieras enviar o validar un reporte.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        SessionState.Cargando -> Unit
                    }
                }
            }

            Text(
                text = "Módulos del sistema",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )

            TarjetaModulo(
                titulo = "Exploración y mapa",
                descripcion = "Consulta de ocupación, detalle de estación y comparar salidas.",
                icono = Icons.Outlined.Map,
                etiquetaEstado = "Disponible",
                onClick = { mensajePrueba = "Módulo 2 (Exploración): acceso libre." }
            )

            TarjetaModulo(
                titulo = "Mis rutas habituales",
                descripcion = "Registro y monitoreo de trayectos frecuentes.",
                icono = Icons.Outlined.AltRoute,
                etiquetaEstado = "Disponible",
                onClick = { mensajePrueba = "Módulo 3 (Mis rutas): acceso libre." }
            )

            TarjetaModulo(
                titulo = "Reportar y validar alertas",
                descripcion = "Envía reportes en dos toques y valida alertas de la comunidad.",
                icono = Icons.Outlined.Campaign,
                etiquetaEstado = if (session.puedeReportarYValidar) "Habilitado" else "Requiere cuenta",
                onClick = {
                    if (session.puedeReportarYValidar) {
                        mensajePrueba = "Módulo 4 (Reportes): permiso verificado, listo para reportar."
                    } else {
                        onSolicitarLoginParaReportar()
                    }
                }
            )

            if (mensajePrueba != null) {
                Text(
                    text = mensajePrueba!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun TarjetaModulo(
    titulo: String,
    descripcion: String,
    icono: ImageVector,
    etiquetaEstado: String,
    onClick: () -> Unit
) {
    OutlinedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icono,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titulo,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = descripcion,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = etiquetaEstado,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}