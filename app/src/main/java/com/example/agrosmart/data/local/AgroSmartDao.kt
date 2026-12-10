package com.example.agrosmart.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.agrosmart.core.AppConstants
import kotlinx.coroutines.flow.Flow
import java.util.UUID

@Dao
interface AgroSmartDao {
    // Perfil
    @Query("SELECT * FROM perfil WHERE sesionActiva = 1 LIMIT 1")
    fun observeActivePerfil(): Flow<PerfilEntity?>

    @Query("SELECT * FROM perfil LIMIT 1")
    suspend fun getAnyPerfil(): PerfilEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPerfil(perfil: PerfilEntity)

    @Query("UPDATE perfil SET sesionActiva = 0, updatedAt = :now")
    suspend fun logoutAll(now: Long)

    @Query("DELETE FROM perfil")
    suspend fun deleteAllPerfiles()

    // Lotes
    @Query("SELECT * FROM lotes WHERE deletedAt IS NULL ORDER BY updatedAt DESC")
    fun observeLotes(): Flow<List<LoteEntity>>

    @Query("SELECT * FROM lotes WHERE id = :id LIMIT 1")
    suspend fun getLoteById(id: String): LoteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLote(lote: LoteEntity)

    @Query("UPDATE lotes SET deletedAt = :now, updatedAt = :now, syncEstado = :syncEstado WHERE id = :id")
    suspend fun markLoteDeleted(id: String, now: Long, syncEstado: String)

    // Diagnosticos
    @Query("SELECT * FROM diagnosticos WHERE deletedAt IS NULL ORDER BY createdAt DESC")
    fun observeDiagnosticos(): Flow<List<DiagnosticoEntity>>

    @Query("SELECT * FROM diagnosticos WHERE id = :id LIMIT 1")
    fun observeDiagnosticoById(id: String): Flow<DiagnosticoEntity?>

    @Query("SELECT * FROM diagnosticos WHERE id = :id LIMIT 1")
    suspend fun getDiagnosticoById(id: String): DiagnosticoEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDiagnostico(diagnostico: DiagnosticoEntity)

    // Reportes casos
    @Query("SELECT * FROM reportes_casos ORDER BY createdAt DESC")
    fun observeReportes(): Flow<List<ReporteCasoEntity>>

    @Query(
        "SELECT COUNT(*) FROM reportes_casos WHERE loteId = :loteId AND enfermedad = :enfermedad AND fechaDia = :fechaDia"
    )
    suspend fun countDailyReportForLote(loteId: String, enfermedad: String, fechaDia: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReporte(reporte: ReporteCasoEntity)

    // Insumos
    @Query("SELECT * FROM insumos WHERE deletedAt IS NULL ORDER BY fechaVencimientoEpochMs ASC")
    fun observeInsumos(): Flow<List<InsumoEntity>>

    @Query("SELECT * FROM insumos WHERE id = :id LIMIT 1")
    suspend fun getInsumoById(id: String): InsumoEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInsumo(insumo: InsumoEntity)

    @Query("UPDATE insumos SET deletedAt = :now, updatedAt = :now, syncEstado = :syncEstado WHERE id = :id")
    suspend fun markInsumoDeleted(id: String, now: Long, syncEstado: String)

    // Aplicaciones (bitacora)
    @Query("SELECT * FROM aplicaciones WHERE deletedAt IS NULL ORDER BY fechaEpochMs DESC")
    fun observeAplicaciones(): Flow<List<AplicacionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAplicacion(aplicacion: AplicacionEntity)

    // Cola Sync
    @Query("SELECT * FROM cola_sync ORDER BY creadoAt ASC")
    fun observeColaSync(): Flow<List<ColaSyncEntity>>

    @Query(
        "SELECT * FROM cola_sync WHERE estado IN ('pendiente', 'rechazada') AND intentos < :maxIntentos ORDER BY creadoAt ASC LIMIT :limit"
    )
    suspend fun getPendingSyncBatch(
        limit: Int = AppConstants.SYNC_BATCH_SIZE,
        maxIntentos: Int = AppConstants.MAX_SYNC_RETRIES,
    ): List<ColaSyncEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertColaSync(op: ColaSyncEntity)

    @Query("UPDATE cola_sync SET estado = :estado, ultimoError = :error, intentos = :intentos WHERE opId = :opId")
    suspend fun updateColaSyncEstado(opId: String, estado: String, intentos: Int, error: String?)

    @Query("DELETE FROM cola_sync WHERE estado = 'aplicada'")
    suspend fun purgeAppliedSyncOps()

    // Clima
    @Query("SELECT * FROM cache_clima")
    fun observeAllClima(): Flow<List<CacheClimaEntity>>

    @Query("SELECT * FROM cache_clima WHERE veredaId = :veredaId LIMIT 1")
    fun observeClimaForVereda(veredaId: String): Flow<CacheClimaEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAllClima(items: List<CacheClimaEntity>)

    // Catalogo
    @Query("SELECT * FROM catalogo ORDER BY titulo ASC")
    fun observeCatalogo(): Flow<List<CatalogoEntity>>

    @Query("SELECT * FROM catalogo WHERE tipo = :tipo AND cultivo = :cultivo")
    suspend fun getCatalogoByTipoAndCultivo(tipo: String, cultivo: String): List<CatalogoEntity>

    @Query("SELECT * FROM catalogo WHERE tipo = 'contacto'")
    fun observeContactos(): Flow<List<CatalogoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCatalogo(items: List<CatalogoEntity>)

    @Query("SELECT COUNT(*) FROM catalogo")
    suspend fun countCatalogo(): Int

    // Casos Mapa
    @Query("SELECT * FROM casos_mapa ORDER BY fechaEpochMs DESC")
    fun observeCasosMapa(): Flow<List<CasoMapaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCasosMapa(items: List<CasoMapaEntity>)

    // Meta Sync
    @Query("SELECT valor FROM meta_sync WHERE clave = :clave LIMIT 1")
    suspend fun getMetaValue(clave: String): String?

    @Query("SELECT * FROM meta_sync")
    fun observeMetaSync(): Flow<List<MetaSyncEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setMetaValue(meta: MetaSyncEntity)

    // Atomic single-transaction writes: entity + cola_sync
    @Transaction
    suspend fun upsertLoteWithSync(lote: LoteEntity, isNew: Boolean, payloadJson: String) {
        insertLote(lote)
        insertColaSync(
            ColaSyncEntity(
                opId = UUID.randomUUID().toString(),
                tipo = if (isNew) "CREATE" else "UPDATE",
                entidad = "lote",
                entidadId = lote.id,
                creadoAt = lote.updatedAt,
                payloadJson = payloadJson,
                estado = AppConstants.SYNC_PENDIENTE,
            )
        )
    }

    @Transaction
    suspend fun deleteLoteWithSync(loteId: String, now: Long, payloadJson: String) {
        markLoteDeleted(loteId, now, AppConstants.SYNC_PENDIENTE)
        insertColaSync(
            ColaSyncEntity(
                opId = UUID.randomUUID().toString(),
                tipo = "DELETE",
                entidad = "lote",
                entidadId = loteId,
                creadoAt = now,
                payloadJson = payloadJson,
                estado = AppConstants.SYNC_PENDIENTE,
            )
        )
    }

    @Transaction
    suspend fun saveDiagnosticoWithSync(diagnostico: DiagnosticoEntity, payloadJson: String) {
        insertDiagnostico(diagnostico)
        insertColaSync(
            ColaSyncEntity(
                opId = UUID.randomUUID().toString(),
                tipo = "CREATE",
                entidad = "diagnostico",
                entidadId = diagnostico.id,
                creadoAt = diagnostico.createdAt,
                payloadJson = payloadJson,
                estado = AppConstants.SYNC_PENDIENTE,
            )
        )
    }

    @Transaction
    suspend fun saveReporteWithSync(
        reporte: ReporteCasoEntity,
        mapaCase: CasoMapaEntity,
        payloadJson: String,
    ) {
        insertReporte(reporte)
        upsertCasosMapa(listOf(mapaCase))
        insertColaSync(
            ColaSyncEntity(
                opId = UUID.randomUUID().toString(),
                tipo = "CREATE",
                entidad = "reporte_caso",
                entidadId = reporte.id,
                creadoAt = reporte.createdAt,
                payloadJson = payloadJson,
                estado = AppConstants.SYNC_PENDIENTE,
            )
        )
    }

    @Transaction
    suspend fun upsertInsumoWithSync(insumo: InsumoEntity, isNew: Boolean, payloadJson: String) {
        insertInsumo(insumo)
        insertColaSync(
            ColaSyncEntity(
                opId = UUID.randomUUID().toString(),
                tipo = if (isNew) "CREATE" else "UPDATE",
                entidad = "insumo",
                entidadId = insumo.id,
                creadoAt = insumo.updatedAt,
                payloadJson = payloadJson,
                estado = AppConstants.SYNC_PENDIENTE,
            )
        )
    }

    @Transaction
    suspend fun deleteInsumoWithSync(insumoId: String, now: Long, payloadJson: String) {
        markInsumoDeleted(insumoId, now, AppConstants.SYNC_PENDIENTE)
        insertColaSync(
            ColaSyncEntity(
                opId = UUID.randomUUID().toString(),
                tipo = "DELETE",
                entidad = "insumo",
                entidadId = insumoId,
                creadoAt = now,
                payloadJson = payloadJson,
                estado = AppConstants.SYNC_PENDIENTE,
            )
        )
    }

    @Transaction
    suspend fun saveAplicacionWithSync(
        aplicacion: AplicacionEntity,
        updatedInsumo: InsumoEntity?,
        aplicacionPayloadJson: String,
        insumoPayloadJson: String?,
    ) {
        insertAplicacion(aplicacion)
        insertColaSync(
            ColaSyncEntity(
                opId = UUID.randomUUID().toString(),
                tipo = "CREATE",
                entidad = "aplicacion",
                entidadId = aplicacion.id,
                creadoAt = aplicacion.updatedAt,
                payloadJson = aplicacionPayloadJson,
                estado = AppConstants.SYNC_PENDIENTE,
            )
        )
        if (updatedInsumo != null && insumoPayloadJson != null) {
            insertInsumo(updatedInsumo)
            insertColaSync(
                ColaSyncEntity(
                    opId = UUID.randomUUID().toString(),
                    tipo = "UPDATE",
                    entidad = "insumo",
                    entidadId = updatedInsumo.id,
                    creadoAt = updatedInsumo.updatedAt,
                    payloadJson = insumoPayloadJson,
                    estado = AppConstants.SYNC_PENDIENTE,
                )
            )
        }
    }

    // Account deletion clears all local user tables
    @Query("DELETE FROM lotes")
    suspend fun deleteAllLotes()

    @Query("DELETE FROM diagnosticos")
    suspend fun deleteAllDiagnosticos()

    @Query("DELETE FROM reportes_casos")
    suspend fun deleteAllReportes()

    @Query("DELETE FROM insumos")
    suspend fun deleteAllInsumos()

    @Query("DELETE FROM aplicaciones")
    suspend fun deleteAllAplicaciones()

    @Query("DELETE FROM cola_sync")
    suspend fun deleteAllColaSync()

    @Transaction
    suspend fun wipeLocalUserAccountData() {
        deleteAllPerfiles()
        deleteAllLotes()
        deleteAllDiagnosticos()
        deleteAllReportes()
        deleteAllInsumos()
        deleteAllAplicaciones()
        deleteAllColaSync()
    }
}
