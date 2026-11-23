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
    onCerrarSesionParaEntrar: () -> Unit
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
            // 1. Estado de sesión y control de rol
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
                                text = "Modo invitado (solo lectura)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Puedes consultar mapa y rutas. Inicia sesión con Google para reportar o confirmar alertas.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            TextButton(
                                onClick = onCerrarSesionParaEntrar,
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text("Iniciar sesión con Google")
                            }
                        }
                        else -> Unit
                    }
                }
            }

            Text(
                text = "Módulos del sistema",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )

            // 2. Accesos modulares (Lectura disponible para todos)
            TarjetaModulo(
                titulo = "Exploración y mapa",
                descripcion = "Consulta de ocupación, detalle de estación y comparar salidas.",
                icono = Icons.Outlined.Map,
                habilitado = true,
                etiquetaEstado = "Disponible",
                onClick = { mensajePrueba = "Módulo 2 (Exploración): acceso permitido." }
            )

            TarjetaModulo(
                titulo = "Mis rutas habituales",
                descripcion = "Registro y monitoreo de trayectos frecuentes.",
                icono = Icons.Outlined.AltRoute,
                habilitado = true,
                etiquetaEstado = "Disponible",
                onClick = { mensajePrueba = "Módulo 3 (Mis rutas): acceso permitido." }
            )

            // 3. Acción restringida para invitados (HU-01)
            TarjetaModulo(
                titulo = "Reportar y validar alertas",
                descripcion = if (session.puedeReportarYValidar) {
                    "Envía reportes en dos toques y valida alertas de la comunidad."
                } else {
                    "Requiere iniciar sesión con Google para evitar reportes falsos."
                },
                icono = Icons.Outlined.Campaign,
                habilitado = session.puedeReportarYValidar,
                etiquetaEstado = if (session.puedeReportarYValidar) "Habilitado" else "Solo usuarios",
                onClick = {
                    mensajePrueba = "Módulo 4 (Reportes): permiso de usuario verificado."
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
    habilitado: Boolean,
    etiquetaEstado: String,
    onClick: () -> Unit
) {
    OutlinedCard(
        onClick = onClick,
        enabled = habilitado,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icono,
                contentDescription = null,
                tint = if (habilitado) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.outline
                }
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
                color = if (habilitado) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.error
                }
            )
        }
    }
}