package com.example.ecoruta.feature.settings

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ecoruta.core.datastore.AjustesUsuario
import com.example.ecoruta.core.model.TemaApp
import com.example.ecoruta.feature.auth.SessionState
import com.example.ecoruta.ui.components.TarjetaSenaletica

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AjustesScreen(
    session: SessionState,
    ajustes: AjustesUsuario,
    tienePermisoNotificaciones: () -> Boolean,
    mensajeNotificacion: String?,
    onCambiarTema: (TemaApp) -> Unit,
    onCambiarAlertas: (incidentes: Boolean?, saturacion: Boolean?, resumen: Boolean?) -> Unit,
    onProbarAlertaAhora: () -> Unit,
    onPermisoNotificacionesDenegado: () -> Unit,
    onSolicitarInicioSesion: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    var probarAlConcederPermiso by remember { mutableStateOf(false) }

    val permisoNotificacionesLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        val ejecutarPrueba = probarAlConcederPermiso
        probarAlConcederPermiso = false
        if (concedido) {
            if (ejecutarPrueba) {
                onProbarAlertaAhora()
            }
        } else {
            onPermisoNotificacionesDenegado()
        }
    }

    fun solicitarPermisoSiFalta(ejecutarPruebaDespues: Boolean = false): Boolean {
        if (tienePermisoNotificaciones()) return true
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            probarAlConcederPermiso = ejecutarPruebaDespues
            permisoNotificacionesLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            return false
        }
        return true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TopAppBar(
            title = {
                Text(
                    text = "Perfil y ajustes",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background
            )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TarjetaSenaletica(colorBarraLateral = MaterialTheme.colorScheme.primary) {
                Row(verticalAlignment = Alignment.CenterVertically) {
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
                                    style = MaterialTheme.typography.titleMedium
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
                                    text = "Sin sesión iniciada",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "Inicia sesión de forma opcional para sincronizar tus rutas con tu cuenta.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            TarjetaSenaletica(colorBarraLateral = MaterialTheme.colorScheme.secondary) {
                Text(
                    text = "Apariencia",
                    style = MaterialTheme.typography.titleSmall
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
                            label = { Text(etiqueta, fontWeight = FontWeight.Bold) },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            TarjetaSenaletica(colorBarraLateral = MaterialTheme.colorScheme.tertiary) {
                Text(
                    text = "Notificaciones",
                    style = MaterialTheme.typography.titleSmall
                )

                FilaSwitch(
                    titulo = "Incidentes en mi ruta",
                    subtitulo = "Alertas de retrasos, tren detenido o fallas",
                    checked = ajustes.alertaIncidentes,
                    onCheckedChange = { activado ->
                        if (activado) solicitarPermisoSiFalta()
                        onCambiarAlertas(activado, null, null)
                    }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                FilaSwitch(
                    titulo = "Saturación alta a mi hora",
                    subtitulo = "Aviso si tus estaciones habituales se llenan",
                    checked = ajustes.alertaSaturacionMiHora,
                    onCheckedChange = { activado ->
                        if (activado) solicitarPermisoSiFalta()
                        onCambiarAlertas(null, activado, null)
                    }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                FilaSwitch(
                    titulo = "Resumen antes de salir",
                    subtitulo = "Estado breve previo a tu horario guardado",
                    checked = ajustes.alertaResumenAntesSalir,
                    onCheckedChange = { activado ->
                        if (activado) solicitarPermisoSiFalta()
                        onCambiarAlertas(null, null, activado)
                    }
                )

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(
                        onClick = {
                            if (solicitarPermisoSiFalta(ejecutarPruebaDespues = true)) {
                                onProbarAlertaAhora()
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.NotificationsActive,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("PROBAR ALERTA AHORA", fontWeight = FontWeight.ExtraBold)
                    }

                    if (mensajeNotificacion != null) {
                        Text(
                            text = mensajeNotificacion,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                    }
                }
            }

            if (session is SessionState.Autenticado) {
                OutlinedButton(
                    onClick = onCerrarSesion,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("CERRAR SESIÓN", fontWeight = FontWeight.ExtraBold)
                }
            } else {
                Button(
                    onClick = onSolicitarInicioSesion,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("INICIAR SESIÓN", fontWeight = FontWeight.ExtraBold)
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
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
        ) {
            Text(
                text = titulo,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitulo,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
