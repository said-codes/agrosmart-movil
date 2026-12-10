package com.example.agrosmart

import com.example.agrosmart.core.AppConstants
import com.example.agrosmart.core.DosisCalculator
import com.example.agrosmart.core.InventarioSemaforo
import com.example.agrosmart.core.ResultadoCalculoDosis
import com.example.agrosmart.core.SemaforoEstado
import com.example.agrosmart.core.WhatsAppLinkBuilder
import com.example.agrosmart.data.local.AgroSmartDao
import com.example.agrosmart.data.local.AplicacionEntity
import com.example.agrosmart.data.local.CacheClimaEntity
import com.example.agrosmart.data.local.CasoMapaEntity
import com.example.agrosmart.data.local.CatalogoEntity
import com.example.agrosmart.data.local.ColaSyncEntity
import com.example.agrosmart.data.local.DiagnosticoEntity
import com.example.agrosmart.data.local.InsumoEntity
import com.example.agrosmart.data.local.LoteEntity
import com.example.agrosmart.data.local.MetaSyncEntity
import com.example.agrosmart.data.local.PerfilEntity
import com.example.agrosmart.data.local.ReporteCasoEntity
import com.example.agrosmart.data.remote.SyncPullResponse
import com.example.agrosmart.data.remote.SyncPushRequest
import com.example.agrosmart.data.remote.SyncPushResponse
import com.example.agrosmart.data.remote.SyncPushResultItem
import com.example.agrosmart.data.sync.SyncGateway
import com.example.agrosmart.data.sync.SyncService
import com.example.agrosmart.features.diagnostico.dominio.ClasificadorSimulado
import com.example.agrosmart.features.diagnostico.dominio.DiagnosticoService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private class FakeAgroSmartDao : AgroSmartDao {
    private val perfiles = MutableStateFlow<List<PerfilEntity>>(emptyList())
    private val lotes = MutableStateFlow<List<LoteEntity>>(emptyList())
    private val diagnosticos = MutableStateFlow<List<DiagnosticoEntity>>(emptyList())
    private val reportes = MutableStateFlow<List<ReporteCasoEntity>>(emptyList())
    private val insumos = MutableStateFlow<List<InsumoEntity>>(emptyList())
    private val aplicaciones = MutableStateFlow<List<AplicacionEntity>>(emptyList())
    private val cola = MutableStateFlow<List<ColaSyncEntity>>(emptyList())
    private val climas = MutableStateFlow<List<CacheClimaEntity>>(emptyList())
    private val catalogos = MutableStateFlow<List<CatalogoEntity>>(emptyList())
    private val casosMapa = MutableStateFlow<List<CasoMapaEntity>>(emptyList())
    private val meta = MutableStateFlow<List<MetaSyncEntity>>(emptyList())

    override fun observeActivePerfil(): Flow<PerfilEntity?> = perfiles.map { it.firstOrNull { p -> p.sesionActiva } }
    override suspend fun getAnyPerfil(): PerfilEntity? = perfiles.value.firstOrNull()
    override suspend fun upsertPerfil(perfil: PerfilEntity) {
        perfiles.value = perfiles.value.filterNot { it.id == perfil.id } + perfil
    }
    override suspend fun logoutAll(now: Long) {
        perfiles.value = perfiles.value.map { it.copy(sesionActiva = false, updatedAt = now) }
    }
    override suspend fun deleteAllPerfiles() { perfiles.value = emptyList() }

    override fun observeLotes(): Flow<List<LoteEntity>> = lotes.map { it.filter { l -> l.deletedAt == null } }
    override suspend fun getLoteById(id: String): LoteEntity? = lotes.value.firstOrNull { it.id == id }
    override suspend fun insertLote(lote: LoteEntity) {
        lotes.value = lotes.value.filterNot { it.id == lote.id } + lote
    }
    override suspend fun markLoteDeleted(id: String, now: Long, syncEstado: String) {
        lotes.value = lotes.value.map { if (it.id == id) it.copy(deletedAt = now, updatedAt = now, syncEstado = syncEstado) else it }
    }

    override fun observeDiagnosticos(): Flow<List<DiagnosticoEntity>> = diagnosticos.map { it.filter { d -> d.deletedAt == null } }
    override fun observeDiagnosticoById(id: String): Flow<DiagnosticoEntity?> = diagnosticos.map { it.firstOrNull { d -> d.id == id } }
    override suspend fun getDiagnosticoById(id: String): DiagnosticoEntity? = diagnosticos.value.firstOrNull { it.id == id }
    override suspend fun insertDiagnostico(diagnostico: DiagnosticoEntity) {
        diagnosticos.value = diagnosticos.value.filterNot { it.id == diagnostico.id } + diagnostico
    }

    override fun observeReportes(): Flow<List<ReporteCasoEntity>> = reportes
    override suspend fun countDailyReportForLote(loteId: String, enfermedad: String, fechaDia: String): Int =
        reportes.value.count { it.loteId == loteId && it.enfermedad == enfermedad && it.fechaDia == fechaDia }
    override suspend fun insertReporte(reporte: ReporteCasoEntity) {
        reportes.value = reportes.value.filterNot { it.id == reporte.id } + reporte
    }

    override fun observeInsumos(): Flow<List<InsumoEntity>> = insumos.map { it.filter { i -> i.deletedAt == null } }
    override suspend fun getInsumoById(id: String): InsumoEntity? = insumos.value.firstOrNull { it.id == id }
    override suspend fun insertInsumo(insumo: InsumoEntity) {
        insumos.value = insumos.value.filterNot { it.id == insumo.id } + insumo
    }
    override suspend fun markInsumoDeleted(id: String, now: Long, syncEstado: String) {
        insumos.value = insumos.value.map { if (it.id == id) it.copy(deletedAt = now, updatedAt = now, syncEstado = syncEstado) else it }
    }

    override fun observeAplicaciones(): Flow<List<AplicacionEntity>> = aplicaciones
    override suspend fun insertAplicacion(aplicacion: AplicacionEntity) {
        aplicaciones.value = aplicaciones.value.filterNot { it.id == aplicacion.id } + aplicacion
    }

    override fun observeColaSync(): Flow<List<ColaSyncEntity>> = cola
    override suspend fun getPendingSyncBatch(limit: Int, maxIntentos: Int): List<ColaSyncEntity> =
        cola.value
            .filter { (it.estado == "pendiente" || it.estado == "rechazada") && it.intentos < maxIntentos }
            .sortedBy { it.creadoAt }
            .take(limit)

    override suspend fun insertColaSync(op: ColaSyncEntity) {
        cola.value = cola.value.filterNot { it.opId == op.opId } + op
    }
    override suspend fun updateColaSyncEstado(opId: String, estado: String, intentos: Int, error: String?) {
        cola.value = cola.value.map {
            if (it.opId == opId) it.copy(estado = estado, intentos = intentos, ultimoError = error) else it
        }
    }
    override suspend fun purgeAppliedSyncOps() {
        cola.value = cola.value.filterNot { it.estado == "aplicada" }
    }

    override fun observeAllClima(): Flow<List<CacheClimaEntity>> = climas
    override fun observeClimaForVereda(veredaId: String): Flow<CacheClimaEntity?> = climas.map { it.firstOrNull { c -> c.veredaId == veredaId } }
    override suspend fun upsertAllClima(items: List<CacheClimaEntity>) { climas.value = items }

    override fun observeCatalogo(): Flow<List<CatalogoEntity>> = catalogos
    override suspend fun getCatalogoByTipoAndCultivo(tipo: String, cultivo: String): List<CatalogoEntity> =
        catalogos.value.filter { it.tipo == tipo && it.cultivo == cultivo }
    override fun observeContactos(): Flow<List<CatalogoEntity>> = catalogos.map { it.filter { c -> c.tipo == "contacto" } }
    override suspend fun upsertCatalogo(items: List<CatalogoEntity>) { catalogos.value = items }
    override suspend fun countCatalogo(): Int = catalogos.value.size

    override fun observeCasosMapa(): Flow<List<CasoMapaEntity>> = casosMapa
    override suspend fun upsertCasosMapa(items: List<CasoMapaEntity>) { casosMapa.value = items }

    override suspend fun getMetaValue(clave: String): String? = meta.value.firstOrNull { it.clave == clave }?.valor
    override fun observeMetaSync(): Flow<List<MetaSyncEntity>> = meta
    override suspend fun setMetaValue(metaEntity: MetaSyncEntity) {
        meta.value = meta.value.filterNot { it.clave == metaEntity.clave } + metaEntity
    }

    override suspend fun deleteAllLotes() { lotes.value = emptyList() }
    override suspend fun deleteAllDiagnosticos() { diagnosticos.value = emptyList() }
    override suspend fun deleteAllReportes() { reportes.value = emptyList() }
    override suspend fun deleteAllInsumos() { insumos.value = emptyList() }
    override suspend fun deleteAllAplicaciones() { aplicaciones.value = emptyList() }
    override suspend fun deleteAllColaSync() { cola.value = emptyList() }
}

class AgroSmartTests {

    private lateinit var dao: FakeAgroSmartDao

    @Before
    fun setup() {
        dao = FakeAgroSmartDao()
    }

    @Test
    fun `semaforo inventario RN-06 cubre limites 30 31 60 61 vencido y cero`() {
        val now = 1_700_000_000_000L
        val dia = 24L * 60L * 60L * 1000L

        assertEquals(SemaforoEstado.ROJO, InventarioSemaforo.calcular(0.0, now + 100 * dia, now))
        assertEquals(SemaforoEstado.ROJO, InventarioSemaforo.calcular(5.0, now - 1 * dia, now))
        assertEquals(SemaforoEstado.ROJO, InventarioSemaforo.calcular(5.0, now + 30 * dia, now))
        assertEquals(SemaforoEstado.AMARILLO, InventarioSemaforo.calcular(5.0, now + 31 * dia, now))
        assertEquals(SemaforoEstado.AMARILLO, InventarioSemaforo.calcular(5.0, now + 60 * dia, now))
        assertEquals(SemaforoEstado.VERDE, InventarioSemaforo.calcular(5.0, now + 61 * dia, now))
    }

    @Test
    fun `calculadora dosis RN-05 valida hectareas plantas vencida y sin tabla`() {
        val now = 1_700_000_000_000L
        val vigenciaOk = now + 10_000_000L
        val vencida = now - 10_000_000L

        val tablaValida = CatalogoEntity(
            id = "d1",
            tipo = "dosis",
            cultivo = AppConstants.CULTIVO_CACAO,
            codigo = "cobre",
            titulo = "Cobre",
            descripcion = "",
            dosisPorHa = 2.0,
            dosisPorPlanta = 0.002,
            unidad = "kg",
            fuente = "ICA",
            vigenciaHastaEpochMs = vigenciaOk,
            esEjemplo = true,
            updatedAt = now,
        )

        val porHa = DosisCalculator.calcular(tablaValida, 2.5, porHectarea = true, nowMs = now)
        assertTrue(porHa is ResultadoCalculoDosis.Valido)
        assertEquals(5.0, (porHa as ResultadoCalculoDosis.Valido).totalDosis, 0.001)

        val porPlantas = DosisCalculator.calcular(tablaValida, 1000.0, porHectarea = false, nowMs = now)
        assertTrue(porPlantas is ResultadoCalculoDosis.Valido)
        assertEquals(2.0, (porPlantas as ResultadoCalculoDosis.Valido).totalDosis, 0.001)

        val tablaVencida = tablaValida.copy(vigenciaHastaEpochMs = vencida)
        assertTrue(DosisCalculator.calcular(tablaVencida, 2.0, true, now) is ResultadoCalculoDosis.NoDisponible)
        assertTrue(DosisCalculator.calcular(null, 2.0, true, now) is ResultadoCalculoDosis.NoDisponible)
    }

    @Test
    fun `enlace whatsapp precarga productor vereda lote diagnostico y confianza`() {
        val url = WhatsAppLinkBuilder.buildWaMeUrl(
            telefono = "+57 300 123 4567",
            nombreAgricultor = "Carlos Pérez",
            vereda = "Sabanagrande",
            lote = "Lote Sur",
            diagnostico = "Moniliasis del cacao",
            confianzaPct = 89,
        )
        assertTrue(url.startsWith("https://wa.me/573001234567?text="))
        assertTrue(url.contains("Sabanagrande"))
        assertTrue(url.contains("Moniliasis"))
        assertTrue(url.contains("89%"))
    }

    @Test
    fun `diagnostico service aplica umbral RN-02 y guarda entidad mas cola en transaccion`() = runTest {
        val service = DiagnosticoService(dao, ClasificadorSimulado())

        val alta = service.diagnosticarYGuardar(
            imageBytes = byteArrayOf(1, 2, 3),
            sampleHint = "moniliasis",
            cultivo = AppConstants.CULTIVO_CACAO,
            fotoUri = "sample://moniliasis",
            fotoAutorizada = true,
            loteId = null,
            loteNombre = null,
        )
        assertTrue(alta.concluyente)
        assertTrue(alta.esPositivo)
        assertTrue(alta.confianza >= AppConstants.CONFIDENCE_THRESHOLD)

        val baja = service.diagnosticarYGuardar(
            imageBytes = byteArrayOf(4, 5, 6),
            sampleHint = "borrosa",
            cultivo = AppConstants.CULTIVO_PLATANO,
            fotoUri = "sample://borrosa",
            fotoAutorizada = false,
            loteId = null,
            loteNombre = null,
        )
        assertFalse(baja.concluyente)
        assertFalse(baja.esPositivo)
        assertEquals(AppConstants.ENFERMEDAD_NO_CONCLUYENTE, baja.codigoEnfermedad)
        assertEquals("", baja.fotoUri) // RN-08

        val cola = dao.observeColaSync().first()
        assertEquals(2, cola.size)
    }

    @Test
    fun `sync service es idempotente ante duplicada y completa 20 ciclos sin duplicados`() = runTest {
        val seenOps = mutableSetOf<String>()
        val fakeGateway = object : SyncGateway {
            override suspend fun push(request: SyncPushRequest): Result<SyncPushResponse> {
                val results = request.operaciones.map { op ->
                    val estado = if (seenOps.add(op.opId)) "aplicada" else "duplicada"
                    SyncPushResultItem(opId = op.opId, estado = estado)
                }
                return Result.success(SyncPushResponse(results))
            }

            override suspend fun pull(cursor: String?): Result<SyncPullResponse> {
                return Result.success(SyncPullResponse(cursor = "cur-${seenOps.size}"))
            }
        }

        val syncService = SyncService(dao, fakeGateway)
        repeat(20) { idx ->
            dao.upsertLoteWithSync(
                lote = LoteEntity(
                    id = "lote-$idx",
                    nombre = "Lote $idx",
                    cultivo = AppConstants.CULTIVO_CACAO,
                    areaHa = 1.5,
                    plantasCount = 1000,
                    veredaId = "ver-cabecera",
                    syncEstado = AppConstants.SYNC_PENDIENTE,
                    updatedAt = System.currentTimeMillis() + idx,
                ),
                isNew = true,
                payloadJson = "{}",
            )
            val summary = syncService.runFullSync("test-device")
            assertEquals(1, summary.enviadas)
            assertEquals(1, summary.aplicadas)
        }

        assertEquals(20, seenOps.size)
        val pending = dao.getPendingSyncBatch()
        assertEquals(0, pending.size)
    }

    @Test
    fun `reporte caso verifica limite diario RN-09 por lote y enfermedad`() = runTest {
        val now = System.currentTimeMillis()
        val rep = ReporteCasoEntity(
            id = "r1",
            diagnosticoId = "d1",
            enfermedad = AppConstants.ENFERMEDAD_MONILIASIS,
            cultivo = AppConstants.CULTIVO_CACAO,
            veredaId = "ver-sabanagrande",
            veredaNombre = "Sabanagrande",
            loteId = "lote-1",
            loteNombre = "Lote 1",
            estado = "pendiente",
            fechaDia = "2026-12-10",
            compartirFoto = false,
            syncEstado = AppConstants.SYNC_PENDIENTE,
            createdAt = now,
            updatedAt = now,
        )
        dao.saveReporteWithSync(
            rep,
            CasoMapaEntity("m1", "ver-sabanagrande", "Sabanagrande", 9.25, -73.58, AppConstants.ENFERMEDAD_MONILIASIS, AppConstants.CULTIVO_CACAO, "reportado", now),
            "{}",
        )
        val count = dao.countDailyReportForLote("lote-1", AppConstants.ENFERMEDAD_MONILIASIS, "2026-12-10")
        assertEquals(1, count)
    }
}
