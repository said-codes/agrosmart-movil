package com.example.agrosmart.features.cuenta_sync

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.WbCloudy
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.agrosmart.core.AppConstants
import com.example.agrosmart.core.CurumaniCatalogos
import com.example.agrosmart.core.WhatsAppLinkBuilder
import com.example.agrosmart.data.local.CatalogoEntity
import com.example.agrosmart.data.local.ColaSyncEntity
import com.example.agrosmart.data.local.DiagnosticoEntity
import com.example.agrosmart.data.local.PerfilEntity
import com.example.agrosmart.ui.components.AgroPillChip
import com.example.agrosmart.ui.components.AvisoPiePantalla
import com.example.agrosmart.ui.components.BotonPrimario
import com.example.agrosmart.ui.components.BotonSecundario
import com.example.agrosmart.ui.components.CampoTexto
import com.example.agrosmart.ui.components.ChipNivel
import com.example.agrosmart.ui.components.InterruptorConTexto
import com.example.agrosmart.ui.components.NivelVisual
import com.example.agrosmart.ui.components.TarjetaBase
import com.example.ui.theme.AgroColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilScreen(
    perfil: PerfilEntity?,
    pendientesSync: Int,
    ttsAutoRead: Boolean,
    onToggleTtsAutoRead: (Boolean) -> Unit,
    onEditarVeredaCultivos: (veredaId: String, cultivos: List<String>) -> Unit,
    onAbrirLogin: () -> Unit,
    onAbrirRegistro: () -> Unit,
    onAbrirLotes: () -> Unit,
    onAbrirDosis: () -> Unit,
    onAbrirRaciones: () -> Unit,
    onAbrirAlertasClima: () -> Unit,
    onAbrirMisReportes: () -> Unit,
    onAbrirHistorial: () -> Unit,
    onAbrirWhatsapp: () -> Unit,
    onAbrirColaSync: () -> Unit,
    onExportarPdf: () -> Uri,
    onCerrarSesion: () -> Unit,
    onEliminarCuenta: () -> Unit,
) {
    val context = LocalContext.current
    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(AgroColors.Bg)) {
        TopAppBar(
            title = { Text("Más y Perfil", style = MaterialTheme.typography.titleLarge) },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = AgroColors.Surface),
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                TarjetaBase {
                    if (perfil != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Person, contentDescription = null, tint = AgroColors.Primary)
                                Column {
                                    Text(perfil.nombre, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "Vereda ${perfil.veredaNombre} · ${perfil.cultivos}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AgroColors.Muted,
                                    )
                                }
                            }
                            TextButton(onClick = { showEditDialog = true }) { Text("Editar", color = AgroColors.Primary) }
                        }
                    } else {
                        Text("Sesión de productor", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Inicia sesión o crea tu cuenta con consentimiento Ley 1581 para respaldar tu finca.",
                            style = MaterialTheme.typography.bodySmall,
                            color = AgroColors.Muted,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            BotonPrimario(texto = "Iniciar sesión", onClick = onAbrirLogin, modifier = Modifier.weight(1f))
                            BotonSecundario(texto = "Registrarme", onClick = onAbrirRegistro, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            item {
                InterruptorConTexto(
                    titulo = "Lectura en voz alta automática",
                    subtitulo = "Lee recomendaciones en español Colombia (es-CO).",
                    checked = ttsAutoRead,
                    onCheckedChange = onToggleTtsAutoRead,
                )
            }

            item {
                Text("Herramientas y accesos", style = MaterialTheme.typography.titleSmall, color = AgroColors.Muted)
            }

            item {
                TarjetaBase(onClick = onAbrirDosis) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Filled.Calculate, contentDescription = null, tint = AgroColors.Cacao)
                        Column {
                            Text("Dosis y Bitácora", style = MaterialTheme.typography.titleSmall)
                            Text("Calculadora con tablas vigentes y registro", style = MaterialTheme.typography.bodySmall, color = AgroColors.Muted)
                        }
                    }
                }
            }

            item {
                TarjetaBase(onClick = onAbrirLotes) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Filled.Agriculture, contentDescription = null, tint = AgroColors.Primary)
                        Column {
                            Text("Mis lotes", style = MaterialTheme.typography.titleSmall)
                            Text("Administrar lotes de cacao y plátano", style = MaterialTheme.typography.bodySmall, color = AgroColors.Muted)
                        }
                    }
                }
            }

            item {
                TarjetaBase(onClick = onAbrirRaciones) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Filled.Pets, contentDescription = null, tint = AgroColors.Cacao)
                        Column {
                            Text("Ración porcina", style = MaterialTheme.typography.titleSmall)
                            Text("Cálculo en línea con aviso zootecnista", style = MaterialTheme.typography.bodySmall, color = AgroColors.Muted)
                        }
                    }
                }
            }

            item {
                TarjetaBase(onClick = onAbrirAlertasClima) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Filled.WbCloudy, contentDescription = null, tint = AgroColors.Primary)
                        Column {
                            Text("Alertas del clima", style = MaterialTheme.typography.titleSmall)
                            Text("Lluvia 48 h, humedad y pronóstico por vereda", style = MaterialTheme.typography.bodySmall, color = AgroColors.Muted)
                        }
                    }
                }
            }

            item {
                TarjetaBase(onClick = onAbrirColaSync) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Filled.Sync, contentDescription = null, tint = AgroColors.Primary)
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Cola de sincronización", style = MaterialTheme.typography.titleSmall)
                            Text("$pendientesSync operación(es) pendientes", style = MaterialTheme.typography.bodySmall, color = AgroColors.Muted)
                        }
                        if (pendientesSync > 0) ChipNivel("$pendientesSync", NivelVisual.MEDIO_AMARILLO)
                    }
                }
            }

            item {
                TarjetaBase(onClick = onAbrirMisReportes) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Filled.Flag, contentDescription = null, tint = AgroColors.Danger)
                        Column {
                            Text("Mis reportes comunitarios", style = MaterialTheme.typography.titleSmall)
                            Text("Ver estado en cola, reportado o confirmado", style = MaterialTheme.typography.bodySmall, color = AgroColors.Muted)
                        }
                    }
                }
            }

            item {
                TarjetaBase(onClick = onAbrirHistorial) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Filled.History, contentDescription = null, tint = AgroColors.Primary)
                        Column {
                            Text("Historial de diagnósticos", style = MaterialTheme.typography.titleSmall)
                            Text("Consultar diagnósticos guardados en el teléfono", style = MaterialTheme.typography.bodySmall, color = AgroColors.Muted)
                        }
                    }
                }
            }

            item {
                TarjetaBase(onClick = onAbrirWhatsapp) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Filled.Chat, contentDescription = null, tint = AgroColors.Primary)
                        Column {
                            Text("Ayuda por WhatsApp", style = MaterialTheme.typography.titleSmall)
                            Text("Enviar ficha técnica al contacto asignado", style = MaterialTheme.typography.bodySmall, color = AgroColors.Muted)
                        }
                    }
                }
            }

            item {
                BotonSecundario(
                    texto = "Exportar PDF sin conexión",
                    icono = Icons.Filled.PictureAsPdf,
                    onClick = {
                        val uri = onExportarPdf()
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "application/pdf"
                            putExtra(Intent.EXTRA_STREAM, uri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(Intent.createChooser(intent, "Compartir reporte PDF"))
                    },
                )
            }

            if (perfil != null) {
                item {
                    BotonSecundario(
                        texto = "Cerrar sesión",
                        icono = Icons.Filled.Logout,
                        onClick = onCerrarSesion,
                    )
                }
                item {
                    BotonSecundario(
                        texto = "Eliminar cuenta y datos locales",
                        icono = Icons.Filled.DeleteForever,
                        borderColor = AgroColors.Danger,
                        contentColor = AgroColors.Danger,
                        onClick = { showDeleteConfirm = true },
                    )
                }
            }

            item {
                AvisoPiePantalla("AgroSmart Curumaní · Tus datos se guardan primero en el teléfono.")
            }
        }
    }

    if (showEditDialog && perfil != null) {
        var veredaId by remember { mutableStateOf(perfil.veredaId) }
        var cacao by remember { mutableStateOf(perfil.cultivos.contains(AppConstants.CULTIVO_CACAO)) }
        var platano by remember { mutableStateOf(perfil.cultivos.contains(AppConstants.CULTIVO_PLATANO)) }
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            containerColor = AgroColors.Surface,
            title = { Text("Editar vereda y cultivos") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(CurumaniCatalogos.veredas) { v ->
                            AgroPillChip(
                                texto = v.nombre,
                                selected = veredaId == v.id,
                                onClick = { veredaId = v.id },
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AgroPillChip(texto = "Cacao", selected = cacao, onClick = { cacao = !cacao })
                        AgroPillChip(texto = "Plátano", selected = platano, onClick = { platano = !platano })
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val list = buildList {
                            if (cacao) add(AppConstants.CULTIVO_CACAO)
                            if (platano) add(AppConstants.CULTIVO_PLATANO)
                        }.ifEmpty { listOf(AppConstants.CULTIVO_CACAO) }
                        onEditarVeredaCultivos(veredaId, list)
                        showEditDialog = false
                    }
                ) { Text("Guardar", color = AgroColors.Primary) }
            },
            dismissButton = { TextButton(onClick = { showEditDialog = false }) { Text("Cancelar", color = AgroColors.Muted) } },
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = AgroColors.Surface,
            title = { Text("¿Eliminar cuenta?") },
            text = { Text("Se borrarán tus lotes, diagnósticos, inventario y reportes almacenados en este teléfono y se solicitará DELETE /perfil al servidor.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onEliminarCuenta()
                    }
                ) { Text("Eliminar", color = AgroColors.Danger) }
            },
            dismissButton = { TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancelar", color = AgroColors.Muted) } },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    onBack: () -> Unit,
    onLogin: (identificador: String, password: String) -> Unit,
    onIrARegistro: () -> Unit,
    onModoCampoLocal: (nombre: String, veredaId: String, cultivos: List<String>) -> Unit,
) {
    var identificador by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().background(AgroColors.Bg)) {
        TopAppBar(
            title = { Text("Iniciar sesión", style = MaterialTheme.typography.titleLarge) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = AgroColors.Surface),
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                TarjetaBase {
                    CampoTexto(
                        valor = identificador,
                        onValorChange = { identificador = it },
                        etiqueta = "Teléfono o correo",
                        placeholder = "3001234567 o correo@ejemplo.com",
                        testTag = "input_login_id",
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    CampoTexto(
                        valor = password,
                        onValorChange = { password = it },
                        etiqueta = "Contraseña",
                        testTag = "input_login_pass",
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    BotonPrimario(
                        texto = "Ingresar",
                        onClick = { onLogin(identificador, password) },
                        testTag = "btn_login_submit",
                    )
                }
            }
            item {
                BotonSecundario(texto = "Crear cuenta nueva (Registro)", onClick = onIrARegistro)
            }
            item {
                TarjetaBase(containerColor = AgroColors.PrimarySoft) {
                    Text("Uso inmediato en campo sin servidor", style = MaterialTheme.typography.titleSmall, color = AgroColors.PrimaryDark)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Si aún no hay servidor P1 activo, puedes activar un perfil local en este teléfono para probar todo el flujo offline.",
                        style = MaterialTheme.typography.bodySmall,
                        color = AgroColors.Muted,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    BotonSecundario(
                        texto = "Activar perfil local Curumaní",
                        onClick = {
                            onModoCampoLocal(
                                identificador.ifBlank { "Productor Curumaní" },
                                CurumaniCatalogos.veredas.first().id,
                                listOf(AppConstants.CULTIVO_CACAO, AppConstants.CULTIVO_PLATANO),
                            )
                        },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistroScreen(
    isOnline: Boolean,
    onBack: () -> Unit,
    onRegistrar: (nombre: String, telefono: String, correo: String, pass: String, veredaId: String, cultivos: List<String>, consentimiento: Boolean) -> Unit,
) {
    var nombre by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var veredaId by remember { mutableStateOf(CurumaniCatalogos.veredas.first().id) }
    var cacao by remember { mutableStateOf(true) }
    var platano by remember { mutableStateOf(true) }
    var consentimiento by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(AgroColors.Bg)) {
        TopAppBar(
            title = { Text("Crear cuenta", style = MaterialTheme.typography.titleLarge) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = AgroColors.Surface),
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (!isOnline) {
                item {
                    ChipNivel("El primer registro requiere conexión a internet", NivelVisual.ALTO_ROJO)
                }
            }
            item {
                TarjetaBase {
                    CampoTexto(valor = nombre, onValorChange = { nombre = it }, etiqueta = "Nombre completo")
                    Spacer(modifier = Modifier.height(8.dp))
                    CampoTexto(valor = telefono, onValorChange = { telefono = it }, etiqueta = "Teléfono")
                    Spacer(modifier = Modifier.height(8.dp))
                    CampoTexto(valor = correo, onValorChange = { correo = it }, etiqueta = "Correo (opcional)")
                    Spacer(modifier = Modifier.height(8.dp))
                    CampoTexto(valor = password, onValorChange = { password = it }, etiqueta = "Contraseña")
                }
            }
            item {
                TarjetaBase {
                    Text("Vereda en Curumaní", style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(CurumaniCatalogos.veredas) { v ->
                            AgroPillChip(
                                texto = v.nombre,
                                selected = veredaId == v.id,
                                onClick = { veredaId = v.id },
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Cultivos", style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AgroPillChip(texto = "Cacao", selected = cacao, onClick = { cacao = !cacao })
                        AgroPillChip(texto = "Plátano", selected = platano, onClick = { platano = !platano })
                    }
                }
            }
            item {
                TarjetaBase {
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { consentimiento = !consentimiento },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(checked = consentimiento, onCheckedChange = { consentimiento = it })
                        Text(
                            text = "Acepto el tratamiento de mis datos personales según la Ley 1581 (${AppConstants.CONSENT_VERSION}).",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
            item {
                val cultivos = buildList {
                    if (cacao) add(AppConstants.CULTIVO_CACAO)
                    if (platano) add(AppConstants.CULTIVO_PLATANO)
                }
                BotonPrimario(
                    texto = "Crear cuenta",
                    enabled = consentimiento && isOnline,
                    onClick = { onRegistrar(nombre, telefono, correo, password, veredaId, cultivos, consentimiento) },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WhatsappAyudaScreen(
    perfil: PerfilEntity?,
    diagnostico: DiagnosticoEntity?,
    contactos: List<CatalogoEntity>,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val contacto = contactos.firstOrNull()
    val telefono = contacto?.descripcion?.takeIf { it.isNotBlank() } ?: "Por asignar"
    val nombreContacto = contacto?.titulo ?: "Técnico agrícola · Por asignar"
    val vereda = perfil?.veredaNombre ?: "Curumaní"
    val pct = diagnostico?.let { (it.confianza * 100).toInt() }
    val url = if (telefono != "Por asignar") {
        WhatsAppLinkBuilder.buildWaMeUrl(
            telefono = telefono,
            nombreAgricultor = perfil?.nombre ?: "Productor",
            vereda = vereda,
            lote = diagnostico?.loteNombre,
            diagnostico = diagnostico?.nombreEnfermedad,
            confianzaPct = pct,
        )
    } else ""

    Column(modifier = Modifier.fillMaxSize().background(AgroColors.Bg)) {
        TopAppBar(
            title = { Text("Ayuda por WhatsApp", style = MaterialTheme.typography.titleLarge) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = AgroColors.Surface),
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                TarjetaBase {
                    Text("Contacto asignado", style = MaterialTheme.typography.titleSmall)
                    Text(nombreContacto, style = MaterialTheme.typography.titleMedium)
                    Text("Teléfono: $telefono", style = MaterialTheme.typography.bodySmall, color = AgroColors.Muted)
                    if (contacto?.esEjemplo == true) {
                        Spacer(modifier = Modifier.height(6.dp))
                        ChipNivel(AppConstants.DEMO_BADGE, NivelVisual.MEDIO_AMARILLO)
                    }
                }
            }
            item {
                TarjetaBase {
                    Text("Vista previa del mensaje precargado", style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("• Agricultor: ${perfil?.nombre ?: "Productor"}")
                    Text("• Vereda: $vereda")
                    if (!diagnostico?.loteNombre.isNullOrBlank()) Text("• Lote: ${diagnostico?.loteNombre}")
                    if (diagnostico != null) {
                        Text("• Diagnóstico: ${diagnostico.nombreEnfermedad} (${pct ?: 0}% confianza)")
                    }
                }
            }
            item {
                BotonPrimario(
                    texto = "Abrir WhatsApp con mensaje",
                    icono = Icons.Filled.Chat,
                    enabled = telefono != "Por asignar",
                    onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                        context.startActivity(intent)
                    },
                )
            }
            if (diagnostico != null && diagnostico.fotoAutorizada && diagnostico.fotoUri.startsWith("content://")) {
                item {
                    BotonSecundario(
                        texto = "Compartir foto opcional",
                        icono = Icons.Filled.Share,
                        onClick = {
                            val share = Intent(Intent.ACTION_SEND).apply {
                                type = "image/jpeg"
                                putExtra(Intent.EXTRA_STREAM, Uri.parse(diagnostico.fotoUri))
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(Intent.createChooser(share, "Compartir foto con técnico"))
                        },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ColaSyncScreen(
    cola: List<ColaSyncEntity>,
    metaSync: Map<String, String>,
    isOnline: Boolean,
    sincronizando: Boolean,
    onBack: () -> Unit,
    onSincronizarAhora: () -> Unit,
    onLimpiarAplicadas: () -> Unit,
) {
    val dateFmt = remember { SimpleDateFormat("dd/MM HH:mm:ss", Locale("es", "CO")) }
    val conflicto = metaSync["last_conflict_notice"]
    val fallidasMax = cola.count { it.intentos >= AppConstants.MAX_SYNC_RETRIES && it.estado != AppConstants.SYNC_APLICADA }

    Column(modifier = Modifier.fillMaxSize().background(AgroColors.Bg)) {
        TopAppBar(
            title = { Text("Cola de sincronización", style = MaterialTheme.typography.titleLarge) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = AgroColors.Surface),
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (!conflicto.isNullOrBlank()) {
                item {
                    TarjetaBase(containerColor = AgroColors.WarnSoft) {
                        Text("Aviso de conflicto (updated_at)", style = MaterialTheme.typography.titleSmall)
                        Text(conflicto, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            if (fallidasMax > 0) {
                item {
                    TarjetaBase(containerColor = AgroColors.DangerSoft) {
                        Text(
                            text = "$fallidasMax operación(es) superaron los ${AppConstants.MAX_SYNC_RETRIES} reintentos. Revisa la conexión o reintenta manualmente.",
                            style = MaterialTheme.typography.bodySmall,
                            color = AgroColors.Danger,
                        )
                    }
                }
            }

            item {
                if (sincronizando) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = AgroColors.Primary)
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BotonPrimario(
                            texto = if (isOnline) "Sincronizar ahora" else "Sin conexión",
                            enabled = isOnline,
                            icono = Icons.Filled.Sync,
                            onClick = onSincronizarAhora,
                            modifier = Modifier.weight(1f),
                        )
                        BotonSecundario(
                            texto = "Limpiar ok",
                            onClick = onLimpiarAplicadas,
                            modifier = Modifier.weight(0.7f),
                        )
                    }
                }
            }

            if (cola.isEmpty()) {
                item {
                    TarjetaBase {
                        Text("Cola vacía", style = MaterialTheme.typography.titleSmall)
                        Text("Todas las operaciones locales están al día.", style = MaterialTheme.typography.bodySmall, color = AgroColors.Muted)
                    }
                }
            } else {
                items(cola, key = { it.opId }) { op ->
                    val nivel = when (op.estado) {
                        AppConstants.SYNC_APLICADA -> NivelVisual.BAJO_VERDE
                        AppConstants.SYNC_RECHAZADA -> NivelVisual.ALTO_ROJO
                        else -> NivelVisual.MEDIO_AMARILLO
                    }
                    TarjetaBase {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("${op.tipo} · ${op.entidad}", style = MaterialTheme.typography.titleSmall)
                            ChipNivel(op.estado, nivel)
                        }
                        Text(
                            text = "Creado: ${dateFmt.format(Date(op.creadoAt))} · Reintentos: ${op.intentos}",
                            style = MaterialTheme.typography.labelSmall,
                            color = AgroColors.Muted,
                        )
                        if (!op.ultimoError.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(op.ultimoError, style = MaterialTheme.typography.bodySmall, color = AgroColors.Danger)
                        }
                    }
                }
            }
        }
    }
}
