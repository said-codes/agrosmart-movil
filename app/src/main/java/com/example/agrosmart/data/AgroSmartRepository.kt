package com.example.agrosmart.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import androidx.core.content.FileProvider
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.agrosmart.core.AppConstants
import com.example.agrosmart.core.CurumaniCatalogos
import com.example.agrosmart.core.InventarioSemaforo
import com.example.agrosmart.core.LocalNotifier
import com.example.agrosmart.core.PdfExporter
import com.example.agrosmart.core.SemaforoEstado
import com.example.agrosmart.data.local.AgroSmartDao
import com.example.agrosmart.data.local.AplicacionEntity
import com.example.agrosmart.data.local.CasoMapaEntity
import com.example.agrosmart.data.local.DiagnosticoEntity
import com.example.agrosmart.data.local.InsumoEntity
import com.example.agrosmart.data.local.LoteEntity
import com.example.agrosmart.data.local.PerfilEntity
import com.example.agrosmart.data.local.ReporteCasoEntity
import com.example.agrosmart.data.remote.AgroSmartApiService
import com.example.agrosmart.data.remote.ApiClientFactory
import com.example.agrosmart.data.remote.AuthLoginRequest
import com.example.agrosmart.data.remote.AuthRegisterRequest
import com.example.agrosmart.data.remote.PerfilDto
import com.example.agrosmart.data.remote.RacionCalculoRequest
import com.example.agrosmart.data.remote.RacionCalculoResponse
import com.example.agrosmart.data.remote.SessionTokenStore
import com.example.agrosmart.data.sync.SyncRunSummary
import com.example.agrosmart.data.sync.SyncService
import com.example.agrosmart.features.diagnostico.dominio.DiagnosticoService
import com.squareup.moshi.Types
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

private val Context.sessionDataStore by preferencesDataStore(name = "agrosmart_session")

class AgroSmartRepository(
    private val appContext: Context,
    private val dao: AgroSmartDao,
    private val api: AgroSmartApiService,
    private val tokenStore: SessionTokenStore,
    private val syncService: SyncService,
    private val diagnosticoService: DiagnosticoService,
) {
    private val tokenKey = stringPreferencesKey("auth_token")
    private val ttsAutoKey = booleanPreferencesKey("tts_auto_read")

    private val mapAdapter = ApiClientFactory.moshi.adapter<Map<String, Any?>>(
        Types.newParameterizedType(Map::class.java, String::class.java, Any::class.java)
    )

    val activePerfil: Flow<PerfilEntity?> = dao.observeActivePerfil()
    val lotes = dao.observeLotes()
    val diagnosticos = dao.observeDiagnosticos()
    val reportes = dao.observeReportes()
    val insumos = dao.observeInsumos()
    val aplicaciones = dao.observeAplicaciones()
    val colaSync = dao.observeColaSync()
    val climaAll = dao.observeAllClima()
    val catalogo = dao.observeCatalogo()
    val contactos = dao.observeContactos()
    val casosMapa = dao.observeCasosMapa()
    val metaSync = dao.observeMetaSync()
    val ttsAutoRead: Flow<Boolean> = appContext.sessionDataStore.data.map { it[ttsAutoKey] ?: false }

    suspend fun restoreTokenIfPresent() {
        val prefs = appContext.sessionDataStore.data.first()
        tokenStore.token = prefs[tokenKey]
    }

    suspend fun setTtsAutoRead(enabled: Boolean) {
        appContext.sessionDataStore.edit { it[ttsAutoKey] = enabled }
    }

    fun observeDiagnostico(id: String) = dao.observeDiagnosticoById(id)

    suspend fun registrarCuenta(
        nombre: String,
        telefono: String,
        correo: String,
        password: String,
        veredaId: String,
        cultivos: List<String>,
        consentimiento: Boolean,
        isOnline: Boolean,
    ): Result<PerfilEntity> {
        if (!consentimiento) {
            return Result.failure(IllegalArgumentException("Debe aceptar el tratamiento de datos (Ley 1581)."))
        }
        if (nombre.isBlank() || (telefono.isBlank() && correo.isBlank())) {
            return Result.failure(IllegalArgumentException("Complete nombre y teléfono o correo."))
        }
        if (!isOnline) {
            return Result.failure(IllegalStateException("El primer registro requiere conexión a internet."))
        }

        val veredaNombre = CurumaniCatalogos.nombreVereda(veredaId)
        return try {
            val res = api.register(
                AuthRegisterRequest(
                    nombre = nombre.trim(),
                    telefono = telefono.trim(),
                    correo = correo.trim(),
                    password = password,
                    veredaId = veredaId,
                    cultivos = cultivos,
                    consentimientoLey1581 = true,
                    consentimientoVersion = AppConstants.CONSENT_VERSION,
                )
            )
            if (res.isSuccessful && res.body() != null) {
                val body = res.body()!!
                tokenStore.token = body.token
                appContext.sessionDataStore.edit { it[tokenKey] = body.token }
                val perfil = PerfilEntity(
                    id = body.perfil.id,
                    nombre = body.perfil.nombre,
                    telefono = body.perfil.telefono,
                    correo = body.perfil.correo,
                    veredaId = body.perfil.veredaId,
                    veredaNombre = body.perfil.veredaNombre,
                    cultivos = body.perfil.cultivos.joinToString(","),
                    consentimientoLey1581 = true,
                    consentimientoVersion = AppConstants.CONSENT_VERSION,
                    sesionActiva = true,
                    updatedAt = body.perfil.updatedAt,
                )
                dao.upsertPerfil(perfil)
                Result.success(perfil)
            } else {
                val err = ApiClientFactory.parseError(res.errorBody()?.string())
                val detail = if (!err.detalle.isNullOrBlank()) " (${err.detalle})" else ""
                Result.failure(IllegalStateException("[${err.codigo}] ${err.mensaje}$detail"))
            }
        } catch (e: Exception) {
            Result.failure(IllegalStateException("Error de conexión con el servidor P1: ${e.message ?: "sin respuesta"}"))
        }
    }

    suspend fun iniciarSesion(
        identificador: String,
        password: String,
        isOnline: Boolean,
    ): Result<PerfilEntity> {
        if (identificador.isBlank() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("Ingrese teléfono o correo y contraseña."))
        }
        val local = dao.getAnyPerfil()
        if (!isOnline) {
            return if (local != null && (local.telefono == identificador.trim() || local.correo == identificador.trim())) {
                val reactivated = local.copy(sesionActiva = true, updatedAt = System.currentTimeMillis())
                dao.upsertPerfil(reactivated)
                Result.success(reactivated)
            } else {
                Result.failure(IllegalStateException("Sin conexión y sin sesión local previa coincidente."))
            }
        }

        return try {
            val res = api.login(AuthLoginRequest(identificador.trim(), password))
            if (res.isSuccessful && res.body() != null) {
                val body = res.body()!!
                tokenStore.token = body.token
                appContext.sessionDataStore.edit { it[tokenKey] = body.token }
                val perfil = PerfilEntity(
                    id = body.perfil.id,
                    nombre = body.perfil.nombre,
                    telefono = body.perfil.telefono,
                    correo = body.perfil.correo,
                    veredaId = body.perfil.veredaId,
                    veredaNombre = body.perfil.veredaNombre,
                    cultivos = body.perfil.cultivos.joinToString(","),
                    consentimientoLey1581 = true,
                    consentimientoVersion = AppConstants.CONSENT_VERSION,
                    sesionActiva = true,
                    updatedAt = body.perfil.updatedAt,
                )
                dao.upsertPerfil(perfil)
                Result.success(perfil)
            } else {
                val err = ApiClientFactory.parseError(res.errorBody()?.string())
                Result.failure(IllegalStateException("[${err.codigo}] ${err.mensaje}"))
            }
        } catch (e: Exception) {
            Result.failure(IllegalStateException("Error al iniciar sesión: ${e.message ?: "sin conexión con P1"}"))
        }
    }

    suspend fun crearPerfilLocalDemo(nombre: String, veredaId: String, cultivos: List<String>) {
        val now = System.currentTimeMillis()
        val perfil = PerfilEntity(
            id = UUID.randomUUID().toString(),
            nombre = nombre.ifBlank { "Productor Curumaní" },
            telefono = "3000000000",
            correo = "",
            veredaId = veredaId,
            veredaNombre = CurumaniCatalogos.nombreVereda(veredaId),
            cultivos = cultivos.ifEmpty { listOf(AppConstants.CULTIVO_CACAO, AppConstants.CULTIVO_PLATANO) }.joinToString(","),
            consentimientoLey1581 = true,
            consentimientoVersion = AppConstants.CONSENT_VERSION,
            sesionActiva = true,
            updatedAt = now,
        )
        dao.upsertPerfil(perfil)
    }

    suspend fun actualizarVeredaYCultivos(veredaId: String, cultivos: List<String>) {
        val current = dao.getAnyPerfil() ?: return
        val updated = current.copy(
            veredaId = veredaId,
            veredaNombre = CurumaniCatalogos.nombreVereda(veredaId),
            cultivos = cultivos.joinToString(","),
            updatedAt = System.currentTimeMillis(),
        )
        dao.upsertPerfil(updated)
        try {
            api.updatePerfil(
                PerfilDto(
                    id = updated.id,
                    nombre = updated.nombre,
                    telefono = updated.telefono,
                    correo = updated.correo,
                    veredaId = updated.veredaId,
                    veredaNombre = updated.veredaNombre,
                    cultivos = cultivos,
                    updatedAt = updated.updatedAt,
                )
            )
        } catch (_: Exception) {
            // Kept locally if offline
        }
    }

    suspend fun cerrarSesion() {
        dao.logoutAll(System.currentTimeMillis())
        tokenStore.token = null
        appContext.sessionDataStore.edit { it.remove(tokenKey) }
    }

    suspend fun eliminarCuenta(isOnline: Boolean): Result<Unit> {
        if (isOnline) {
            try {
                api.deletePerfil()
            } catch (_: Exception) {
                // Continue wiping local user records cleanly
            }
        }
        dao.wipeLocalUserAccountData()
        tokenStore.token = null
        appContext.sessionDataStore.edit { it.remove(tokenKey) }
        return Result.success(Unit)
    }

    // Diagnóstico por foto (offline-first)
    suspend fun diagnosticarFoto(
        fotoUri: String,
        sampleHint: String,
        cultivo: String,
        fotoAutorizada: Boolean,
        loteId: String?,
        loteNombre: String?,
    ): DiagnosticoEntity {
        val bytes = readBytesFromUriOrFallback(fotoUri, sampleHint)
        return diagnosticoService.diagnosticarYGuardar(
            imageBytes = bytes,
            sampleHint = sampleHint,
            cultivo = cultivo,
            fotoUri = fotoUri,
            fotoAutorizada = fotoAutorizada,
            loteId = loteId,
            loteNombre = loteNombre,
        )
    }

    private fun readBytesFromUriOrFallback(fotoUri: String, hint: String): ByteArray {
        if (fotoUri.startsWith("content://") || fotoUri.startsWith("file://")) {
            try {
                val uri = Uri.parse(fotoUri)
                appContext.contentResolver.openInputStream(uri)?.use { input ->
                    return input.readBytes()
                }
            } catch (_: Exception) {
            }
        }
        return hint.toByteArray()
    }

    // Reportar caso (RN-03 & RN-09)
    suspend fun reportarCaso(
        diagnostico: DiagnosticoEntity,
        veredaId: String,
        loteId: String?,
        loteNombre: String?,
        compartirFoto: Boolean,
    ): Result<ReporteCasoEntity> {
        if (!diagnostico.concluyente || !diagnostico.esPositivo) {
            return Result.failure(IllegalStateException("Solo se pueden reportar diagnósticos positivos concluyentes (≥70%)."))
        }
        val fechaDia = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        if (!loteId.isNullOrBlank()) {
            val count = dao.countDailyReportForLote(loteId, diagnostico.codigoEnfermedad, fechaDia)
            if (count > 0) {
                return Result.failure(
                    IllegalStateException("RN-09: Este lote ya reportó ${diagnostico.nombreEnfermedad} hoy ($fechaDia).")
                )
            }
        }

        val now = System.currentTimeMillis()
        val id = UUID.randomUUID().toString()
        val veredaInfo = CurumaniCatalogos.veredas.firstOrNull { it.id == veredaId }
            ?: CurumaniCatalogos.veredas.first()

        val reporte = ReporteCasoEntity(
            id = id,
            diagnosticoId = diagnostico.id,
            enfermedad = diagnostico.codigoEnfermedad,
            cultivo = diagnostico.cultivo,
            veredaId = veredaInfo.id,
            veredaNombre = veredaInfo.nombre,
            loteId = loteId,
            loteNombre = loteNombre,
            estado = "pendiente",
            fechaDia = fechaDia,
            compartirFoto = compartirFoto && diagnostico.fotoAutorizada,
            syncEstado = AppConstants.SYNC_PENDIENTE,
            createdAt = now,
            updatedAt = now,
        )

        val mapaCase = CasoMapaEntity(
            id = "caso-$id",
            veredaId = veredaInfo.id,
            veredaNombre = veredaInfo.nombre,
            latitud = veredaInfo.lat,
            longitud = veredaInfo.lon,
            enfermedad = diagnostico.codigoEnfermedad,
            cultivo = diagnostico.cultivo,
            estado = "reportado",
            fechaEpochMs = now,
        )

        val payloadJson = mapAdapter.toJson(
            mapOf(
                "id" to reporte.id,
                "diagnostico_id" to reporte.diagnosticoId,
                "enfermedad" to reporte.enfermedad,
                "cultivo" to reporte.cultivo,
                "vereda_id" to reporte.veredaId,
                "lote_id" to reporte.loteId,
                "fecha_dia" to reporte.fechaDia,
                "compartir_foto" to reporte.compartirFoto,
                "created_at" to reporte.createdAt,
            )
        )
        dao.saveReporteWithSync(reporte, mapaCase, payloadJson)
        return Result.success(reporte)
    }

    // Lotes CRUD
    suspend fun guardarLote(
        id: String?,
        nombre: String,
        cultivo: String,
        areaHa: Double,
        plantasCount: Int,
        veredaId: String,
    ) {
        val now = System.currentTimeMillis()
        val isNew = id == null
        val entity = LoteEntity(
            id = id ?: UUID.randomUUID().toString(),
            nombre = nombre.trim(),
            cultivo = cultivo,
            areaHa = areaHa,
            plantasCount = plantasCount,
            veredaId = veredaId,
            syncEstado = AppConstants.SYNC_PENDIENTE,
            updatedAt = now,
        )
        val payloadJson = mapAdapter.toJson(
            mapOf(
                "id" to entity.id,
                "nombre" to entity.nombre,
                "cultivo" to entity.cultivo,
                "area_ha" to entity.areaHa,
                "plantas_count" to entity.plantasCount,
                "vereda_id" to entity.veredaId,
                "updated_at" to entity.updatedAt,
            )
        )
        dao.upsertLoteWithSync(entity, isNew, payloadJson)
    }

    suspend fun eliminarLote(loteId: String) {
        val now = System.currentTimeMillis()
        val payloadJson = mapAdapter.toJson(mapOf("id" to loteId, "deleted_at" to now))
        dao.deleteLoteWithSync(loteId, now, payloadJson)
    }

    // Insumos CRUD + RN-06 local notification
    suspend fun guardarInsumo(
        id: String?,
        nombre: String,
        categoria: String,
        cantidad: Double,
        unidad: String,
        fechaVencimientoEpochMs: Long,
        loteAsociado: String,
        notas: String,
    ) {
        val now = System.currentTimeMillis()
        val isNew = id == null
        val entity = InsumoEntity(
            id = id ?: UUID.randomUUID().toString(),
            nombre = nombre.trim(),
            categoria = categoria.trim(),
            cantidad = cantidad,
            unidad = unidad.trim(),
            fechaVencimientoEpochMs = fechaVencimientoEpochMs,
            loteAsociado = loteAsociado.trim(),
            notas = notas.trim(),
            syncEstado = AppConstants.SYNC_PENDIENTE,
            updatedAt = now,
        )
        val payloadJson = mapAdapter.toJson(
            mapOf(
                "id" to entity.id,
                "nombre" to entity.nombre,
                "categoria" to entity.categoria,
                "cantidad" to entity.cantidad,
                "unidad" to entity.unidad,
                "fecha_vencimiento_ms" to entity.fechaVencimientoEpochMs,
                "updated_at" to entity.updatedAt,
            )
        )
        dao.upsertInsumoWithSync(entity, isNew, payloadJson)

        if (InventarioSemaforo.calcular(entity, now) == SemaforoEstado.ROJO) {
            val dias = InventarioSemaforo.diasRestantes(entity.fechaVencimientoEpochMs, now)
            LocalNotifier.notifyInsumoRojo(appContext, entity.nombre, dias)
        }
    }

    suspend fun eliminarInsumo(insumoId: String) {
        val now = System.currentTimeMillis()
        val payloadJson = mapAdapter.toJson(mapOf("id" to insumoId, "deleted_at" to now))
        dao.deleteInsumoWithSync(insumoId, now, payloadJson)
    }

    // Bitácora de aplicaciones
    suspend fun registrarAplicacion(
        loteId: String,
        loteNombre: String,
        insumoId: String?,
        insumoNombre: String,
        dosisCalculada: Double,
        unidadDosis: String,
        baseCalculo: String,
        cantidadBase: Double,
        observaciones: String,
        descontarInventario: Boolean,
    ) {
        val now = System.currentTimeMillis()
        val appEntity = AplicacionEntity(
            id = UUID.randomUUID().toString(),
            loteId = loteId,
            loteNombre = loteNombre,
            insumoId = insumoId,
            insumoNombre = insumoNombre,
            dosisCalculada = dosisCalculada,
            unidadDosis = unidadDosis,
            baseCalculo = baseCalculo,
            cantidadBase = cantidadBase,
            fechaEpochMs = now,
            observaciones = observaciones.trim(),
            syncEstado = AppConstants.SYNC_PENDIENTE,
            updatedAt = now,
        )
        val appPayload = mapAdapter.toJson(
            mapOf(
                "id" to appEntity.id,
                "lote_id" to appEntity.loteId,
                "insumo_id" to appEntity.insumoId,
                "insumo_nombre" to appEntity.insumoNombre,
                "dosis_calculada" to appEntity.dosisCalculada,
                "unidad_dosis" to appEntity.unidadDosis,
                "fecha_ms" to appEntity.fechaEpochMs,
            )
        )

        var updatedInsumo: InsumoEntity? = null
        var insumoPayload: String? = null
        if (descontarInventario && insumoId != null) {
            val currentInsumo = dao.getInsumoById(insumoId)
            if (currentInsumo != null) {
                val nuevaCantidad = (currentInsumo.cantidad - dosisCalculada).coerceAtLeast(0.0)
                updatedInsumo = currentInsumo.copy(
                    cantidad = nuevaCantidad,
                    syncEstado = AppConstants.SYNC_PENDIENTE,
                    updatedAt = now,
                )
                insumoPayload = mapAdapter.toJson(
                    mapOf(
                        "id" to updatedInsumo.id,
                        "cantidad" to updatedInsumo.cantidad,
                        "updated_at" to updatedInsumo.updatedAt,
                    )
                )
            }
        }

        dao.saveAplicacionWithSync(appEntity, updatedInsumo, appPayload, insumoPayload)
        if (updatedInsumo != null && InventarioSemaforo.calcular(updatedInsumo, now) == SemaforoEstado.ROJO) {
            LocalNotifier.notifyInsumoRojo(
                appContext,
                updatedInsumo.nombre,
                InventarioSemaforo.diasRestantes(updatedInsumo.fechaVencimientoEpochMs, now),
            )
        }
    }

    // Sincronización
    suspend fun sincronizarAhora(): SyncRunSummary = syncService.runFullSync()

    suspend fun limpiarSincronizadas() = dao.purgeAppliedSyncOps()

    // Ración porcina (solo online per M6)
    suspend fun calcularRacionPorcina(
        etapa: String,
        pesoPromedioKg: Double,
        cantidadCerdos: Int,
        insumoDisponible: String,
        isOnline: Boolean,
    ): Result<RacionCalculoResponse> {
        if (!isOnline) {
            return Result.failure(IllegalStateException("Necesita conexión para calcular la ración en línea."))
        }
        return try {
            val res = api.calcularRacion(
                RacionCalculoRequest(
                    etapaPorcina = etapa,
                    pesoPromedioKg = pesoPromedioKg,
                    cantidadCerdos = cantidadCerdos,
                    insumoDisponible = insumoDisponible,
                )
            )
            if (res.isSuccessful && res.body() != null) {
                Result.success(res.body()!!)
            } else {
                val err = ApiClientFactory.parseError(res.errorBody()?.string())
                Result.failure(IllegalStateException("[${err.codigo}] ${err.mensaje}"))
            }
        } catch (e: Exception) {
            Result.failure(IllegalStateException("No fue posible conectar con el servicio de raciones P1: ${e.message ?: "sin respuesta"}"))
        }
    }

    // PDF offline export
    fun exportarPdfOffline(
        nombreUsuario: String,
        vereda: String,
        diagnosticos: List<DiagnosticoEntity>,
        aplicaciones: List<AplicacionEntity>,
    ): Uri = PdfExporter.generarReportePdf(appContext, nombreUsuario, vereda, diagnosticos, aplicaciones)

    fun crearArchivoTemporalFoto(): Uri {
        val file = File(appContext.cacheDir, "foto_campo_${System.currentTimeMillis()}.jpg")
        return FileProvider.getUriForFile(appContext, "${appContext.packageName}.fileprovider", file)
    }
}
