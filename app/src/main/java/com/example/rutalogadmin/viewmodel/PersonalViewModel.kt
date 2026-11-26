package com.example.rutalogadmin.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.rutalogadmin.data.remote.dto.AltaPersonalRequest
import com.example.rutalogadmin.data.remote.dto.PersonaDto
import com.example.rutalogadmin.data.repository.PersonalRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PersonalUiState(
    val cargando: Boolean = false,
    val personal: List<PersonaDto> = emptyList(),
    val rolesGestionables: List<String> = emptyList(),
    val zonas: List<String> = emptyList(),
    /** Rol que se está mirando (Couriers, Operadores o Administradores). */
    val rol: String = "courier",
    /** Alta en curso (el formulario espera la respuesta). */
    val guardando: Boolean = false,
    /** Id de la persona a la que se está dando de baja o reactivando. */
    val procesando: Int? = null,
    val mensaje: String? = null,
    val mensajeEsError: Boolean = false
) {
    val visibles: List<PersonaDto> get() = personal.filter { it.rol == rol }.sortedWith(compareBy({ !it.activo }, { it.nombre }))
}

/** Personal de la empresa: contratar (alta), despido o renuncia (baja) y recontratación. */
class PersonalViewModel(private val repositorio: PersonalRepository) : ViewModel() {

    private val _estado = MutableStateFlow(PersonalUiState())
    val estado: StateFlow<PersonalUiState> = _estado.asStateFlow()

    fun cargar() {
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true) }
            repositorio.personal()
                .onSuccess { r ->
                    _estado.update {
                        it.copy(
                            cargando = false,
                            personal = r.datos,
                            rolesGestionables = r.rolesGestionables,
                            zonas = r.zonas,
                            rol = if (it.rol in r.rolesGestionables) it.rol else r.rolesGestionables.firstOrNull() ?: "courier",
                            mensaje = if (it.mensajeEsError) null else it.mensaje
                        )
                    }
                }
                .onFailure { e -> _estado.update { it.copy(cargando = false, mensaje = e.message, mensajeEsError = true) } }
        }
    }

    fun elegirRol(rol: String) = _estado.update { it.copy(rol = rol) }

    fun limpiarMensaje() = _estado.update { it.copy(mensaje = null) }

    /** Contratación: [onListo] cierra el formulario solo si el servidor la aceptó. */
    fun alta(alta: AltaPersonalRequest, onListo: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            _estado.update { it.copy(guardando = true) }
            repositorio.alta(alta)
                .onSuccess { p ->
                    _estado.update {
                        it.copy(
                            guardando = false,
                            mensaje = if (p.reactivado == true) "${p.nombre} fue recontratado: ya puede volver a entrar."
                            else "${p.nombre} ya puede entrar a la app con ${p.correo}.",
                            mensajeEsError = false
                        )
                    }
                    onListo()
                    cargar()
                }
                .onFailure { e ->
                    _estado.update { it.copy(guardando = false) }
                    onError(e.message ?: "No se pudo registrar.")
                }
        }
    }

    /** Baja (despido o renuncia) o reactivación. */
    fun cambiarEstado(persona: PersonaDto, activo: Boolean) {
        viewModelScope.launch {
            _estado.update { it.copy(procesando = persona.id) }
            repositorio.cambiarEstado(persona.id, activo)
                .onSuccess { p ->
                    val liberados = p.recojosLiberados ?: 0
                    _estado.update {
                        it.copy(
                            procesando = null,
                            mensaje = when {
                                activo -> "${p.nombre} fue reactivado."
                                liberados > 0 -> "${p.nombre} fue dado de baja. Sus $liberados recojo(s) pendientes volvieron a Asignar."
                                else -> "${p.nombre} fue dado de baja: ya no puede entrar a la app."
                            },
                            mensajeEsError = false
                        )
                    }
                    cargar()
                }
                .onFailure { e -> _estado.update { it.copy(procesando = null, mensaje = e.message, mensajeEsError = true) } }
        }
    }

    fun limpiar() {
        _estado.value = PersonalUiState()
    }

    companion object {
        fun factory(repositorio: PersonalRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { PersonalViewModel(repositorio) }
        }
    }
}
