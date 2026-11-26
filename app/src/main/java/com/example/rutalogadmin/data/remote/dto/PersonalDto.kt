package com.example.rutalogadmin.data.remote.dto

/** Alguien del personal de RutaLog (courier, operador o administrador), tal como lo devuelve GET /api/personal. */
data class PersonaDto(
    val id: Int,
    val nombre: String,
    val correo: String,
    val rol: String,
    val activo: Boolean,
    val zona: String?,
    val placa: String?,
    val altaEn: String?,
    val bajaEn: String?,
    /** Envíos asignados que aún no se entregan ni devuelven. */
    val enviosEnCurso: Int = 0,
    /** Solo al dar de alta: true si se reactivó a alguien dado de baja (recontratación). */
    val reactivado: Boolean? = null,
    /** Solo al dar de baja a un courier: recojos que volvieron a "sin courier". */
    val recojosLiberados: Int? = null
)

data class PersonalResponse(
    val datos: List<PersonaDto>,
    /** Roles que quien consulta puede dar de alta o de baja (el operador, solo "courier"). */
    val rolesGestionables: List<String>,
    val zonas: List<String>
)

/** Alta de personal. Sin [clave], la persona entra con Google usando ese correo. */
data class AltaPersonalRequest(
    val nombre: String,
    val correo: String,
    val rol: String,
    val zona: String? = null,
    val placa: String? = null,
    val clave: String? = null
)

data class EstadoPersonalRequest(val activo: Boolean)
