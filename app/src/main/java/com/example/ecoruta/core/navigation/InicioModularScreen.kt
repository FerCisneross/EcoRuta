package com.example.ecoruta.core.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AltRoute
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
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
    onIrAExplorar: () -> Unit,
    onIrAMisRutas: () -> Unit,
    onIrAReportar: () -> Unit,
    onIrAAlertas: () -> Unit,
    onIrAAjustes: () -> Unit,
    onSolicitarLoginParaReportar: () -> Unit
) {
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (session is SessionState.Autenticado) {
                Text(
                    text = "Hola, ${session.usuario.nombre}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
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
                onClick = onIrAExplorar
            )

            TarjetaModulo(
                titulo = "Mis rutas habituales",
                descripcion = "Registro y monitoreo de trayectos frecuentes.",
                icono = Icons.Outlined.AltRoute,
                etiquetaEstado = "Disponible",
                onClick = onIrAMisRutas
            )

            TarjetaModulo(
                titulo = "Reportar ocupación",
                descripcion = "Envía reportes en dos toques y agrega incidentes opcionales.",
                icono = Icons.Outlined.Campaign,
                etiquetaEstado = if (session.puedeReportarYValidar) "Habilitado" else "Requiere cuenta",
                onClick = {
                    if (session.puedeReportarYValidar) {
                        onIrAReportar()
                    } else {
                        onSolicitarLoginParaReportar()
                    }
                }
            )

            TarjetaModulo(
                titulo = "Alertas vigentes",
                descripcion = "Consulta reportes activos en tu ruta o en todo el sistema y valídalos.",
                icono = Icons.Outlined.Notifications,
                etiquetaEstado = "Disponible",
                onClick = onIrAAlertas
            )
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
