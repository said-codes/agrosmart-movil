package com.example.agrosmart.features.finca

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.agrosmart.core.AppConstants
import com.example.agrosmart.core.CurumaniCatalogos
import com.example.agrosmart.core.DosisCalculator
import com.example.agrosmart.core.InventarioSemaforo
import com.example.agrosmart.core.ResultadoCalculoDosis
import com.example.agrosmart.core.SemaforoEstado
import com.example.agrosmart.data.local.AplicacionEntity
import com.example.agrosmart.data.local.CatalogoEntity
import com.example.agrosmart.data.local.InsumoEntity
import com.example.agrosmart.data.local.LoteEntity
import com.example.agrosmart.data.remote.RacionCalculoResponse
import com.example.agrosmart.ui.components.AgroPillChip
import com.example.agrosmart.ui.components.AvisoPiePantalla
import com.example.agrosmart.ui.components.BotonPrimario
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
fun FincaHubScreen(
    lotes: List<LoteEntity>,
    insumos: List<InsumoEntity>,
    aplicaciones: List<AplicacionEntity>,
    onAbrirLotes: () -> Unit,
    onAbrirDosis: () -> Unit,
    onAbrirInventario: () -> Unit,
    onAbrirRaciones: () -> Unit,
) {
    val rojos = insumos.count { InventarioSemaforo.calcular(it) == SemaforoEstado.ROJO }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AgroColors.Bg),
    ) {
        TopAppBar(
            title = { Text("Mi finca", style = MaterialTheme.typography.titleLarge) },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = AgroColors.Surface),
        )
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                TarjetaBase(onClick = onAbrirDosis) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Filled.Calculate, contentDescription = null, tint = AgroColors.Primary, modifier = Modifier.size(28.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Dosis y Bitácora", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${aplicaciones.size} aplicación(es) · Tablas vigentes (RN-05)",
                                style = MaterialTheme.typography.bodySmall,
                                color = AgroColors.Muted,
                            )
                        }
                    }
                }
            }
            item {
                TarjetaBase(onClick = onAbrirInventario) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Filled.Inventory2, contentDescription = null, tint = if (rojos > 0) AgroColors.Danger else AgroColors.Primary, modifier = Modifier.size(28.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Inventario de insumos", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${insumos.size} insumo(s) · $rojos en semáforo rojo",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (rojos > 0) AgroColors.Danger else AgroColors.Muted,
                            )
                        }
                    }
                }
            }
            item {
                TarjetaBase(onClick = onAbrirLotes) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Filled.Agriculture, contentDescription = null, tint = AgroColors.Cacao, modifier = Modifier.size(28.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Lotes de cultivo", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${lotes.size} lote(s) registrados offline",
                                style = MaterialTheme.typography.bodySmall,
                                color = AgroColors.Muted,
                            )
                        }
                    }
                }
            }
            item {
                TarjetaBase(onClick = onAbrirRaciones) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Filled.Pets, contentDescription = null, tint = AgroColors.Cacao, modifier = Modifier.size(28.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Ración porcina", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Cálculo en línea con aviso veterinario (RN-10)",
                                style = MaterialTheme.typography.bodySmall,
                                color = AgroColors.Muted,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LotesScreen(
    lotes: List<LoteEntity>,
    defaultVeredaId: String,
    onBack: () -> Unit,
    onGuardarLote: (id: String?, nombre: String, cultivo: String, areaHa: Double, plantas: Int, veredaId: String) -> Unit,
    onEliminarLote: (String) -> Unit,
) {
    var showDialog by remember { mutableStateOf(false) }
    var nombre by remember { mutableStateOf("") }
    var cultivo by remember { mutableStateOf(AppConstants.CULTIVO_CACAO) }
    var areaTxt by remember { mutableStateOf("1.5") }
    var plantasTxt by remember { mutableStateOf("1200") }

    Box(modifier = Modifier.fillMaxSize().background(AgroColors.Bg)) {
        Column(modifier = Modifier.fillMaxSize()) {
            TopAppBar(
                title = { Text("Mis lotes", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AgroColors.Surface),
            )

            if (lotes.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Agrega tu primer lote de cacao o plátano para calcular dosis y registrar aplicaciones.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AgroColors.Muted,
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(lotes, key = { it.id }) { lote ->
                        TarjetaBase {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(lote.nombre, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "${lote.cultivo.uppercase()} · ${lote.areaHa} ha · ${lote.plantasCount} plantas",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AgroColors.Muted,
                                    )
                                    Text(
                                        text = "Vereda: ${CurumaniCatalogos.nombreVereda(lote.veredaId)} · Cola: ${lote.syncEstado}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AgroColors.Primary,
                                    )
                                }
                                IconButton(onClick = { onEliminarLote(lote.id) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Eliminar lote", tint = AgroColors.Danger)
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = {
                nombre = ""
                areaTxt = "1.0"
                plantasTxt = "900"
                showDialog = true
            },
            containerColor = AgroColors.Primary,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("fab_nuevo_lote"),
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Agregar lote")
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            containerColor = AgroColors.Surface,
            title = { Text("Nuevo lote") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    CampoTexto(valor = nombre, onValorChange = { nombre = it }, etiqueta = "Nombre del lote", placeholder = "Ej. Lote La Loma")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AgroPillChip(texto = "Cacao", selected = cultivo == AppConstants.CULTIVO_CACAO, onClick = { cultivo = AppConstants.CULTIVO_CACAO })
                        AgroPillChip(texto = "Plátano", selected = cultivo == AppConstants.CULTIVO_PLATANO, onClick = { cultivo = AppConstants.CULTIVO_PLATANO })
                    }
                    CampoTexto(
                        valor = areaTxt,
                        onValorChange = { areaTxt = it },
                        etiqueta = "Área (hectáreas)",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    )
                    CampoTexto(
                        valor = plantasTxt,
                        onValorChange = { plantasTxt = it },
                        etiqueta = "Cantidad de plantas",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val area = areaTxt.toDoubleOrNull() ?: 1.0
                        val plantas = plantasTxt.toIntOrNull() ?: 500
                        if (nombre.isNotBlank()) {
                            onGuardarLote(null, nombre, cultivo, area, plantas, defaultVeredaId)
                            showDialog = false
                        }
                    }
                ) { Text("Guardar", color = AgroColors.Primary) }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Cancelar", color = AgroColors.Muted) }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventarioScreen(
    insumos: List<InsumoEntity>,
    onBack: (() -> Unit)? = null,
    onAbrirDosis: (() -> Unit)? = null,
    onAbrirLotes: (() -> Unit)? = null,
    onGuardarInsumo: (id: String?, nombre: String, categoria: String, cantidad: Double, unidad: String, fechaVencimientoMs: Long, loteAsociado: String, notas: String) -> Unit,
    onEliminarInsumo: (String) -> Unit,
) {
    var showDialog by remember { mutableStateOf(false) }
    var nombre by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf("Fungicida") }
    var cantidadTxt by remember { mutableStateOf("2.0") }
    var unidad by remember { mutableStateOf("kg") }
    var diasOffset by remember { mutableLongStateOf(90L) }
    val dateFmt = remember { SimpleDateFormat("dd/MM/yyyy", Locale("es", "CO")) }

    val rojos = insumos.count { InventarioSemaforo.calcular(it) == SemaforoEstado.ROJO }
    val amarillos = insumos.count { InventarioSemaforo.calcular(it) == SemaforoEstado.AMARILLO }
    val verdes = insumos.count { InventarioSemaforo.calcular(it) == SemaforoEstado.VERDE }

    Box(modifier = Modifier.fillMaxSize().background(AgroColors.Bg)) {
        Column(modifier = Modifier.fillMaxSize()) {
            TopAppBar(
                title = { Text("Inventario", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    if (onBack != null) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AgroColors.Surface),
            )

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (onAbrirDosis != null || onAbrirLotes != null) {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (onAbrirDosis != null) {
                                item {
                                    AgroPillChip(texto = "Dosis y Bitácora", selected = false, onClick = onAbrirDosis)
                                }
                            }
                            if (onAbrirLotes != null) {
                                item {
                                    AgroPillChip(texto = "Mis Lotes", selected = false, onClick = onAbrirLotes)
                                }
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ChipNivel("Rojo: $rojos", NivelVisual.ALTO_ROJO, modifier = Modifier.weight(1f))
                        ChipNivel("Amarillo: $amarillos", NivelVisual.MEDIO_AMARILLO, modifier = Modifier.weight(1f))
                        ChipNivel("Verde: $verdes", NivelVisual.BAJO_VERDE, modifier = Modifier.weight(1f))
                    }
                }

                if (insumos.isEmpty()) {
                    item {
                        TarjetaBase {
                            Text("Sin insumos registrados", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "Toca + para registrar fungicidas, abonos o herramientas con control de vencimiento.",
                                style = MaterialTheme.typography.bodySmall,
                                color = AgroColors.Muted,
                            )
                        }
                    }
                } else {
                    items(insumos, key = { it.id }) { insumo ->
                        val estado = InventarioSemaforo.calcular(insumo)
                        val dias = InventarioSemaforo.diasRestantes(insumo.fechaVencimientoEpochMs)
                        val nivel = when (estado) {
                            SemaforoEstado.ROJO -> NivelVisual.ALTO_ROJO
                            SemaforoEstado.AMARILLO -> NivelVisual.MEDIO_AMARILLO
                            SemaforoEstado.VERDE -> NivelVisual.BAJO_VERDE
                        }
                        val label = when {
                            insumo.cantidad <= 0.0 -> "Agotado"
                            dias == 0L -> "Vencido"
                            else -> "$dias días"
                        }
                        TarjetaBase {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(insumo.nombre, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "${insumo.categoria} · ${insumo.cantidad} ${insumo.unidad} · Vence ${dateFmt.format(Date(insumo.fechaVencimientoEpochMs))}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AgroColors.Muted,
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    ChipNivel(texto = label, nivel = nivel)
                                    IconButton(onClick = { onEliminarInsumo(insumo.id) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Eliminar insumo", tint = AgroColors.Muted)
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    AvisoPiePantalla("Semáforo RN-06: rojo ≤30 días, vencido o agotado; amarillo 31–60 días; verde >60 días.")
                }
            }
        }

        FloatingActionButton(
            onClick = {
                nombre = ""
                cantidadTxt = "2.0"
                diasOffset = 90L
                showDialog = true
            },
            containerColor = AgroColors.Primary,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("fab_nuevo_insumo"),
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Agregar insumo")
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            containerColor = AgroColors.Surface,
            title = { Text("Registrar insumo") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CampoTexto(valor = nombre, onValorChange = { nombre = it }, etiqueta = "Nombre", placeholder = "Oxicloruro de Cobre")
                    CampoTexto(valor = categoria, onValorChange = { categoria = it }, etiqueta = "Categoría")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CampoTexto(
                            valor = cantidadTxt,
                            onValorChange = { cantidadTxt = it },
                            etiqueta = "Cantidad",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                        )
                        CampoTexto(
                            valor = unidad,
                            onValorChange = { unidad = it },
                            etiqueta = "Unidad",
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Text("Vencimiento rápido:", style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item { AgroPillChip(texto = "15d (Rojo)", selected = diasOffset == 15L, onClick = { diasOffset = 15L }) }
                        item { AgroPillChip(texto = "45d (Amar.)", selected = diasOffset == 45L, onClick = { diasOffset = 45L }) }
                        item { AgroPillChip(texto = "120d (Verde)", selected = diasOffset == 120L, onClick = { diasOffset = 120L }) }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val qty = cantidadTxt.toDoubleOrNull() ?: 0.0
                        val vencMs = System.currentTimeMillis() + diasOffset * 24L * 60L * 60L * 1000L
                        if (nombre.isNotBlank()) {
                            onGuardarInsumo(null, nombre, categoria, qty, unidad, vencMs, "", "")
                            showDialog = false
                        }
                    }
                ) { Text("Guardar", color = AgroColors.Primary) }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Cancelar", color = AgroColors.Muted) }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DosisBitacoraScreen(
    catalogo: List<CatalogoEntity>,
    lotes: List<LoteEntity>,
    insumos: List<InsumoEntity>,
    aplicaciones: List<AplicacionEntity>,
    onBack: () -> Unit,
    onRegistrarAplicacion: (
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
    ) -> Unit,
    onExportarPdf: () -> Uri,
) {
    val context = LocalContext.current
    var tab by remember { mutableIntStateOf(0) }
    val dosisCatalogo = catalogo.filter { it.tipo == "dosis" }
    var selectedDosisId by remember(dosisCatalogo) { mutableStateOf(dosisCatalogo.firstOrNull()?.id) }
    var porHectarea by remember { mutableStateOf(true) }
    var baseTxt by remember { mutableStateOf("1.5") }
    var selectedLoteId by remember(lotes) { mutableStateOf(lotes.firstOrNull()?.id) }
    var descontarInventario by remember { mutableStateOf(false) }
    var observaciones by remember { mutableStateOf("") }

    val selectedCatalogo = dosisCatalogo.firstOrNull { it.id == selectedDosisId }
    val baseValor = baseTxt.toDoubleOrNull() ?: 0.0
    val resultado = DosisCalculator.calcular(selectedCatalogo, baseValor, porHectarea)
    val dateFmt = remember { SimpleDateFormat("dd MMM · HH:mm", Locale("es", "CO")) }

    Column(modifier = Modifier.fillMaxSize().background(AgroColors.Bg)) {
        TopAppBar(
            title = { Text("Dosis y Bitácora", style = MaterialTheme.typography.titleLarge) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
            },
            actions = {
                IconButton(
                    onClick = {
                        val uri = onExportarPdf()
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "application/pdf"
                            putExtra(Intent.EXTRA_STREAM, uri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(Intent.createChooser(intent, "Compartir PDF"))
                    }
                ) {
                    Icon(Icons.Filled.PictureAsPdf, contentDescription = "Exportar PDF", tint = AgroColors.Primary)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = AgroColors.Surface),
        )

        Box(modifier = Modifier.fillMaxWidth().background(AgroColors.Surface).padding(horizontal = 16.dp, vertical = 8.dp)) {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = tab == 0,
                    onClick = { tab = 0 },
                    shape = SegmentedButtonDefaults.itemShape(0, 2),
                ) { Text("Calculadora (RN-05)") }
                SegmentedButton(
                    selected = tab == 1,
                    onClick = { tab = 1 },
                    shape = SegmentedButtonDefaults.itemShape(1, 2),
                ) { Text("Bitácora (${aplicaciones.size})") }
            }
        }

        if (tab == 0) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    TarjetaBase {
                        Text("1. Tabla oficial disponible", style = MaterialTheme.typography.titleSmall)
                        Spacer(modifier = Modifier.height(8.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            dosisCatalogo.forEach { cat ->
                                AgroPillChip(
                                    texto = cat.titulo,
                                    selected = selectedDosisId == cat.id,
                                    onClick = { selectedDosisId = cat.id },
                                )
                            }
                        }
                        if (selectedCatalogo != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Fuente: ${selectedCatalogo.fuente}",
                                style = MaterialTheme.typography.bodySmall,
                                color = AgroColors.Muted,
                            )
                        }
                    }
                }

                item {
                    TarjetaBase {
                        Text("2. Base de cálculo", style = MaterialTheme.typography.titleSmall)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AgroPillChip(texto = "Por hectáreas", selected = porHectarea, onClick = { porHectarea = true })
                            AgroPillChip(texto = "Por plantas", selected = !porHectarea, onClick = { porHectarea = false })
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        CampoTexto(
                            valor = baseTxt,
                            onValorChange = { baseTxt = it },
                            etiqueta = if (porHectarea) "Área (hectáreas)" else "Número de plantas",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        )
                    }
                }

                item {
                    when (resultado) {
                        is ResultadoCalculoDosis.Valido -> {
                            TarjetaBase(
                                containerColor = AgroColors.PrimarySoft,
                                borderColor = AgroColors.Primary.copy(alpha = 0.3f),
                            ) {
                                if (resultado.esEjemplo) {
                                    ChipNivel(AppConstants.DEMO_BADGE, NivelVisual.MEDIO_AMARILLO)
                                    Spacer(modifier = Modifier.height(6.dp))
                                }
                                Text("Dosis sugerida según tabla", style = MaterialTheme.typography.labelMedium, color = AgroColors.PrimaryDark)
                                Text(
                                    text = String.format(Locale.US, "%.2f %s", resultado.totalDosis, resultado.unidad),
                                    style = MaterialTheme.typography.displaySmall,
                                    color = AgroColors.PrimaryDark,
                                )
                                Text(resultado.fuente, style = MaterialTheme.typography.bodySmall, color = AgroColors.Ink)
                            }
                        }
                        is ResultadoCalculoDosis.NoDisponible -> {
                            TarjetaBase(
                                containerColor = AgroColors.DangerSoft,
                                borderColor = AgroColors.Danger.copy(alpha = 0.3f),
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Filled.Warning, contentDescription = null, tint = AgroColors.Danger)
                                    Text(resultado.motivo, style = MaterialTheme.typography.bodyMedium, color = AgroColors.Danger)
                                }
                            }
                        }
                    }
                }

                if (resultado is ResultadoCalculoDosis.Valido) {
                    item {
                        TarjetaBase {
                            Text("Guardar en bitácora", style = MaterialTheme.typography.titleSmall)
                            Spacer(modifier = Modifier.height(8.dp))
                            if (lotes.isNotEmpty()) {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(lotes) { l ->
                                        AgroPillChip(
                                            texto = l.nombre,
                                            selected = selectedLoteId == l.id,
                                            onClick = { selectedLoteId = l.id },
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                            CampoTexto(
                                valor = observaciones,
                                onValorChange = { observaciones = it },
                                etiqueta = "Observaciones opcionales",
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            val matchingInsumo = insumos.firstOrNull {
                                selectedCatalogo?.titulo?.contains(it.nombre, ignoreCase = true) == true
                            }
                            if (matchingInsumo != null) {
                                InterruptorConTexto(
                                    titulo = "Descontar de inventario (${matchingInsumo.nombre})",
                                    subtitulo = "Disponible: ${matchingInsumo.cantidad} ${matchingInsumo.unidad}",
                                    checked = descontarInventario,
                                    onCheckedChange = { descontarInventario = it },
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                            BotonPrimario(
                                texto = "Registrar aplicación en bitácora",
                                onClick = {
                                    val lote = lotes.firstOrNull { it.id == selectedLoteId }
                                    onRegistrarAplicacion(
                                        lote?.id ?: "lote-general",
                                        lote?.nombre ?: "Lote general",
                                        matchingInsumo?.id,
                                        selectedCatalogo?.titulo ?: "Insumo",
                                        resultado.totalDosis,
                                        resultado.unidad,
                                        if (porHectarea) "por_ha" else "por_planta",
                                        baseValor,
                                        observaciones,
                                        descontarInventario,
                                    )
                                    tab = 1
                                },
                            )
                        }
                    }
                }

                item {
                    AvisoPiePantalla("RN-05: Solo se calculan dosis con tablas vigentes y fuente verificada.")
                }
            }
        } else {
            if (aplicaciones.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Text("Aún no hay aplicaciones en la bitácora.", style = MaterialTheme.typography.bodyMedium, color = AgroColors.Muted)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(aplicaciones, key = { it.id }) { app ->
                        TarjetaBase {
                            Text(app.insumoNombre, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Lote: ${app.loteNombre} · Dosis: ${String.format(Locale.US, "%.2f", app.dosisCalculada)} ${app.unidadDosis}",
                                style = MaterialTheme.typography.bodySmall,
                                color = AgroColors.Ink,
                            )
                            Text(
                                text = "${dateFmt.format(Date(app.fechaEpochMs))} · Cola: ${app.syncEstado}",
                                style = MaterialTheme.typography.labelSmall,
                                color = AgroColors.Muted,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RacionPorcinaScreen(
    isOnline: Boolean,
    loading: Boolean,
    resultado: RacionCalculoResponse?,
    onBack: () -> Unit,
    onCalcular: (etapa: String, pesoKg: Double, cantidad: Int, insumo: String) -> Unit,
) {
    var etapa by remember { mutableStateOf("levante") }
    var pesoTxt by remember { mutableStateOf("35") }
    var cantidadTxt by remember { mutableStateOf("6") }
    var insumo by remember { mutableStateOf("Maíz + concentrado comercial") }

    Column(modifier = Modifier.fillMaxSize().background(AgroColors.Bg)) {
        TopAppBar(
            title = { Text("Ración porcina", style = MaterialTheme.typography.titleLarge) },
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
                    TarjetaBase(
                        containerColor = AgroColors.DangerSoft,
                        borderColor = AgroColors.Danger.copy(alpha = 0.35f),
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CloudOff, contentDescription = null, tint = AgroColors.Danger)
                            Column {
                                Text("Necesita conexión", style = MaterialTheme.typography.titleSmall, color = AgroColors.Danger)
                                Text(
                                    "El cálculo de ración porcina se ejecuta únicamente en línea mediante la API P1.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AgroColors.Ink,
                                )
                            }
                        }
                    }
                }
            }

            item {
                TarjetaBase {
                    Text("Datos del corral", style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf("precebo", "levante", "ceba")) { e ->
                            AgroPillChip(
                                texto = e.replaceFirstChar { it.uppercase() },
                                selected = etapa == e,
                                onClick = { etapa = e },
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    CampoTexto(
                        valor = pesoTxt,
                        onValorChange = { pesoTxt = it },
                        etiqueta = "Peso promedio (kg)",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    CampoTexto(
                        valor = cantidadTxt,
                        onValorChange = { cantidadTxt = it },
                        etiqueta = "Cantidad de animales",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    CampoTexto(
                        valor = insumo,
                        onValorChange = { insumo = it },
                        etiqueta = "Alimento disponible",
                    )
                }
            }

            item {
                if (loading) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = AgroColors.Primary)
                    }
                } else {
                    BotonPrimario(
                        texto = "Calcular ración en línea",
                        enabled = isOnline,
                        testTag = "btn_calcular_racion",
                        onClick = {
                            onCalcular(
                                etapa,
                                pesoTxt.toDoubleOrNull() ?: 35.0,
                                cantidadTxt.toIntOrNull() ?: 1,
                                insumo,
                            )
                        },
                    )
                }
            }

            if (resultado != null) {
                item {
                    TarjetaBase(containerColor = AgroColors.PrimarySoft) {
                        Text("Resultado P1", style = MaterialTheme.typography.titleMedium, color = AgroColors.PrimaryDark)
                        Text("Por animal: ${resultado.racionDiariaKgPorAnimal} kg/día")
                        Text("Total lote: ${resultado.totalDiarioKg} kg/día (${resultado.frecuenciaComidas} comidas)")
                        Text("Agua estimada: ${resultado.aguaLitrosDia} L/día")
                        Text(resultado.observaciones, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            item {
                AvisoPiePantalla("RN-10: ${AppConstants.RN10_AVISO_ZOOTECNISTA}")
            }
        }
    }
}
