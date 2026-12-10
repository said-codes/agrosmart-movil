package com.example.agrosmart.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.agrosmart.AgroSmartApp
import com.example.agrosmart.core.AppConstants
import com.example.agrosmart.core.DosisCalculator
import com.example.agrosmart.core.ResultadoCalculoDosis
import com.example.agrosmart.data.local.AplicacionEntity
import com.example.agrosmart.data.local.CacheClimaEntity
import com.example.agrosmart.data.local.CasoMapaEntity
import com.example.agrosmart.data.local.CatalogoEntity
import com.example.agrosmart.data.local.ColaSyncEntity
import com.example.agrosmart.data.local.DiagnosticoEntity
import com.example.agrosmart.data.local.InsumoEntity
import com.example.agrosmart.data.local.LoteEntity
import com.example.agrosmart.data.local.PerfilEntity
import com.example.agrosmart.data.local.ReporteCasoEntity
import com.example.agrosmart.data.remote.RacionCalculoResponse
import com.example.agrosmart.data.sync.SyncRunSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MensajeUi(
    val texto: String,
    val esError: Boolean = false,
)

class AgroSmartViewModel(application: Application) : AndroidViewModel(application) {
    private val container = (application as AgroSmartApp).container
    private val repo = container.repository

    val isOnline: StateFlow<Boolean> = container.connectivityObserver.isOnline

    val perfil: StateFlow<PerfilEntity?> = repo.activePerfil
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val lotes: StateFlow<List<LoteEntity>> = repo.lotes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val diagnosticos: StateFlow<List<DiagnosticoEntity>> = repo.diagnosticos
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val reportes: StateFlow<List<ReporteCasoEntity>> = repo.reportes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val insumos: StateFlow<List<InsumoEntity>> = repo.insumos
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val aplicaciones: StateFlow<List<AplicacionEntity>> = repo.aplicaciones
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val colaSync: StateFlow<List<ColaSyncEntity>> = repo.colaSync
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pendientesSyncCount: StateFlow<Int> = repo.colaSync
        .map { ops -> ops.count { it.estado != AppConstants.SYNC_APLICADA } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val climaList: StateFlow<List<CacheClimaEntity>> = repo.climaAll
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val catalogo: StateFlow<List<CatalogoEntity>> = repo.catalogo
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val contactos: StateFlow<List<CatalogoEntity>> = repo.contactos
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val casosMapa: StateFlow<List<CasoMapaEntity>> = repo.casosMapa
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val metaSyncMap: StateFlow<Map<String, String>> = repo.metaSync
        .map { list -> list.associate { it.clave to it.valor } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val ttsAutoRead: StateFlow<Boolean> = repo.ttsAutoRead
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private val _mensaje = MutableStateFlow<MensajeUi?>(null)
    val mensaje: StateFlow<MensajeUi?> = _mensaje.asStateFlow()

    private val _procesandoDiagnostico = MutableStateFlow(false)
    val procesandoDiagnostico: StateFlow<Boolean> = _procesandoDiagnostico.asStateFlow()

    private val _sincronizando = MutableStateFlow(false)
    val sincronizando: StateFlow<Boolean> = _sincronizando.asStateFlow()

    private val _ultimoSyncResumen = MutableStateFlow<SyncRunSummary?>(null)
    val ultimoSyncResumen: StateFlow<SyncRunSummary?> = _ultimoSyncResumen.asStateFlow()

    private val _racionLoading = MutableStateFlow(false)
    val racionLoading: StateFlow<Boolean> = _racionLoading.asStateFlow()

    private val _racionResultado = MutableStateFlow<RacionCalculoResponse?>(null)
    val racionResultado: StateFlow<RacionCalculoResponse?> = _racionResultado.asStateFlow()

    init {
        viewModelScope.launch {
            repo.restoreTokenIfPresent()
        }
    }

    fun clearMensaje() {
        _mensaje.value = null
    }

    fun observeDiagnostico(id: String): Flow<DiagnosticoEntity?> = repo.observeDiagnostico(id)

    fun crearArchivoTemporalFoto(): Uri = repo.crearArchivoTemporalFoto()

    fun setTtsAutoRead(enabled: Boolean) {
        viewModelScope.launch { repo.setTtsAutoRead(enabled) }
    }

    fun registrarCuenta(
        nombre: String,
        telefono: String,
        correo: String,
        password: String,
        veredaId: String,
        cultivos: List<String>,
        consentimiento: Boolean,
        onSuccess: () -> Unit,
    ) {
        viewModelScope.launch {
            val res = repo.registrarCuenta(
                nombre = nombre,
                telefono = telefono,
                correo = correo,
                password = password,
                veredaId = veredaId,
                cultivos = cultivos,
                consentimiento = consentimiento,
                isOnline = isOnline.value,
            )
            res.onSuccess {
                _mensaje.value = MensajeUi("Cuenta creada correctamente en AgroSmart.")
                onSuccess()
            }.onFailure {
                _mensaje.value = MensajeUi(it.message ?: "No se pudo crear la cuenta.", esError = true)
            }
        }
    }

    fun iniciarSesion(identificador: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val res = repo.iniciarSesion(identificador, password, isOnline.value)
            res.onSuccess {
                _mensaje.value = MensajeUi("Bienvenido, ${it.nombre}.")
                onSuccess()
            }.onFailure {
                _mensaje.value = MensajeUi(it.message ?: "No fue posible iniciar sesión.", esError = true)
            }
        }
    }

    fun continuarModoLocalCampo(nombre: String, veredaId: String, cultivos: List<String>, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repo.crearPerfilLocalDemo(nombre, veredaId, cultivos)
            _mensaje.value = MensajeUi("Perfil local guardado en el teléfono.")
            onSuccess()
        }
    }

    fun actualizarVeredaYCultivos(veredaId: String, cultivos: List<String>) {
        viewModelScope.launch {
            repo.actualizarVeredaYCultivos(veredaId, cultivos)
            _mensaje.value = MensajeUi("Vereda y cultivos actualizados.")
        }
    }

    fun cerrarSesion() {
        viewModelScope.launch {
            repo.cerrarSesion()
            _mensaje.value = MensajeUi("Sesión cerrada.")
        }
    }

    fun eliminarCuenta(onDone: () -> Unit) {
        viewModelScope.launch {
            repo.eliminarCuenta(isOnline.value)
            _mensaje.value = MensajeUi("Cuenta y datos locales eliminados.")
            onDone()
        }
    }

    fun diagnosticarFoto(
        fotoUri: String,
        sampleHint: String,
        cultivo: String,
        fotoAutorizada: Boolean,
        loteId: String?,
        loteNombre: String?,
        onResult: (String) -> Unit,
    ) {
        viewModelScope.launch {
            _procesandoDiagnostico.value = true
            try {
                val diag = repo.diagnosticarFoto(
                    fotoUri = fotoUri,
                    sampleHint = sampleHint,
                    cultivo = cultivo,
                    fotoAutorizada = fotoAutorizada,
                    loteId = loteId,
                    loteNombre = loteNombre,
                )
                onResult(diag.id)
            } catch (e: Exception) {
                _mensaje.value = MensajeUi("Error al analizar imagen: ${e.message}", esError = true)
            } finally {
                _procesandoDiagnostico.value = false
            }
        }
    }

    fun reportarCaso(
        diagnostico: DiagnosticoEntity,
        veredaId: String,
        loteId: String?,
        loteNombre: String?,
        compartirFoto: Boolean,
        onDone: () -> Unit,
    ) {
        viewModelScope.launch {
            val res = repo.reportarCaso(diagnostico, veredaId, loteId, loteNombre, compartirFoto)
            res.onSuccess {
                val msg = if (isOnline.value) {
                    "Reporte guardado y encolado para envío."
                } else {
                    "Sin conexión: reporte guardado en cola para enviar al reconectar."
                }
                _mensaje.value = MensajeUi(msg)
                onDone()
            }.onFailure {
                _mensaje.value = MensajeUi(it.message ?: "No se pudo crear el reporte.", esError = true)
            }
        }
    }

    fun guardarLote(
        id: String?,
        nombre: String,
        cultivo: String,
        areaHa: Double,
        plantasCount: Int,
        veredaId: String,
    ) {
        viewModelScope.launch {
            repo.guardarLote(id, nombre, cultivo, areaHa, plantasCount, veredaId)
            _mensaje.value = MensajeUi("Lote guardado y encolado.")
        }
    }

    fun eliminarLote(loteId: String) {
        viewModelScope.launch {
            repo.eliminarLote(loteId)
            _mensaje.value = MensajeUi("Lote eliminado y encolado.")
        }
    }

    fun guardarInsumo(
        id: String?,
        nombre: String,
        categoria: String,
        cantidad: Double,
        unidad: String,
        fechaVencimientoEpochMs: Long,
        loteAsociado: String,
        notas: String,
    ) {
        viewModelScope.launch {
            repo.guardarInsumo(id, nombre, categoria, cantidad, unidad, fechaVencimientoEpochMs, loteAsociado, notas)
            _mensaje.value = MensajeUi("Insumo guardado en inventario.")
        }
    }

    fun eliminarInsumo(insumoId: String) {
        viewModelScope.launch {
            repo.eliminarInsumo(insumoId)
            _mensaje.value = MensajeUi("Insumo eliminado.")
        }
    }

    fun calcularDosis(catalogo: CatalogoEntity?, cantidadBase: Double, porHectarea: Boolean): ResultadoCalculoDosis {
        return DosisCalculator.calcular(catalogo, cantidadBase, porHectarea)
    }

    fun registrarAplicacion(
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
        viewModelScope.launch {
            repo.registrarAplicacion(
                loteId = loteId,
                loteNombre = loteNombre,
                insumoId = insumoId,
                insumoNombre = insumoNombre,
                dosisCalculada = dosisCalculada,
                unidadDosis = unidadDosis,
                baseCalculo = baseCalculo,
                cantidadBase = cantidadBase,
                observaciones = observaciones,
                descontarInventario = descontarInventario,
            )
            _mensaje.value = MensajeUi("Aplicación guardada en la bitácora.")
        }
    }

    fun sincronizarAhora() {
        viewModelScope.launch {
            _sincronizando.value = true
            val summary = repo.sincronizarAhora()
            _ultimoSyncResumen.value = summary
            _sincronizando.value = false
            if (summary.errorGeneral != null) {
                _mensaje.value = MensajeUi("Sincronización pendiente: ${summary.errorGeneral}", esError = true)
            } else {
                _mensaje.value = MensajeUi(
                    "Sincronización completada: ${summary.aplicadas} aplicadas, ${summary.duplicadas} duplicadas."
                )
            }
        }
    }

    fun limpiarSincronizadas() {
        viewModelScope.launch {
            repo.limpiarSincronizadas()
        }
    }

    fun calcularRacionPorcina(
        etapa: String,
        pesoPromedioKg: Double,
        cantidadCerdos: Int,
        insumoDisponible: String,
    ) {
        viewModelScope.launch {
            _racionLoading.value = true
            _racionResultado.value = null
            val res = repo.calcularRacionPorcina(etapa, pesoPromedioKg, cantidadCerdos, insumoDisponible, isOnline.value)
            _racionLoading.value = false
            res.onSuccess {
                _racionResultado.value = it
            }.onFailure {
                _mensaje.value = MensajeUi(it.message ?: "No fue posible calcular la ración.", esError = true)
            }
        }
    }

    fun exportarPdfOffline(): Uri {
        val user = perfil.value?.nombre ?: "Productor Curumaní"
        val vereda = perfil.value?.veredaNombre ?: "Cabecera Curumaní"
        return repo.exportarPdfOffline(user, vereda, diagnosticos.value, aplicaciones.value)
    }
}
