package com.example.ecoruta.feature.settings

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Perfil y ajustes") }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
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
                                    text = "Sin sesión iniciada",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Inicia sesión de forma opcional para sincronizar tus rutas con tu cuenta.",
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
                onCheckedChange = { activado ->
                    if (activado) solicitarPermisoSiFalta()
                    onCambiarAlertas(activado, null, null)
                }
                onCheckedChange = { onCambiarAlertas(it, null, null) }
            )
            FilaSwitch(
                titulo = "Saturación alta a mi hora",
                subtitulo = "Aviso si tus estaciones habituales se llenan",
                checked = ajustes.alertaSaturacionMiHora,
                onCheckedChange = { activado ->
                    if (activado) solicitarPermisoSiFalta()
                    onCambiarAlertas(null, activado, null)
                }
                onCheckedChange = { onCambiarAlertas(null, it, null) }
            )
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
                    Text("Probar alerta ahora")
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

            HorizontalDivider()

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
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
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
}
