package com.example.agrosmart.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class ApiErrorDto(
    val codigo: String = "ERROR_RED",
    val mensaje: String = "No fue posible comunicarse con el servidor.",
    val detalle: String? = null,
)

@JsonClass(generateAdapter = true)
data class AuthRegisterRequest(
    val nombre: String,
    val telefono: String,
    val correo: String,
    val password: String,
    @Json(name = "vereda_id") val veredaId: String,
    val cultivos: List<String>,
    @Json(name = "consentimiento_ley_1581") val consentimientoLey1581: Boolean,
    @Json(name = "consentimiento_version") val consentimientoVersion: String,
)

@JsonClass(generateAdapter = true)
data class AuthLoginRequest(
    val identificador: String,
    val password: String,
)

@JsonClass(generateAdapter = true)
data class AuthResponse(
    val token: String,
    @Json(name = "refresh_token") val refreshToken: String? = null,
    val perfil: PerfilDto,
)

@JsonClass(generateAdapter = true)
data class PerfilDto(
    val id: String,
    val nombre: String,
    val telefono: String,
    val correo: String,
    @Json(name = "vereda_id") val veredaId: String,
    @Json(name = "vereda_nombre") val veredaNombre: String,
    val cultivos: List<String>,
    @Json(name = "updated_at") val updatedAt: Long,
)

@JsonClass(generateAdapter = true)
data class VeredaDto(
    val id: String,
    val nombre: String,
    val latitud: Double,
    val longitud: Double,
)

@JsonClass(generateAdapter = true)
data class SyncOperationDto(
    @Json(name = "op_id") val opId: String,
    val tipo: String,
    val entidad: String,
    @Json(name = "entidad_id") val entidadId: String,
    @Json(name = "creado_at") val creadoAt: Long,
    val payload: Map<String, Any?>,
)

@JsonClass(generateAdapter = true)
data class SyncPushRequest(
    val dispositivo: String,
    val operaciones: List<SyncOperationDto>,
)

@JsonClass(generateAdapter = true)
data class SyncPushResultItem(
    @Json(name = "op_id") val opId: String,
    val estado: String, // aplicada | duplicada | rechazada
    val error: String? = null,
)

@JsonClass(generateAdapter = true)
data class SyncPushResponse(
    val resultados: List<SyncPushResultItem>,
)

@JsonClass(generateAdapter = true)
data class SyncPullClimaDto(
    @Json(name = "vereda_id") val veredaId: String,
    @Json(name = "vereda_nombre") val veredaNombre: String,
    @Json(name = "temperatura_c") val temperaturaC: Double,
    @Json(name = "humedad_pct") val humedadPct: Int,
    @Json(name = "lluvia_48h_mm") val lluvia48hMm: Double,
    val nivel: String,
    val motivo: String,
    @Json(name = "pronostico_json") val pronosticoJson: String = "[]",
    @Json(name = "actualizado_at") val actualizadoAt: Long,
)

@JsonClass(generateAdapter = true)
data class SyncPullCasoMapaDto(
    val id: String,
    @Json(name = "vereda_id") val veredaId: String,
    @Json(name = "vereda_nombre") val veredaNombre: String,
    val latitud: Double,
    val longitud: Double,
    val enfermedad: String,
    val cultivo: String,
    val estado: String,
    @Json(name = "fecha_epoch_ms") val fechaEpochMs: Long,
)

@JsonClass(generateAdapter = true)
data class SyncPullCatalogoDto(
    val id: String,
    val tipo: String,
    val cultivo: String,
    val codigo: String,
    val titulo: String,
    val descripcion: String,
    @Json(name = "dosis_por_ha") val dosisPorHa: Double? = null,
    @Json(name = "dosis_por_planta") val dosisPorPlanta: Double? = null,
    val unidad: String = "",
    val fuente: String = "",
    @Json(name = "vigencia_hasta_epoch_ms") val vigenciaHastaEpochMs: Long = 0L,
    @Json(name = "es_ejemplo") val esEjemplo: Boolean = false,
    @Json(name = "updated_at") val updatedAt: Long = 0L,
)

@JsonClass(generateAdapter = true)
data class SyncPullEliminadoDto(
    val entidad: String,
    val id: String,
    @Json(name = "updated_at") val updatedAt: Long,
)

@JsonClass(generateAdapter = true)
data class SyncPullResponse(
    val cursor: String,
    val catalogos: List<SyncPullCatalogoDto> = emptyList(),
    val riesgos: List<SyncPullClimaDto> = emptyList(),
    val alertas: List<String> = emptyList(),
    @Json(name = "casos_mapa") val casosMapa: List<SyncPullCasoMapaDto> = emptyList(),
    val eliminados: List<SyncPullEliminadoDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class DispositivoRequest(
    @Json(name = "fcm_token") val fcmToken: String,
    val plataforma: String = "android",
)

@JsonClass(generateAdapter = true)
data class RacionCalculoRequest(
    @Json(name = "etapa_porcina") val etapaPorcina: String,
    @Json(name = "peso_promedio_kg") val pesoPromedioKg: Double,
    @Json(name = "cantidad_cerdos") val cantidadCerdos: Int,
    @Json(name = "insumo_disponible") val insumoDisponible: String,
)

@JsonClass(generateAdapter = true)
data class RacionCalculoResponse(
    @Json(name = "racion_diaria_kg_por_animal") val racionDiariaKgPorAnimal: Double,
    @Json(name = "total_diario_kg") val totalDiarioKg: Double,
    @Json(name = "frecuencia_comidas") val frecuenciaComidas: Int,
    val aguaLitrosDia: Double,
    val observaciones: String,
    val fuente: String,
)
