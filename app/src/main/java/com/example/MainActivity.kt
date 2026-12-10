package com.example

import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.agrosmart.core.CurumaniCatalogos
import com.example.agrosmart.features.clima_mapa.ClimaMapaHubScreen
import com.example.agrosmart.features.cuenta_sync.ColaSyncScreen
import com.example.agrosmart.features.cuenta_sync.LoginScreen
import com.example.agrosmart.features.cuenta_sync.PerfilScreen
import com.example.agrosmart.features.cuenta_sync.RegistroScreen
import com.example.agrosmart.features.cuenta_sync.WhatsappAyudaScreen
import com.example.agrosmart.features.diagnostico.CamaraDiagnosticoScreen
import com.example.agrosmart.features.diagnostico.HistorialDiagnosticoScreen
import com.example.agrosmart.features.diagnostico.ResultadoDiagnosticoScreen
import com.example.agrosmart.features.finca.DosisBitacoraScreen
import com.example.agrosmart.features.finca.FincaHubScreen
import com.example.agrosmart.features.finca.InventarioScreen
import com.example.agrosmart.features.finca.LotesScreen
import com.example.agrosmart.features.finca.RacionPorcinaScreen
import com.example.agrosmart.features.inicio.InicioScreen
import com.example.agrosmart.features.reportes.MisReportesScreen
import com.example.agrosmart.features.reportes.ReportarCasoScreen
import com.example.agrosmart.ui.AgroSmartViewModel
import com.example.agrosmart.ui.components.BarraNavegacionInferior
import com.example.agrosmart.ui.components.BarraNavegacionLateral
import com.example.agrosmart.ui.navigation.AgroRoutes
import com.example.ui.theme.AgroColors
import com.example.ui.theme.AgroSmartTheme
import java.util.Locale

class MainActivity : ComponentActivity(), TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = null
    private var ttsReady = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        enableEdgeToEdge()
        setContent {
            AgroSmartTheme {
                AgroSmartRootScreen(
                    onSpeakText = { text -> speakEsCo(text) },
                )
            }
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val res = tts?.setLanguage(Locale("es", "CO"))
            ttsReady = res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED
            if (!ttsReady) {
                tts?.setLanguage(Locale("es", "ES"))
                ttsReady = true
            }
        }
    }

    private fun speakEsCo(text: String) {
        if (ttsReady) {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "agrosmart_tts")
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}

@Composable
fun AgroSmartRootScreen(
    onSpeakText: (String) -> Unit,
    vm: AgroSmartViewModel = viewModel(),
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val snackbarHostState = remember { SnackbarHostState() }

    val isOnline by vm.isOnline.collectAsStateWithLifecycle()
    val perfil by vm.perfil.collectAsStateWithLifecycle()
    val lotes by vm.lotes.collectAsStateWithLifecycle()
    val diagnosticos by vm.diagnosticos.collectAsStateWithLifecycle()
    val reportes by vm.reportes.collectAsStateWithLifecycle()
    val insumos by vm.insumos.collectAsStateWithLifecycle()
    val aplicaciones by vm.aplicaciones.collectAsStateWithLifecycle()
    val colaSync by vm.colaSync.collectAsStateWithLifecycle()
    val pendientesSync by vm.pendientesSyncCount.collectAsStateWithLifecycle()
    val climaList by vm.climaList.collectAsStateWithLifecycle()
    val catalogo by vm.catalogo.collectAsStateWithLifecycle()
    val contactos by vm.contactos.collectAsStateWithLifecycle()
    val casosMapa by vm.casosMapa.collectAsStateWithLifecycle()
    val metaSync by vm.metaSyncMap.collectAsStateWithLifecycle()
    val ttsAutoRead by vm.ttsAutoRead.collectAsStateWithLifecycle()
    val mensaje by vm.mensaje.collectAsStateWithLifecycle()
    val procesandoDiagnostico by vm.procesandoDiagnostico.collectAsStateWithLifecycle()
    val sincronizando by vm.sincronizando.collectAsStateWithLifecycle()
    val racionLoading by vm.racionLoading.collectAsStateWithLifecycle()
    val racionResultado by vm.racionResultado.collectAsStateWithLifecycle()

    LaunchedEffect(mensaje) {
        mensaje?.let {
            snackbarHostState.showSnackbar(it.texto)
            vm.clearMensaje()
        }
    }

    val topLevelRoutes = remember {
        setOf(
            AgroRoutes.INICIO,
            AgroRoutes.DIAGNOSTICAR,
            AgroRoutes.CLIMA_MAPA,
            AgroRoutes.INVENTARIO,
            AgroRoutes.PERFIL,
        )
    }
    val showMainNav = currentRoute in topLevelRoutes

    val navigateToTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(AgroRoutes.INICIO) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val activeVeredaId = perfil?.veredaId ?: CurumaniCatalogos.veredas.first().id
    val activeClima = climaList.firstOrNull { it.veredaId == activeVeredaId } ?: climaList.firstOrNull()

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = AgroColors.Bg,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (showMainNav && !useRail) {
                    BarraNavegacionInferior(
                        currentRoute = currentRoute,
                        onNavigate = navigateToTab,
                    )
                }
            },
        ) { innerPadding ->
            Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                if (showMainNav && useRail) {
                    BarraNavegacionLateral(
                        currentRoute = currentRoute,
                        onNavigate = navigateToTab,
                    )
                }

                NavHost(
                    navController = navController,
                    startDestination = AgroRoutes.INICIO,
                    modifier = Modifier.weight(1f),
                ) {
                    // 01 · Inicio
                    composable(AgroRoutes.INICIO) {
                        InicioScreen(
                            perfil = perfil,
                            clima = activeClima,
                            diagnosticos = diagnosticos,
                            lotes = lotes,
                            insumos = insumos,
                            isOnline = isOnline,
                            pendientesSync = pendientesSync,
                            onDiagnosticarClick = { navigateToTab(AgroRoutes.DIAGNOSTICAR) },
                            onAlertasClimaClick = { navController.navigate(AgroRoutes.ALERTAS_CLIMA) },
                            onMapaClick = { navigateToTab(AgroRoutes.CLIMA_MAPA) },
                            onHistorialClick = { navController.navigate(AgroRoutes.HISTORIAL) },
                            onDosisClick = { navController.navigate(AgroRoutes.DOSIS_BITACORA) },
                            onInventarioClick = { navigateToTab(AgroRoutes.INVENTARIO) },
                            onLotesClick = { navController.navigate(AgroRoutes.LOTES) },
                            onRacionesClick = { navController.navigate(AgroRoutes.RACION_PORCINA) },
                            onWhatsappClick = { navController.navigate(AgroRoutes.whatsapp()) },
                            onColaSyncClick = { navController.navigate(AgroRoutes.COLA_SYNC) },
                            onPerfilClick = { navigateToTab(AgroRoutes.PERFIL) },
                        )
                    }

                    // 02 · Diagnóstico por foto
                    composable(AgroRoutes.DIAGNOSTICAR) {
                        CamaraDiagnosticoScreen(
                            lotes = lotes,
                            procesando = procesandoDiagnostico,
                            crearArchivoTemporal = { vm.crearArchivoTemporalFoto() },
                            onAnalizarImagen = { uri, hint, cultivo, auth, loteId, loteNombre ->
                                vm.diagnosticarFoto(uri, hint, cultivo, auth, loteId, loteNombre) { diagId ->
                                    navController.navigate(AgroRoutes.resultado(diagId))
                                }
                            },
                            onVerHistorial = { navController.navigate(AgroRoutes.HISTORIAL) },
                        )
                    }

                    // 03 · Resultado del diagnóstico
                    composable(
                        route = AgroRoutes.RESULTADO,
                        arguments = listOf(navArgument("diagnosticoId") { type = NavType.StringType }),
                    ) { entry ->
                        val diagId = entry.arguments?.getString("diagnosticoId").orEmpty()
                        val diagnostico by vm.observeDiagnostico(diagId).collectAsStateWithLifecycle(initialValue = null)
                        LaunchedEffect(diagnostico?.id, ttsAutoRead) {
                            val d = diagnostico
                            if (d != null && ttsAutoRead) {
                                onSpeakText("${d.nombreEnfermedad}. ${d.recomendaciones}")
                            }
                        }
                        ResultadoDiagnosticoScreen(
                            diagnostico = diagnostico,
                            onBack = { navController.popBackStack() },
                            onTomarOtraFoto = { navController.popBackStack() },
                            onEscuchar = onSpeakText,
                            onReportarCaso = { id -> navController.navigate(AgroRoutes.reportarCaso(id)) },
                            onAyudaWhatsapp = { id -> navController.navigate(AgroRoutes.whatsapp(id)) },
                        )
                    }

                    // 04 + 05 Hub (Mapa tab defaults to Mapa Curumaní)
                    composable(AgroRoutes.CLIMA_MAPA) {
                        ClimaMapaHubScreen(
                            initialTab = 1,
                            perfil = perfil,
                            climaList = climaList,
                            casosMapa = casosMapa,
                            isOnline = isOnline,
                        )
                    }
                    composable(AgroRoutes.ALERTAS_CLIMA) {
                        ClimaMapaHubScreen(
                            initialTab = 0,
                            perfil = perfil,
                            climaList = climaList,
                            casosMapa = casosMapa,
                            isOnline = isOnline,
                            onBack = { navController.popBackStack() },
                        )
                    }
                    composable(AgroRoutes.MAPA_CASOS) {
                        ClimaMapaHubScreen(
                            initialTab = 1,
                            perfil = perfil,
                            climaList = climaList,
                            casosMapa = casosMapa,
                            isOnline = isOnline,
                            onBack = { navController.popBackStack() },
                        )
                    }

                    // Finca Hub + 06, 07, Lotes, 15
                    composable(AgroRoutes.FINCA) {
                        FincaHubScreen(
                            lotes = lotes,
                            insumos = insumos,
                            aplicaciones = aplicaciones,
                            onAbrirLotes = { navController.navigate(AgroRoutes.LOTES) },
                            onAbrirDosis = { navController.navigate(AgroRoutes.DOSIS_BITACORA) },
                            onAbrirInventario = { navigateToTab(AgroRoutes.INVENTARIO) },
                            onAbrirRaciones = { navController.navigate(AgroRoutes.RACION_PORCINA) },
                        )
                    }
                    composable(AgroRoutes.INVENTARIO) {
                        InventarioScreen(
                            insumos = insumos,
                            onAbrirDosis = { navController.navigate(AgroRoutes.DOSIS_BITACORA) },
                            onAbrirLotes = { navController.navigate(AgroRoutes.LOTES) },
                            onGuardarInsumo = { id, nom, cat, cant, uni, venc, lote, notas ->
                                vm.guardarInsumo(id, nom, cat, cant, uni, venc, lote, notas)
                            },
                            onEliminarInsumo = { vm.eliminarInsumo(it) },
                        )
                    }
                    composable(AgroRoutes.DOSIS_BITACORA) {
                        DosisBitacoraScreen(
                            catalogo = catalogo,
                            lotes = lotes,
                            insumos = insumos,
                            aplicaciones = aplicaciones,
                            onBack = { navController.popBackStack() },
                            onRegistrarAplicacion = { lId, lNom, iId, iNom, dCalc, uDosis, base, cBase, obs, desc ->
                                vm.registrarAplicacion(lId, lNom, iId, iNom, dCalc, uDosis, base, cBase, obs, desc)
                            },
                            onExportarPdf = { vm.exportarPdfOffline() },
                        )
                    }
                    composable(AgroRoutes.LOTES) {
                        LotesScreen(
                            lotes = lotes,
                            defaultVeredaId = activeVeredaId,
                            onBack = { navController.popBackStack() },
                            onGuardarLote = { id, nom, cul, area, plantas, ver ->
                                vm.guardarLote(id, nom, cul, area, plantas, ver)
                            },
                            onEliminarLote = { vm.eliminarLote(it) },
                        )
                    }
                    composable(AgroRoutes.RACION_PORCINA) {
                        RacionPorcinaScreen(
                            isOnline = isOnline,
                            loading = racionLoading,
                            resultado = racionResultado,
                            onBack = { navController.popBackStack() },
                            onCalcular = { etapa, peso, cant, insumo ->
                                vm.calcularRacionPorcina(etapa, peso, cant, insumo)
                            },
                        )
                    }

                    // 10 · Historial
                    composable(AgroRoutes.HISTORIAL) {
                        HistorialDiagnosticoScreen(
                            diagnosticos = diagnosticos,
                            onBack = { navController.popBackStack() },
                            onAbrirResultado = { id -> navController.navigate(AgroRoutes.resultado(id)) },
                            onExportarPdf = { vm.exportarPdfOffline() },
                        )
                    }

                    // 11 · Reportar caso
                    composable(
                        route = AgroRoutes.REPORTAR_CASO,
                        arguments = listOf(navArgument("diagnosticoId") { type = NavType.StringType }),
                    ) { entry ->
                        val diagId = entry.arguments?.getString("diagnosticoId").orEmpty()
                        val diagnostico by vm.observeDiagnostico(diagId).collectAsStateWithLifecycle(initialValue = null)
                        ReportarCasoScreen(
                            diagnostico = diagnostico,
                            perfil = perfil,
                            lotes = lotes,
                            isOnline = isOnline,
                            onBack = { navController.popBackStack() },
                            onEnviarReporte = { diag, vId, lId, lNom, foto ->
                                vm.reportarCaso(diag, vId, lId, lNom, foto) {
                                    navController.navigate(AgroRoutes.MIS_REPORTES) {
                                        popUpTo(AgroRoutes.INICIO)
                                    }
                                }
                            },
                        )
                    }

                    // 12 · Mis reportes
                    composable(AgroRoutes.MIS_REPORTES) {
                        MisReportesScreen(
                            reportes = reportes,
                            onBack = { navController.popBackStack() },
                        )
                    }

                    // 13 · WhatsApp ayuda
                    composable(
                        route = AgroRoutes.WHATSAPP,
                        arguments = listOf(
                            navArgument("diagnosticoId") {
                                type = NavType.StringType
                                nullable = true
                                defaultValue = null
                            }
                        ),
                    ) { entry ->
                        val diagId = entry.arguments?.getString("diagnosticoId")
                        val diag = diagId?.let { id -> diagnosticos.firstOrNull { it.id == id } }
                        WhatsappAyudaScreen(
                            perfil = perfil,
                            diagnostico = diag,
                            contactos = contactos,
                            onBack = { navController.popBackStack() },
                        )
                    }

                    // 14 · Más y Perfil
                    composable(AgroRoutes.PERFIL) {
                        PerfilScreen(
                            perfil = perfil,
                            pendientesSync = pendientesSync,
                            ttsAutoRead = ttsAutoRead,
                            onToggleTtsAutoRead = { vm.setTtsAutoRead(it) },
                            onEditarVeredaCultivos = { vId, cults -> vm.actualizarVeredaYCultivos(vId, cults) },
                            onAbrirLogin = { navController.navigate(AgroRoutes.LOGIN) },
                            onAbrirRegistro = { navController.navigate(AgroRoutes.REGISTRO) },
                            onAbrirLotes = { navController.navigate(AgroRoutes.LOTES) },
                            onAbrirDosis = { navController.navigate(AgroRoutes.DOSIS_BITACORA) },
                            onAbrirRaciones = { navController.navigate(AgroRoutes.RACION_PORCINA) },
                            onAbrirAlertasClima = { navController.navigate(AgroRoutes.ALERTAS_CLIMA) },
                            onAbrirMisReportes = { navController.navigate(AgroRoutes.MIS_REPORTES) },
                            onAbrirHistorial = { navController.navigate(AgroRoutes.HISTORIAL) },
                            onAbrirWhatsapp = { navController.navigate(AgroRoutes.whatsapp()) },
                            onAbrirColaSync = { navController.navigate(AgroRoutes.COLA_SYNC) },
                            onExportarPdf = { vm.exportarPdfOffline() },
                            onCerrarSesion = { vm.cerrarSesion() },
                            onEliminarCuenta = { vm.eliminarCuenta {} },
                        )
                    }

                    // 08 · Login
                    composable(AgroRoutes.LOGIN) {
                        LoginScreen(
                            onBack = { navController.popBackStack() },
                            onLogin = { id, pass -> vm.iniciarSesion(id, pass) { navController.popBackStack() } },
                            onIrARegistro = { navController.navigate(AgroRoutes.REGISTRO) },
                            onModoCampoLocal = { nombre, vId, cults ->
                                vm.continuarModoLocalCampo(nombre, vId, cults) { navController.popBackStack() }
                            },
                        )
                    }

                    // 09 · Registro
                    composable(AgroRoutes.REGISTRO) {
                        RegistroScreen(
                            isOnline = isOnline,
                            onBack = { navController.popBackStack() },
                            onRegistrar = { nombre, tel, correo, pass, vId, cults, consent ->
                                vm.registrarCuenta(nombre, tel, correo, pass, vId, cults, consent) {
                                    navController.popBackStack(AgroRoutes.PERFIL, false)
                                }
                            },
                        )
                    }

                    // 16 · Cola de sincronización
                    composable(AgroRoutes.COLA_SYNC) {
                        ColaSyncScreen(
                            cola = colaSync,
                            metaSync = metaSync,
                            isOnline = isOnline,
                            sincronizando = sincronizando,
                            onBack = { navController.popBackStack() },
                            onSincronizarAhora = { vm.sincronizarAhora() },
                            onLimpiarAplicadas = { vm.limpiarSincronizadas() },
                        )
                    }
                }
            }
        }
    }
}
