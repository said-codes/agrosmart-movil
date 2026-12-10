package com.example.agrosmart.data.sync

import android.os.Build
import com.example.agrosmart.core.AppConstants
import com.example.agrosmart.core.CurumaniCatalogos
import com.example.agrosmart.data.local.AgroSmartDao
import com.example.agrosmart.data.local.CacheClimaEntity
import com.example.agrosmart.data.local.CasoMapaEntity
import com.example.agrosmart.data.local.CatalogoEntity
import com.example.agrosmart.data.local.ColaSyncEntity
import com.example.agrosmart.data.local.MetaSyncEntity
import com.example.agrosmart.data.remote.AgroSmartApiService
import com.example.agrosmart.data.remote.ApiClientFactory
import com.example.agrosmart.data.remote.SyncOperationDto
import com.example.agrosmart.data.remote.SyncPullResponse
import com.example.agrosmart.data.remote.SyncPushRequest
import com.example.agrosmart.data.remote.SyncPushResponse
import com.squareup.moshi.Types

sealed class SyncOperation(
    open val opId: String,
    open val entidad: String,
    open val entidadId: String,
    open val creadoAt: Long,
    open val payload: Map<String, Any?>,
) {
    abstract val tipo: String

    data class CreateOperation(
        override val opId: String,
        override val entidad: String,
        override val entidadId: String,
        override val creadoAt: Long,
        override val payload: Map<String, Any?>,
    ) : SyncOperation(opId, entidad, entidadId, creadoAt, payload) {
        override val tipo: String = "CREATE"
    }

    data class UpdateOperation(
        override val opId: String,
        override val entidad: String,
        override val entidadId: String,
        override val creadoAt: Long,
        override val payload: Map<String, Any?>,
    ) : SyncOperation(opId, entidad, entidadId, creadoAt, payload) {
        override val tipo: String = "UPDATE"
    }

    data class DeleteOperation(
        override val opId: String,
        override val entidad: String,
        override val entidadId: String,
        override val creadoAt: Long,
        override val payload: Map<String, Any?>,
    ) : SyncOperation(opId, entidad, entidadId, creadoAt, payload) {
        override val tipo: String = "DELETE"
    }

    fun toDto(): SyncOperationDto = SyncOperationDto(
        opId = opId,
        tipo = tipo,
        entidad = entidad,
        entidadId = entidadId,
        creadoAt = creadoAt,
        payload = payload,
    )

    companion object {
        private val mapType = Types.newParameterizedType(
            Map::class.java,
            String::class.java,
            Any::class.java,
        )
        private val mapAdapter = ApiClientFactory.moshi.adapter<Map<String, Any?>>(mapType)

        fun fromEntity(entity: ColaSyncEntity): SyncOperation {
            val payloadMap = try {
                mapAdapter.fromJson(entity.payloadJson) ?: emptyMap()
            } catch (_: Exception) {
                emptyMap()
            }
            return when (entity.tipo.uppercase()) {
                "UPDATE" -> UpdateOperation(entity.opId, entity.entidad, entity.entidadId, entity.creadoAt, payloadMap)
                "DELETE" -> DeleteOperation(entity.opId, entity.entidad, entity.entidadId, entity.creadoAt, payloadMap)
                else -> CreateOperation(entity.opId, entity.entidad, entity.entidadId, entity.creadoAt, payloadMap)
            }
        }
    }
}

interface SyncGateway {
    suspend fun push(request: SyncPushRequest): Result<SyncPushResponse>
    suspend fun pull(cursor: String?): Result<SyncPullResponse>
}

class RetrofitSyncGateway(private val api: AgroSmartApiService) : SyncGateway {
    override suspend fun push(request: SyncPushRequest): Result<SyncPushResponse> = try {
        val response = api.syncPush(request)
        if (response.isSuccessful && response.body() != null) {
            Result.success(response.body()!!)
        } else {
            val err = ApiClientFactory.parseError(response.errorBody()?.string())
            Result.failure(IllegalStateException("${err.codigo}: ${err.mensaje}"))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun pull(cursor: String?): Result<SyncPullResponse> = try {
        val response = api.syncPull(cursor)
        if (response.isSuccessful && response.body() != null) {
            Result.success(response.body()!!)
        } else {
            val err = ApiClientFactory.parseError(response.errorBody()?.string())
            Result.failure(IllegalStateException("${err.codigo}: ${err.mensaje}"))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }
}

data class SyncRunSummary(
    val enviadas: Int = 0,
    val aplicadas: Int = 0,
    val duplicadas: Int = 0,
    val rechazadas: Int = 0,
    val conflictoAviso: String? = null,
    val errorGeneral: String? = null,
)

class SyncService(
    private val dao: AgroSmartDao,
    private val gateway: SyncGateway,
) {
    suspend fun runFullSync(dispositivo: String = "${Build.MANUFACTURER} ${Build.MODEL}"): SyncRunSummary {
        var totalEnviadas = 0
        var totalAplicadas = 0
        var totalDuplicadas = 0
        var totalRechazadas = 0

        // Push in batches <= 50 ordered by creadoAt
        while (true) {
            val batch = dao.getPendingSyncBatch(
                limit = AppConstants.SYNC_BATCH_SIZE,
                maxIntentos = AppConstants.MAX_SYNC_RETRIES,
            )
            if (batch.isEmpty()) break

            val operations = batch.map { SyncOperation.fromEntity(it).toDto() }
            val pushResult = gateway.push(SyncPushRequest(dispositivo = dispositivo, operaciones = operations))
            if (pushResult.isFailure) {
                val msg = pushResult.exceptionOrNull()?.message ?: "Error de red al sincronizar"
                batch.forEach { item ->
                    dao.updateColaSyncEstado(
                        opId = item.opId,
                        estado = AppConstants.SYNC_RECHAZADA,
                        intentos = item.intentos + 1,
                        error = msg,
                    )
                }
                return SyncRunSummary(
                    enviadas = totalEnviadas,
                    aplicadas = totalAplicadas,
                    duplicadas = totalDuplicadas,
                    rechazadas = batch.size,
                    errorGeneral = msg,
                )
            }

            totalEnviadas += batch.size
            val resultsByOp = pushResult.getOrThrow().resultados.associateBy { it.opId }
            batch.forEach { item ->
                val res = resultsByOp[item.opId]
                when (res?.estado) {
                    "aplicada" -> {
                        dao.updateColaSyncEstado(item.opId, AppConstants.SYNC_APLICADA, item.intentos, null)
                        totalAplicadas++
                    }
                    "duplicada" -> {
                        // Idempotent: mark applied without retrying
                        dao.updateColaSyncEstado(item.opId, AppConstants.SYNC_APLICADA, item.intentos, null)
                        totalDuplicadas++
                    }
                    else -> {
                        val err = res?.error ?: "Operación rechazada por el servidor"
                        dao.updateColaSyncEstado(item.opId, AppConstants.SYNC_RECHAZADA, item.intentos + 1, err)
                        totalRechazadas++
                    }
                }
            }
            if (batch.size < AppConstants.SYNC_BATCH_SIZE) break
        }

        // Pull updates from cursor
        val cursor = dao.getMetaValue("cursor")
        val pullResult = gateway.pull(cursor)
        var conflictoAviso: String? = null
        if (pullResult.isSuccess) {
            val pull = pullResult.getOrThrow()
            if (pull.catalogos.isNotEmpty()) {
                dao.upsertCatalogo(
                    pull.catalogos.map {
                        CatalogoEntity(
                            id = it.id,
                            tipo = it.tipo,
                            cultivo = it.cultivo,
                            codigo = it.codigo,
                            titulo = it.titulo,
                            descripcion = it.descripcion,
                            dosisPorHa = it.dosisPorHa,
                            dosisPorPlanta = it.dosisPorPlanta,
                            unidad = it.unidad,
                            fuente = it.fuente,
                            vigenciaHastaEpochMs = it.vigenciaHastaEpochMs,
                            esEjemplo = it.esEjemplo,
                            updatedAt = it.updatedAt,
                        )
                    }
                )
            }
            if (pull.riesgos.isNotEmpty()) {
                dao.upsertAllClima(
                    pull.riesgos.map {
                        CacheClimaEntity(
                            veredaId = it.veredaId,
                            veredaNombre = it.veredaNombre,
                            temperaturaC = it.temperaturaC,
                            humedadPct = it.humedadPct,
                            lluvia48hMm = it.lluvia48hMm,
                            nivel = it.nivel,
                            motivo = it.motivo,
                            pronosticoJson = it.pronosticoJson,
                            actualizadoAt = it.actualizadoAt,
                        )
                    }
                )
            }
            if (pull.casosMapa.isNotEmpty()) {
                dao.upsertCasosMapa(
                    pull.casosMapa.map {
                        CasoMapaEntity(
                            id = it.id,
                            veredaId = it.veredaId,
                            veredaNombre = it.veredaNombre,
                            latitud = it.latitud,
                            longitud = it.longitud,
                            enfermedad = it.enfermedad,
                            cultivo = it.cultivo,
                            estado = it.estado,
                            fechaEpochMs = it.fechaEpochMs,
                        )
                    }
                )
            }
            // Conflict resolution notice if server eliminated a locally modified entity newer/older
            pull.eliminados.forEach { del ->
                if (del.entidad == "lote") {
                    val local = dao.getLoteById(del.id)
                    if (local != null && del.updatedAt > local.updatedAt) {
                        dao.markLoteDeleted(del.id, del.updatedAt, AppConstants.SYNC_APLICADA)
                        conflictoAviso = "Un cambio del servidor actualizó el lote ${local.nombre} por fecha más reciente."
                    }
                } else if (del.entidad == "insumo") {
                    val local = dao.getInsumoById(del.id)
                    if (local != null && del.updatedAt > local.updatedAt) {
                        dao.markInsumoDeleted(del.id, del.updatedAt, AppConstants.SYNC_APLICADA)
                        conflictoAviso = "Un cambio del servidor actualizó el insumo ${local.nombre} por fecha más reciente."
                    }
                }
            }
            dao.setMetaValue(MetaSyncEntity("cursor", pull.cursor))
            dao.setMetaValue(MetaSyncEntity("last_sync_at", System.currentTimeMillis().toString()))
            if (conflictoAviso != null) {
                dao.setMetaValue(MetaSyncEntity("last_conflict_notice", conflictoAviso))
            }
        }

        return SyncRunSummary(
            enviadas = totalEnviadas,
            aplicadas = totalAplicadas,
            duplicadas = totalDuplicadas,
            rechazadas = totalRechazadas,
            conflictoAviso = conflictoAviso,
        )
    }

    suspend fun seedInitialOfflineCatalogIfNeeded() {
        if (dao.countCatalogo() > 0) return
        val now = System.currentTimeMillis()
        val yearLater = now + 365L * 24 * 60 * 60 * 1000
        val expiredPast = now - 15L * 24 * 60 * 60 * 1000

        dao.upsertCatalogo(
            listOf(
                CatalogoEntity(
                    id = "cat-enf-moniliasis",
                    tipo = "enfermedad",
                    cultivo = AppConstants.CULTIVO_CACAO,
                    codigo = AppConstants.ENFERMEDAD_MONILIASIS,
                    titulo = "Moniliasis del cacao",
                    descripcion = "Retire semanalmente mazorcas afectadas antes de que esporulen, entiérrelas o cúbralas con hojarasca, reduzca sombra excesiva y mejore drenaje.",
                    dosisPorHa = null,
                    dosisPorPlanta = null,
                    unidad = "",
                    fuente = "Guía Agrosavia / Fedecacao (demo local)",
                    vigenciaHastaEpochMs = yearLater,
                    esEjemplo = true,
                    updatedAt = now,
                ),
                CatalogoEntity(
                    id = "cat-enf-sigatoka",
                    tipo = "enfermedad",
                    cultivo = AppConstants.CULTIVO_PLATANO,
                    codigo = AppConstants.ENFERMEDAD_SIGATOKA,
                    titulo = "Sigatoka negra del plátano",
                    descripcion = "Realice deshoje sanitario (cirugía foliar) retirando tejido necrótico, mejore aireación del cultivo y evite encharcamientos.",
                    dosisPorHa = null,
                    dosisPorPlanta = null,
                    unidad = "",
                    fuente = "Guía ICA Plátano (demo local)",
                    vigenciaHastaEpochMs = yearLater,
                    esEjemplo = true,
                    updatedAt = now,
                ),
                CatalogoEntity(
                    id = "cat-dosis-cobre",
                    tipo = "dosis",
                    cultivo = AppConstants.CULTIVO_CACAO,
                    codigo = "oxicloruro_cobre",
                    titulo = "Oxicloruro de Cobre 50% WP",
                    descripcion = "Aplicación preventiva dirigida a mazorcas sanas tras remoción sanitaria.",
                    dosisPorHa = 2.0,
                    dosisPorPlanta = 0.0025,
                    unidad = "kg",
                    fuente = "Tabla ICA / Fedecacao · ${AppConstants.DEMO_BADGE}",
                    vigenciaHastaEpochMs = yearLater,
                    esEjemplo = true,
                    updatedAt = now,
                ),
                CatalogoEntity(
                    id = "cat-dosis-mancozeb",
                    tipo = "dosis",
                    cultivo = AppConstants.CULTIVO_PLATANO,
                    codigo = "mancozeb_wp",
                    titulo = "Mancozeb 80% WP (rotación)",
                    descripcion = "Control foliar preventivo en época lluviosa para Sigatoka negra.",
                    dosisPorHa = 1.8,
                    dosisPorPlanta = 0.0015,
                    unidad = "kg",
                    fuente = "Tabla ICA Musáceas · ${AppConstants.DEMO_BADGE}",
                    vigenciaHastaEpochMs = yearLater,
                    esEjemplo = true,
                    updatedAt = now,
                ),
                CatalogoEntity(
                    id = "cat-dosis-vencida",
                    tipo = "dosis",
                    cultivo = AppConstants.CULTIVO_CACAO,
                    codigo = "triadimefon_legacy",
                    titulo = "Esquema técnico vencido (referencia)",
                    descripcion = "Tabla pendiente de renovación agronómica.",
                    dosisPorHa = 0.5,
                    dosisPorPlanta = null,
                    unidad = "L",
                    fuente = "Circular 2023 (Vencida)",
                    vigenciaHastaEpochMs = expiredPast,
                    esEjemplo = true,
                    updatedAt = now,
                ),
                CatalogoEntity(
                    id = "cat-contacto-umata",
                    tipo = "contacto",
                    cultivo = "general",
                    codigo = "umata_curumani",
                    titulo = "Técnico Agrícola Curumaní (UMATA)",
                    descripcion = "573001234567",
                    dosisPorHa = null,
                    dosisPorPlanta = null,
                    unidad = "",
                    fuente = AppConstants.DEMO_BADGE,
                    vigenciaHastaEpochMs = yearLater,
                    esEjemplo = true,
                    updatedAt = now,
                ),
            )
        )

        val climaSeed = CurumaniCatalogos.veredas.mapIndexed { idx, v ->
            val (nivel, lluvia, hum, temp, motivo) = when (idx % 3) {
                0 -> Quintet("alto", 42.5, 88, 29.4, "Lluvia acumulada 48h alta y humedad >85% favorecen esporulación.")
                1 -> Quintet("medio", 18.0, 79, 30.8, "Humedad nocturna moderada; revisar focos en mazorcas y hojas bajeras.")
                else -> Quintet("bajo", 4.2, 68, 32.1, "Baja precipitación reciente; mantener monitoreo semanal preventivo.")
            }
            val pronostico = """[
                {"dia":"Hoy","temp":$temp,"lluviaMm":$lluvia,"nivel":"$nivel"},
                {"dia":"Mañana","temp":${temp - 0.6},"lluviaMm":${(lluvia * 0.8).toInt()},"nivel":"$nivel"},
                {"dia":"Día 3","temp":${temp + 0.4},"lluviaMm":12,"nivel":"medio"},
                {"dia":"Día 4","temp":${temp + 0.9},"lluviaMm":6,"nivel":"bajo"}
            ]"""
            CacheClimaEntity(
                veredaId = v.id,
                veredaNombre = v.nombre,
                temperaturaC = temp,
                humedadPct = hum,
                lluvia48hMm = lluvia,
                nivel = nivel,
                motivo = "$motivo ${AppConstants.DEMO_BADGE}",
                pronosticoJson = pronostico,
                actualizadoAt = now - 35 * 60 * 1000L,
            )
        }
        dao.upsertAllClima(climaSeed)

        // Seed community map cases distinguishing reportados vs confirmados (RN-11)
        dao.upsertCasosMapa(
            listOf(
                CasoMapaEntity(
                    id = "map-1",
                    veredaId = "ver-sabanagrande",
                    veredaNombre = "Sabanagrande",
                    latitud = 9.2540,
                    longitud = -73.5820,
                    enfermedad = AppConstants.ENFERMEDAD_MONILIASIS,
                    cultivo = AppConstants.CULTIVO_CACAO,
                    estado = "confirmado",
                    fechaEpochMs = now - 2L * 24 * 60 * 60 * 1000,
                ),
                CasoMapaEntity(
                    id = "map-2",
                    veredaId = "ver-san-roque",
                    veredaNombre = "San Roque",
                    latitud = 9.2610,
                    longitud = -73.4910,
                    enfermedad = AppConstants.ENFERMEDAD_SIGATOKA,
                    cultivo = AppConstants.CULTIVO_PLATANO,
                    estado = "confirmado",
                    fechaEpochMs = now - 5L * 24 * 60 * 60 * 1000,
                ),
                CasoMapaEntity(
                    id = "map-3",
                    veredaId = "ver-el-champan",
                    veredaNombre = "El Champán",
                    latitud = 9.1420,
                    longitud = -73.5710,
                    enfermedad = AppConstants.ENFERMEDAD_MONILIASIS,
                    cultivo = AppConstants.CULTIVO_CACAO,
                    estado = "reportado",
                    fechaEpochMs = now - 1L * 24 * 60 * 60 * 1000,
                ),
                CasoMapaEntity(
                    id = "map-4",
                    veredaId = "ver-cabecera",
                    veredaNombre = "Cabecera Curumaní",
                    latitud = 9.2008,
                    longitud = -73.5419,
                    enfermedad = AppConstants.ENFERMEDAD_SIGATOKA,
                    cultivo = AppConstants.CULTIVO_PLATANO,
                    estado = "reportado",
                    fechaEpochMs = now - 9L * 24 * 60 * 60 * 1000,
                ),
            )
        )
    }

    private data class Quintet(
        val nivel: String,
        val lluvia: Double,
        val hum: Int,
        val temp: Double,
        val motivo: String,
    )
}
