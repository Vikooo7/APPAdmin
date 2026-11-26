package com.example.rutalogadmin.ui.screens

import androidx.compose.material.icons.filled.Badge
import com.example.rutalogadmin.ui.components.conteoAnimado
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AssignmentInd
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.rutalogadmin.model.Envio
import com.example.rutalogadmin.model.EstadoEnvio
import com.example.rutalogadmin.model.estadoEnvio
import com.example.rutalogadmin.model.sinCourier
import com.example.rutalogadmin.ui.components.AppScaffold
import com.example.rutalogadmin.ui.components.BannerDegradado
import com.example.rutalogadmin.ui.components.EstadoVacio
import com.example.rutalogadmin.ui.components.ItemCard
import com.example.rutalogadmin.ui.components.PestanaOperador
import com.example.rutalogadmin.ui.components.color
import com.example.rutalogadmin.ui.components.icono

/** Inicio del operador (panel de operaciones): resumen de los envíos guardados en Room y accesos a Envíos y Rutas. */
@Composable
fun HomeScreen(
    nombreUsuario: String,
    rol: String,
    envios: List<Envio>,
    rutasActivas: Int,
    onVerEstado: (EstadoEnvio?) -> Unit,
    onVerRutas: () -> Unit,
    onAsignar: () -> Unit,
    onFallidas: () -> Unit,
    esAdministrador: Boolean,
    onLiquidaciones: () -> Unit,
    onCredito: () -> Unit,
    /** Entregas de riesgo alto según ML-01 (null si aún no se calculó). */
    riesgoAlto: Int?,
    onRiesgo: () -> Unit,
    onTablero: () -> Unit,
    /** Altas y bajas del personal (el operador gestiona couriers; el administrador, a todos). */
    onPersonal: () -> Unit,
    onEnvio: (Envio) -> Unit,
    onPestana: (PestanaOperador) -> Unit,
    onCerrarSesion: () -> Unit
) {
    val porEstado = envios.groupingBy { it.estadoEnvio }.eachCount()
    val enCurso = envios.count { it.estadoEnvio.enCurso }
    val porAsignar = envios.filter { it.sinCourier }
    val porPagar = envios.count { it.pagoEstado == "POR_PAGAR" }
    val fallidas = porEstado[EstadoEnvio.FALLIDO] ?: 0

    AppScaffold(
        titulo = "Panel de operaciones",
        subtitulo = "$rol · $nombreUsuario",
        pestana = PestanaOperador.INICIO,
        onPestana = onPestana,
        onCerrarSesion = onCerrarSesion
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                BannerDegradado {
                    Text(
                        text = "Hola,",
                        color = Color.White.copy(alpha = 0.8f),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = nombreUsuario,
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Estadistica(envios.size, "Envíos", Modifier.weight(1f))
                        Estadistica(enCurso, "En curso", Modifier.weight(1f))
                        Estadistica(porAsignar.size, "Por asignar", Modifier.weight(1f))
                        Estadistica(porEstado[EstadoEnvio.ENTREGADO] ?: 0, "Entregados", Modifier.weight(1f))
                    }
                }
            }

            // Lo urgente primero: el operador ve de un vistazo qué necesita acción hoy.
            item {
                RequiereAtencion(
                    pendientes = listOfNotNull(
                        porAsignar.size.takeIf { it > 0 }?.let {
                            Pendiente(Icons.Default.AssignmentInd, if (it == 1) "1 envío sin courier" else "$it envíos sin courier", onAsignar)
                        },
                        riesgoAlto?.takeIf { it > 0 }?.let {
                            Pendiente(Icons.Default.Insights, if (it == 1) "1 entrega con riesgo alto" else "$it entregas con riesgo alto", onRiesgo)
                        },
                        fallidas.takeIf { it > 0 }?.let {
                            Pendiente(Icons.Default.ReportProblem, if (it == 1) "1 entrega fallida por reprogramar" else "$it entregas fallidas por reprogramar", onFallidas)
                        }
                    )
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    AccionRapida(
                        titulo = "Envíos",
                        subtitulo = "Filtra y actualiza estados",
                        icono = Icons.Default.Inventory,
                        color = MaterialTheme.colorScheme.primary,
                        onClick = { onVerEstado(null) },
                        modifier = Modifier.weight(1f)
                    )
                    AccionRapida(
                        titulo = "Rutas activas",
                        subtitulo = "$rutasActivas con carga en curso",
                        icono = Icons.Default.Map,
                        color = MaterialTheme.colorScheme.secondary,
                        onClick = onVerRutas,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    AccionRapida(
                        titulo = "Asignar",
                        subtitulo = "${porAsignar.size} sin courier",
                        icono = Icons.Default.AssignmentInd,
                        color = MaterialTheme.colorScheme.tertiary,
                        onClick = onAsignar,
                        modifier = Modifier.weight(1f)
                    )
                    AccionRapida(
                        titulo = "Entregas fallidas",
                        subtitulo = "$fallidas por reprogramar",
                        icono = Icons.Default.ReportProblem,
                        color = MaterialTheme.colorScheme.error,
                        onClick = onFallidas,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Fase BI y ML: ML-01 riesgo de entrega fallida (RF-O02).
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    AccionRapida(
                        titulo = "Riesgo de falla",
                        subtitulo = riesgoAlto?.let { "$it con riesgo alto · ML-01" } ?: "Avisa antes al destinatario · ML-01",
                        icono = Icons.Default.Insights,
                        color = MaterialTheme.colorScheme.error,
                        onClick = onRiesgo,
                        modifier = Modifier.weight(1f)
                    )
                    AccionRapida(
                        titulo = "Tablero",
                        subtitulo = "Indicadores vs semana anterior",
                        icono = Icons.Default.QueryStats,
                        color = MaterialTheme.colorScheme.primary,
                        onClick = onTablero,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Fase de pagos con Banco Andino.
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    AccionRapida(
                        titulo = "Liquidaciones",
                        subtitulo = if (porPagar > 0) "$porPagar envío(s) por pagar" else "Contraentrega a remitentes",
                        icono = Icons.Default.Payments,
                        color = MaterialTheme.colorScheme.primary,
                        onClick = onLiquidaciones,
                        modifier = Modifier.weight(1f)
                    )
                    if (esAdministrador) {
                        AccionRapida(
                            titulo = "Mi crédito",
                            subtitulo = "Furgoneta con Banco Andino",
                            icono = Icons.Default.AccountBalance,
                            color = MaterialTheme.colorScheme.secondary,
                            onClick = onCredito,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Personal: contratar y dar de baja a quienes usan la App Courier y la App Admin.
            item {
                AccionRapida(
                    titulo = "Personal",
                    subtitulo = if (esAdministrador) "Couriers, operadores y administradores" else "Contratar y dar de baja couriers",
                    icono = Icons.Default.Badge,
                    color = MaterialTheme.colorScheme.tertiary,
                    onClick = onPersonal,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(vertical = 8.dp)) {
                        Text(
                            text = "Envíos por estado",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                        EstadoEnvio.entries.forEach { estado ->
                            FilaEstado(
                                estado = estado,
                                cantidad = porEstado[estado] ?: 0,
                                total = envios.size,
                                onClick = { onVerEstado(estado) }
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Por asignar courier",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (porAsignar.isEmpty()) {
                item {
                    EstadoVacio(
                        icono = Icons.Default.TaskAlt,
                        titulo = "Todo asignado",
                        mensaje = "Todos los envíos abiertos tienen un courier."
                    )
                }
            }

            items(porAsignar.take(5), key = { it.id }) { envio ->
                ItemCard(envio = envio, onClick = { onEnvio(envio) })
            }
        }
    }
}

@Composable
private fun FilaEstado(
    estado: EstadoEnvio,
    cantidad: Int,
    total: Int,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(estado.color.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(estado.icono, contentDescription = null, tint = estado.color, modifier = Modifier.size(18.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = estado.etiqueta,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = cantidad.toString(),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { if (total == 0) 0f else cantidad / total.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(CircleShape),
                color = estado.color,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        }
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = "Ver ${estado.etiqueta.lowercase()}",
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun Estadistica(valor: Int, etiqueta: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = conteoAnimado(valor).toString(),
            color = Color.White,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = etiqueta,
            color = Color.White.copy(alpha = 0.75f),
            style = MaterialTheme.typography.labelMedium
        )
    }
}

@Composable
private fun AccionRapida(
    titulo: String,
    subtitulo: String,
    icono: ImageVector,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(color.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icono, contentDescription = null, tint = color)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = titulo,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitulo,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private data class Pendiente(val icono: ImageVector, val texto: String, val onClick: () -> Unit)

/** Lista corta con lo que necesita acción hoy; si no hay nada, lo dice. */
@Composable
private fun RequiereAtencion(pendientes: List<Pendiente>) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (pendientes.isEmpty()) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.errorContainer
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(vertical = 8.dp)) {
            Text(
                text = if (pendientes.isEmpty()) "Todo al día: no hay pendientes urgentes" else "Requiere atención",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = if (pendientes.isEmpty()) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
            pendientes.forEach { p ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = p.onClick)
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Icon(p.icono, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = p.texto,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        }
    }
}
