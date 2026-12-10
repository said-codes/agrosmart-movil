package com.example.agrosmart.features.diagnostico

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.R
import com.example.agrosmart.core.AppConstants
import com.example.agrosmart.data.local.DiagnosticoEntity
import com.example.agrosmart.data.local.LoteEntity
import com.example.agrosmart.ui.components.AgroPillChip
import com.example.agrosmart.ui.components.AvisoPiePantalla
import com.example.agrosmart.ui.components.BotonPrimario
import com.example.agrosmart.ui.components.BotonSecundario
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
fun CamaraDiagnosticoScreen(
    lotes: List<LoteEntity>,
    procesando: Boolean,
    crearArchivoTemporal: () -> Uri,
    onAnalizarImagen: (fotoUri: String, sampleHint: String, cultivo: String, fotoAutorizada: Boolean, loteId: String?, loteNombre: String?) -> Unit,
    onVerHistorial: () -> Unit,
) {
    val context = LocalContext.current
    var cultivo by remember { mutableStateOf(AppConstants.CULTIVO_CACAO) }
    var fotoAutorizada by remember { mutableStateOf(false) }
    var selectedLoteId by remember { mutableStateOf<String?>(null) }
    var permisoCamaraDenegado by remember { mutableStateOf(false) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val selectedLote = lotes.firstOrNull { it.id == selectedLoteId }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onAnalizarImagen(
                uri.toString(),
                uri.lastPathSegment ?: "foto_galeria",
                cultivo,
                fotoAutorizada,
                selectedLote?.id,
                selectedLote?.nombre,
            )
        }
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            onAnalizarImagen(
                uri.toString(),
                "camara_${System.currentTimeMillis()}",
                cultivo,
                fotoAutorizada,
                selectedLote?.id,
                selectedLote?.nombre,
            )
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permisoCamaraDenegado = false
            val uri = crearArchivoTemporal()
            pendingCameraUri = uri
            takePictureLauncher.launch(uri)
        } else {
            permisoCamaraDenegado = true
            galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }
    }

    // Pantalla 02: Fondo verde oscuro (#1B4D2E), marco punteado blanco
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AgroColors.PrimaryDark),
    ) {
        TopAppBar(
            title = {
                Text(
                    "Diagnóstico por foto",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                )
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = AgroColors.PrimaryDark),
            actions = {
                Text(
                    text = "Historial",
                    style = MaterialTheme.typography.labelLarge,
                    color = AgroColors.PrimarySoft,
                    modifier = Modifier
                        .clickable(onClick = onVerHistorial)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                )
            },
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AgroPillChip(
                            texto = "Cacao · Moniliasis",
                            selected = cultivo == AppConstants.CULTIVO_CACAO,
                            onClick = { cultivo = AppConstants.CULTIVO_CACAO },
                            testTag = "chip_cultivo_cacao",
                        )
                        AgroPillChip(
                            texto = "Plátano · Sigatoka",
                            selected = cultivo == AppConstants.CULTIVO_PLATANO,
                            onClick = { cultivo = AppConstants.CULTIVO_PLATANO },
                            testTag = "chip_cultivo_platano",
                        )
                    }
                }
            }

            // Marco punteado blanco sobre fondo verde oscuro #1B4D2E
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(216.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(AgroColors.Dark.copy(alpha = 0.45f)),
                ) {
                    Image(
                        painter = painterResource(
                            id = if (cultivo == AppConstants.CULTIVO_CACAO) {
                                R.drawable.img_cacao_moniliasis_1796924503657
                            } else {
                                R.drawable.img_platano_sigatoka_1796924505708
                            }
                        ),
                        contentDescription = "Marco de encuadre para diagnóstico",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp)
                            .clip(RoundedCornerShape(12.dp)),
                    )

                    Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                        drawRoundRect(
                            color = Color.White,
                            cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx()),
                            style = Stroke(
                                width = 2.5.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 12f), 0f),
                            ),
                        )
                    }

                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 16.dp, start = 20.dp, end = 20.dp)
                            .clip(RoundedCornerShape(50.dp))
                            .background(AgroColors.PrimaryDark.copy(alpha = 0.88f))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = if (cultivo == AppConstants.CULTIVO_CACAO) {
                                "Ubica la mazorca dentro del marco punteado (15–25 cm)"
                            } else {
                                "Enfoca las manchas de la hoja dentro del marco punteado"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }

            item {
                ChipNivel(
                    texto = "Sin conexión requerido · Análisis en tu teléfono",
                    nivel = NivelVisual.BAJO_VERDE,
                    icono = Icons.Filled.CloudOff,
                )
            }

            if (lotes.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            "Lote opcional",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                AgroPillChip(
                                    texto = "Sin lote",
                                    selected = selectedLoteId == null,
                                    onClick = { selectedLoteId = null },
                                )
                            }
                            items(lotes) { lote ->
                                AgroPillChip(
                                    texto = lote.nombre,
                                    selected = selectedLoteId == lote.id,
                                    onClick = { selectedLoteId = lote.id },
                                )
                            }
                        }
                    }
                }
            }

            item {
                InterruptorConTexto(
                    titulo = "Autorizo guardar la foto (RN-08)",
                    subtitulo = "Solo si autorizas se adjuntará la imagen al historial o reporte.",
                    checked = fotoAutorizada,
                    onCheckedChange = { fotoAutorizada = it },
                    testTag = "switch_autorizar_foto",
                )
            }

            if (permisoCamaraDenegado) {
                item {
                    TarjetaBase(
                        containerColor = AgroColors.WarnSoft,
                        borderColor = AgroColors.Warn.copy(alpha = 0.4f),
                    ) {
                        Text(
                            text = "Permiso de cámara denegado. Selecciona una foto desde tu galería o usa las muestras de prueba.",
                            style = MaterialTheme.typography.bodySmall,
                            color = AgroColors.Ink,
                        )
                    }
                }
            }

            item {
                if (procesando) {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = Color.White)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Analizando imagen en el teléfono...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White,
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        BotonPrimario(
                            texto = "Tomar foto ahora",
                            icono = Icons.Filled.CameraAlt,
                            testTag = "btn_tomar_foto",
                            onClick = {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.CAMERA,
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) {
                                    val uri = crearArchivoTemporal()
                                    pendingCameraUri = uri
                                    takePictureLauncher.launch(uri)
                                } else {
                                    permissionLauncher.launch(Manifest.permission.CAMERA)
                                }
                            },
                        )
                        BotonSecundario(
                            texto = "Elegir foto de galería",
                            icono = Icons.Filled.PhotoLibrary,
                            testTag = "btn_galeria",
                            onClick = {
                                galleryLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                        )
                    }
                }
            }

            item {
                TarjetaBase {
                    Text(
                        text = "Muestras de campo para prueba rápida",
                        style = MaterialTheme.typography.titleSmall,
                        color = AgroColors.Ink,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        BotonSecundario(
                            texto = if (cultivo == AppConstants.CULTIVO_CACAO) "Probar Moniliasis" else "Probar Sigatoka",
                            onClick = {
                                val hint = if (cultivo == AppConstants.CULTIVO_CACAO) "moniliasis" else "sigatoka"
                                onAnalizarImagen(
                                    "sample://$hint",
                                    hint,
                                    cultivo,
                                    fotoAutorizada,
                                    selectedLote?.id,
                                    selectedLote?.nombre,
                                )
                            },
                            modifier = Modifier.weight(1f),
                            testTag = "btn_muestra_positiva",
                        )
                        BotonSecundario(
                            texto = "Borrosa (<70%)",
                            onClick = {
                                onAnalizarImagen(
                                    "sample://borrosa",
                                    "borrosa",
                                    cultivo,
                                    fotoAutorizada,
                                    selectedLote?.id,
                                    selectedLote?.nombre,
                                )
                            },
                            modifier = Modifier.weight(1f),
                            testTag = "btn_muestra_borrosa",
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Las fotos solo se almacenan si activas la autorización (RN-08).",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.72f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultadoDiagnosticoScreen(
    diagnostico: DiagnosticoEntity?,
    onBack: () -> Unit,
    onTomarOtraFoto: () -> Unit,
    onEscuchar: (String) -> Unit,
    onReportarCaso: (String) -> Unit,
    onAyudaWhatsapp: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AgroColors.Bg),
    ) {
        TopAppBar(
            title = { Text("Resultado del diagnóstico", style = MaterialTheme.typography.titleLarge) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = AgroColors.Surface),
        )

        if (diagnostico == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Cargando diagnóstico...", style = MaterialTheme.typography.bodyMedium, color = AgroColors.Muted)
            }
            return
        }

        val pct = (diagnostico.confianza * 100).toInt()
        val nivel = when {
            !diagnostico.concluyente -> NivelVisual.MEDIO_AMARILLO
            diagnostico.esPositivo -> NivelVisual.ALTO_ROJO
            else -> NivelVisual.BAJO_VERDE
        }

        // Pantalla 03: Tarjeta principal en tono marrón suave (#F1E7E1) para cacao con texto marrón oscuro (#6D4C41)
        val esCacao = diagnostico.cultivo == AppConstants.CULTIVO_CACAO
        val cardBg = if (esCacao) AgroColors.CacaoSoft else AgroColors.PrimarySoft
        val cardAccentText = if (esCacao) AgroColors.Cacao else AgroColors.PrimaryDark
        val cardBorder = if (esCacao) AgroColors.Cacao.copy(alpha = 0.25f) else AgroColors.Primary.copy(alpha = 0.25f)

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (diagnostico.fotoAutorizada && diagnostico.fotoUri.startsWith("content://")) {
                item {
                    AsyncImage(
                        model = diagnostico.fotoUri,
                        contentDescription = "Foto analizada",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(16.dp)),
                    )
                }
            }

            item {
                TarjetaBase(
                    containerColor = cardBg,
                    borderColor = cardBorder,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ChipNivel(
                            texto = diagnostico.cultivo.replaceFirstChar { it.uppercase() },
                            nivel = if (esCacao) NivelVisual.CACAO else NivelVisual.BAJO_VERDE,
                        )
                        ChipNivel(
                            texto = "Confianza $pct%",
                            nivel = nivel,
                            icono = if (diagnostico.concluyente) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = diagnostico.nombreEnfermedad,
                        style = MaterialTheme.typography.headlineMedium,
                        color = cardAccentText,
                        modifier = Modifier.testTag("resultado_titulo"),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { diagnostico.confianza.coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                        color = when {
                            !diagnostico.concluyente -> AgroColors.Warn
                            diagnostico.esPositivo -> AgroColors.Danger
                            else -> AgroColors.Primary
                        },
                        trackColor = Color.White.copy(alpha = 0.7f),
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = diagnostico.recomendaciones,
                        style = MaterialTheme.typography.bodyLarge,
                        color = cardAccentText,
                    )
                }
            }

            // Read aloud button (TTS es-CO)
            item {
                BotonSecundario(
                    texto = "Escuchar orientación en voz alta",
                    icono = Icons.AutoMirrored.Filled.VolumeUp,
                    testTag = "btn_escuchar_resultado",
                    onClick = {
                        val speech = "${diagnostico.nombreEnfermedad}, confianza del $pct por ciento. ${diagnostico.recomendaciones}. ${AppConstants.RN01_AVISO_FIJO}"
                        onEscuchar(speech)
                    },
                )
            }

            if (!diagnostico.concluyente) {
                item {
                    BotonPrimario(
                        texto = "Tomar otra foto",
                        icono = Icons.Filled.Refresh,
                        testTag = "btn_tomar_otra_foto",
                        onClick = onTomarOtraFoto,
                    )
                }
            } else {
                if (diagnostico.esPositivo) {
                    item {
                        BotonPrimario(
                            texto = "Reportar caso en mi vereda",
                            icono = Icons.Filled.Flag,
                            containerColor = AgroColors.Danger,
                            testTag = "btn_reportar_caso",
                            onClick = { onReportarCaso(diagnostico.id) },
                        )
                    }
                }
                item {
                    BotonSecundario(
                        texto = "Consultar por WhatsApp",
                        icono = Icons.Filled.Chat,
                        testTag = "btn_whatsapp_resultado",
                        onClick = { onAyudaWhatsapp(diagnostico.id) },
                    )
                }
            }

            // Aviso de reglas al pie de pantalla en texto pequeño y gris
            item {
                AvisoPiePantalla(
                    texto = "Orientación automática preliminar · ${AppConstants.RN01_AVISO_FIJO}",
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistorialDiagnosticoScreen(
    diagnosticos: List<DiagnosticoEntity>,
    onBack: () -> Unit,
    onAbrirResultado: (String) -> Unit,
    onExportarPdf: () -> Uri,
) {
    val context = LocalContext.current
    var filtro by remember { mutableStateOf("todos") }
    val dateFmt = remember { SimpleDateFormat("dd MMM · HH:mm", Locale("es", "CO")) }

    val filtrados = diagnosticos.filter { d ->
        when (filtro) {
            "cacao" -> d.cultivo == AppConstants.CULTIVO_CACAO
            "platano" -> d.cultivo == AppConstants.CULTIVO_PLATANO
            "concluyentes" -> d.concluyente
            else -> true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AgroColors.Bg),
    ) {
        TopAppBar(
            title = { Text("Historial de diagnósticos", style = MaterialTheme.typography.titleLarge) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
            },
            actions = {
                IconButton(
                    onClick = {
                        val pdfUri = onExportarPdf()
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "application/pdf"
                            putExtra(Intent.EXTRA_STREAM, pdfUri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Compartir PDF offline"))
                    }
                ) {
                    Icon(Icons.Filled.PictureAsPdf, contentDescription = "Exportar PDF sin conexión", tint = AgroColors.Primary)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = AgroColors.Surface),
        )

        LazyRow(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(
                listOf("todos" to "Todos", "cacao" to "Cacao", "platano" to "Plátano", "concluyentes" to "Concluyentes")
            ) { (key, label) ->
                AgroPillChip(
                    texto = label,
                    selected = filtro == key,
                    onClick = { filtro = key },
                )
            }
        }

        if (filtrados.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Text(
                    text = "Aún no hay diagnósticos en este filtro. Toma una foto para iniciar.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AgroColors.Muted,
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(filtrados, key = { it.id }) { item ->
                    val pct = (item.confianza * 100).toInt()
                    TarjetaBase(onClick = { onAbrirResultado(item.id) }) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = item.nombreEnfermedad,
                                style = MaterialTheme.typography.titleMedium,
                                color = AgroColors.Ink,
                            )
                            ChipNivel(
                                texto = "$pct%",
                                nivel = when {
                                    !item.concluyente -> NivelVisual.MEDIO_AMARILLO
                                    item.esPositivo -> NivelVisual.ALTO_ROJO
                                    else -> NivelVisual.BAJO_VERDE
                                },
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${item.cultivo.uppercase()} · ${dateFmt.format(Date(item.createdAt))} · Cola: ${item.syncEstado}",
                            style = MaterialTheme.typography.bodySmall,
                            color = AgroColors.Muted,
                        )
                    }
                }
            }
        }
    }
}
