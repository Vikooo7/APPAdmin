package com.example.rutalogadmin.data.repository

import com.example.rutalogadmin.data.remote.ResultadoApi
import com.example.rutalogadmin.data.remote.api.ApiService
import com.example.rutalogadmin.data.remote.dto.AltaPersonalRequest
import com.example.rutalogadmin.data.remote.dto.EstadoPersonalRequest
import com.example.rutalogadmin.data.remote.dto.PersonaDto
import com.example.rutalogadmin.data.remote.dto.PersonalResponse
import com.example.rutalogadmin.data.remote.llamarApi

/**
 * Altas y bajas del personal (contratación, despido o renuncia). Se hacen en línea y no pasan por la
 * cola sin conexión: dar de baja a alguien tiene que valer de inmediato en el servidor.
 */
class PersonalRepository(private val api: ApiService) {

    suspend fun personal(): Result<PersonalResponse> = aResult(llamarApi { api.obtenerPersonal() })

    suspend fun alta(alta: AltaPersonalRequest): Result<PersonaDto> = aResult(llamarApi { api.altaPersonal(alta) })

    suspend fun cambiarEstado(id: Int, activo: Boolean): Result<PersonaDto> =
        aResult(llamarApi { api.cambiarEstadoPersonal(id, EstadoPersonalRequest(activo)) })

    private fun <T> aResult(r: ResultadoApi<T>): Result<T> = when (r) {
        is ResultadoApi.Exito -> Result.success(r.valor)
        is ResultadoApi.Rechazo -> Result.failure(Exception(r.mensaje))
        is ResultadoApi.Fallo -> Result.failure(
            Exception(if (r.sinConexion) "Sin conexión: las altas y bajas del personal se hacen en el servidor." else r.mensaje)
        )
    }
}
