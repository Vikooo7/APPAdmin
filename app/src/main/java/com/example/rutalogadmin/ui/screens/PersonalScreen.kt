package com.example.rutalogadmin.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PersonOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.rutalogadmin.data.remote.dto.AltaPersonalRequest
import com.example.rutalogadmin.data.remote.dto.PersonaDto
import com.example.rutalogadmin.ui.components.AppScaffold
import com.example.rutalogadmin.ui.components.EstadoVacio
import com.example.rutalogadmin.ui.components.InputField
import com.example.rutalogadmin.ui.components.MensajeError
import com.example.rutalogadmin.ui.components.MensajeInfo
import com.example.rutalogadmin.ui.components.iniciales
import com.example.rutalogadmin.ui.theme.RojoRuta
import com.example.rutalogadmin.viewmodel.PersonalUiState

private val NOMBRE_ROL = mapOf("courier" to "Couriers", "operador" to "Operadores", "administrador" to "Administradores")
private val NOMBRE_ROL_SINGULAR = mapOf("courier" to "Courier", "operador" to "Operador", "administrador" to "Administrador")

/**
 * Personal de RutaLog: quién puede entrar a la App Courier y a la App Admin. Contratar = alta;
 * despido o renuncia = baja (la persona ya no puede entrar; su historial se conserva). El operador
 * gestiona couriers; el administrador, a todo el personal.
 */
@Composable
fun PersonalScreen(
    estado: PersonalUiState,
    onCargar: () -> Unit,
    onElegirRol: (String) -> Unit,
    onAlta: (AltaPersonalRequest, onListo: () -> Unit, onError: (String) -> Unit) -> Unit,
    onCambiarEstado: (PersonaDto, Boolean) -> Unit,
    onVolver: () -> Unit
) {
    var formulario by remember { mutableStateOf(false) }
    var confirmarBaja by remember { mutableStateOf<PersonaDto?>(null) }
    LaunchedEffect(Unit) { onCargar() }

    AppScaffold(titulo = "Personal", subtitulo = "Altas y bajas de quienes usan las apps", onVolver = onVolver) {
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (estado.rolesGestionables.size > 1) {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            estado.rolesGestionables.forEach { rol ->
                                FilterChip(
                                    selected = estado.rol == rol,
                                    colors = chipAzul(),
                                    onClick = { onElegirRol(rol) },
                                    label = { Text(NOMBRE_ROL[rol] ?: rol) }
                                )
                            }
                        }
                    }
                }
                estado.mensaje?.let { m ->
                    item { if (estado.mensajeEsError) MensajeError(texto = m) else MensajeInfo(texto = m) }
                }
                if (estado.cargando && estado.personal.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                } else if (estado.visibles.isEmpty()) {
                    item {
                        EstadoVacio(
                            icono = Icons.Default.Badge,
                            titulo = "Sin ${NOMBRE_ROL[estado.rol]?.lowercase() ?: "personal"}",
                            mensaje = "Toca Contratar para dar de alta a la primera persona."
                        )
                    }
                }
                items(estado.visibles, key = { it.id }) { persona ->
                    TarjetaPersona(
                        persona = persona,
                        procesando = estado.procesando == persona.id,
                        onBaja = { confirmarBaja = persona },
                        onReactivar = { onCambiarEstado(persona, true) }
                    )
                }
            }
            if (estado.rolesGestionables.isNotEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = { formulario = true },
                    icon = { Icon(Icons.Default.PersonAdd, contentDescription = null) },
                    text = { Text("Contratar") },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp)
                )
            }
        }
    }

    confirmarBaja?.let { persona ->
        AlertDialog(
            onDismissRequest = { confirmarBaja = null },
            icon = { Icon(Icons.Default.PersonOff, contentDescription = null) },
            title = { Text("¿Dar de baja a ${persona.nombre}?") },
            text = {
                Text(
                    buildString {
                        append("Ya no podrá entrar a la ")
                        append(if (persona.rol == "courier") "App Courier" else "App Admin")
                        append(" y su sesión abierta se cerrará. Su historial se conserva y podrás reactivarlo si vuelve.")
                        if (persona.rol == "courier") {
                            append("\n\nSus recojos pendientes volverán a Asignar. Si tiene carga en su poder, primero debe entregarla o devolverla.")
                        }
                    }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmarBaja = null
                    onCambiarEstado(persona, false)
                }) { Text("Dar de baja", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { confirmarBaja = null }) { Text("Cancelar") } }
        )
    }

    if (formulario) {
        FormularioAlta(
            roles = estado.rolesGestionables,
            rolInicial = estado.rol,
            zonas = estado.zonas,
            guardando = estado.guardando,
            onCancelar = { formulario = false },
            onGuardar = { alta, onError -> onAlta(alta, { formulario = false }, onError) }
        )
    }
}

@Composable
private fun TarjetaPersona(persona: PersonaDto, procesando: Boolean, onBaja: () -> Unit, onReactivar: () -> Unit) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .alpha(if (persona.activo) 1f else 0.45f)
                    .clip(CircleShape)
                    .background(RojoRuta),
                contentAlignment = Alignment.Center
            ) {
                Text(iniciales(persona.nombre), color = Color.White, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(persona.nombre, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(persona.correo, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (persona.rol == "courier") {
                    Text(
                        listOfNotNull(persona.zona, persona.placa, "${persona.enviosEnCurso} envío(s) en curso").joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    color = if (persona.activo) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        if (persona.activo) "Activo" else "De baja",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (persona.activo) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                    )
                }
            }
            if (procesando) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
            } else if (persona.activo) {
                OutlinedButton(
                    onClick = onBaja,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text("Dar de baja") }
            } else {
                OutlinedButton(onClick = onReactivar) { Text("Reactivar") }
            }
        }
    }
}

/** Formulario de contratación. La contraseña inicial es opcional: sin ella, la persona entra con Google. */
@Composable
private fun FormularioAlta(
    roles: List<String>,
    rolInicial: String,
    zonas: List<String>,
    guardando: Boolean,
    onCancelar: () -> Unit,
    onGuardar: (AltaPersonalRequest, onError: (String) -> Unit) -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var rol by remember { mutableStateOf(if (rolInicial in roles) rolInicial else roles.first()) }
    var zona by remember { mutableStateOf<String?>(null) }
    var placa by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = { if (!guardando) onCancelar() },
        icon = { Icon(Icons.Default.PersonAdd, contentDescription = null) },
        title = { Text("Contratar") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (roles.size > 1) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        roles.forEach { r ->
                            FilterChip(selected = rol == r, onClick = { rol = r }, label = { Text(NOMBRE_ROL_SINGULAR[r] ?: r) }, colors = chipAzul())
                        }
                    }
                }
                InputField(nombre, { nombre = it; error = null }, "Nombre completo", Icons.Default.Person,
                    mayusculas = KeyboardCapitalization.Words)
                InputField(correo, { correo = it.trim(); error = null }, "Correo", Icons.Default.Email,
                    tipoTeclado = KeyboardType.Email,
                    textoAyuda = "Si es una cuenta de Google, podrá entrar con el botón de Google.")
                if (rol == "courier") {
                    Text("Zona de reparto", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        zonas.forEach { z -> FilterChip(selected = zona == z, onClick = { zona = z; error = null }, label = { Text(z) }, colors = chipAzul()) }
                    }
                    InputField(placa, { placa = it.uppercase().take(8); error = null }, "Placa del vehículo", Icons.Default.DirectionsCar,
                        mayusculas = KeyboardCapitalization.Characters, textoAyuda = "Por ejemplo ABC-123")
                }
                InputField(clave, { clave = it; error = null }, "Contraseña inicial (opcional)", Icons.Default.Lock,
                    esClave = true, accionIme = androidx.compose.ui.text.input.ImeAction.Done,
                    textoAyuda = "Déjala vacía para que entre solo con Google. Si la pones: 8 caracteres o más, con letras y números.")
                error?.let { MensajeError(texto = it) }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !guardando,
                onClick = {
                    error = when {
                        nombre.isBlank() || correo.isBlank() -> "Completa el nombre y el correo."
                        rol == "courier" && zona == null -> "Elige la zona de reparto."
                        rol == "courier" && placa.isBlank() -> "Ingresa la placa del vehículo."
                        else -> null
                    }
                    if (error == null) {
                        onGuardar(
                            AltaPersonalRequest(
                                nombre = nombre.trim(),
                                correo = correo.trim(),
                                rol = rol,
                                zona = zona.takeIf { rol == "courier" },
                                placa = placa.trim().takeIf { rol == "courier" },
                                clave = clave.takeIf { it.isNotBlank() }
                            )
                        ) { mensaje -> error = mensaje }
                    }
                }
            ) {
                if (guardando) CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                else Text("Contratar")
            }
        },
        dismissButton = { TextButton(enabled = !guardando, onClick = onCancelar) { Text("Cancelar") } }
    )
}

/** Filtro elegido en azul de la marca, como la pestaña activa del menú. */
@Composable
private fun chipAzul() = FilterChipDefaults.filterChipColors(
    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
)
