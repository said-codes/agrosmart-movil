package com.example.agrosmart.features.clima_mapa

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbCloudy
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.agrosmart.core.AppConstants
import com.example.agrosmart.core.CurumaniCatalogos
import com.example.agrosmart.data.local.CacheClimaEntity
import com.example.agrosmart.data.local.CasoMapaEntity
import com.example.agrosmart.data.local.PerfilEntity
import com.example.agrosmart.ui.components.AgroPillChip
import com.example.agrosmart.ui.components.AvisoPiePantalla
import com.example.agrosmart.ui.components.ChipNivel
import com.example.agrosmart.ui.components.NivelVisual
import com.example.agrosmart.ui.components.TarjetaBase
import com.example.ui.theme.AgroColors
import com.example.ui.theme.InterFontFamily
import org.json.JSONArray
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClimaMapaHubScreen(
    initialTab: Int = 1,
    perfil: PerfilEntity?,
    climaList: List<CacheClimaEntity>,
    casosMapa: List<CasoMapaEntity>,
    isOnline: Boolean,
    onBack: (() -> Unit)? = null,
) {
    var selectedTab by remember { mutableIntStateOf(initialTab) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AgroColors.Bg),
    ) {
        TopAppBar(
            title = {
                Text(
                    text = if (selectedTab == 0) "Alertas climáticas" else "Mapa de casos",
                    style = MaterialTheme.typography.titleLarge,
                )
            },
            navigationIcon = {
                if (onBack != null) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = AgroColors.Surface),
        )

        Box(modifier = Modifier.fillMaxWidth().background(AgroColors.Surface).padding(horizontal = 16.dp, vertical = 8.dp)) {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                ) {
                    Text("Mapa Curumaní")
                }
                SegmentedButton(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                ) {
                    Text("Clima por vereda")
                }
            }
        }

        if (selectedTab == 0) {
            AlertasClimaBody(
                perfil = perfil,
                climaList = climaList,
                isOnline = isOnline,
            )
        } else {
            MapaCasosBody(
                climaList = climaList,
                casosMapa = casosMapa,
            )
        }
    }
}

@Composable
fun AlertasClimaBody(
    perfil: PerfilEntity?,
    climaList: List<CacheClimaEntity>,
    isOnline: Boolean,
) {
    var selectedVeredaId by remember(perfil) {
        mutableStateOf(perfil?.veredaId ?: CurumaniCatalogos.veredas.first().id)
    }
    val clima = climaList.firstOrNull { it.veredaId == selectedVeredaId } ?: climaList.firstOrNull()

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(CurumaniCatalogos.veredas) { v ->
                    AgroPillChip(
                        texto = v.nombre,
                        selected = selectedVeredaId == v.id,
                        onClick = { selectedVeredaId = v.id },
                    )
                }
            }
        }

        if (clima == null) {
            item {
                TarjetaBase {
                    Text("Sin datos climáticos en caché", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Conéctate y sincroniza para recibir alertas y pronóstico de tu vereda.",
                        style = MaterialTheme.typography.bodySmall,
                        color = AgroColors.Muted,
                    )
                }
            }
            return@LazyColumn
        }

        val minsAgo = ((System.currentTimeMillis() - clima.actualizadoAt) / 60_000L).coerceAtLeast(1L)
        val updatedLabel = if (minsAgo < 60) "Actualizado hace $minsAgo min" else "Actualizado hace ${minsAgo / 60} h"
        val nivelVisual = when (clima.nivel.lowercase()) {
            "alto" -> NivelVisual.ALTO_ROJO
            "medio" -> NivelVisual.MEDIO_AMARILLO
            else -> NivelVisual.BAJO_VERDE
        }

        item {
            TarjetaBase {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(clima.veredaNombre, style = MaterialTheme.typography.headlineSmall)
                        Text(
                            text = if (isOnline) updatedLabel else "Modo sin conexión · $updatedLabel",
                            style = MaterialTheme.typography.bodySmall,
                            color = AgroColors.Muted,
                        )
                    }
                    ChipNivel(
                        texto = "Riesgo ${clima.nivel.replaceFirstChar { it.uppercase() }}",
                        nivel = nivelVisual,
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    ClimaKpi(Icons.Filled.Thermostat, "Temperatura", "${clima.temperaturaC}°C")
                    ClimaKpi(Icons.Filled.WaterDrop, "Humedad", "${clima.humedadPct}%")
                    ClimaKpi(Icons.Filled.WbCloudy, "Lluvia 48 h", "${clima.lluvia48hMm} mm")
                }

                Spacer(modifier = Modifier.height(12.dp))
                TarjetaBase(
                    containerColor = AgroColors.Bg,
                    contentPadding = PaddingValues(12.dp),
                ) {
                    Text("Motivo del nivel de riesgo", style = MaterialTheme.typography.labelMedium, color = AgroColors.Primary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(clima.motivo, style = MaterialTheme.typography.bodyMedium, color = AgroColors.Ink)
                }
            }
        }

        item {
            Text("Pronóstico próximos días", style = MaterialTheme.typography.titleMedium)
        }

        val forecastList = parseForecast(clima.pronosticoJson)
        items(forecastList) { day ->
            val dNivel = when (day.nivel.lowercase()) {
                "alto" -> NivelVisual.ALTO_ROJO
                "medio" -> NivelVisual.MEDIO_AMARILLO
                else -> NivelVisual.BAJO_VERDE
            }
            TarjetaBase {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(day.dia, style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "Temp ${day.temp}°C · Lluvia ${day.lluviaMm} mm",
                            style = MaterialTheme.typography.bodySmall,
                            color = AgroColors.Muted,
                        )
                    }
                    ChipNivel(texto = day.nivel.replaceFirstChar { it.uppercase() }, nivel = dNivel)
                }
            }
        }

        if (!isOnline) {
            item {
                ChipNivel(
                    texto = "Mostrando datos almacenados en caché local",
                    nivel = NivelVisual.MEDIO_AMARILLO,
                    icono = Icons.Filled.CloudOff,
                )
            }
        }

        item {
            AvisoPiePantalla("Los niveles de riesgo climático provienen del servidor según historial de lluvia y humedad por vereda.")
        }
    }
}

@Composable
private fun ClimaKpi(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = label, tint = AgroColors.Primary)
        Spacer(modifier = Modifier.height(4.dp))
        Text(value, style = MaterialTheme.typography.titleMedium, color = AgroColors.Ink)
        Text(label, style = MaterialTheme.typography.labelSmall, color = AgroColors.Muted)
    }
}

private data class ForecastDay(
    val dia: String,
    val temp: Double,
    val lluviaMm: Double,
    val nivel: String,
)

private fun parseForecast(json: String): List<ForecastDay> {
    return try {
        val arr = JSONArray(json)
        List(arr.length()) { idx ->
            val obj = arr.getJSONObject(idx)
            ForecastDay(
                dia = obj.optString("dia", "Día ${idx + 1}"),
                temp = obj.optDouble("temp", 30.0),
                lluviaMm = obj.optDouble("lluviaMm", 0.0),
                nivel = obj.optString("nivel", "medio"),
            )
        }
    } catch (_: Exception) {
        emptyList()
    }
}

@Composable
fun MapaCasosBody(
    climaList: List<CacheClimaEntity>,
    casosMapa: List<CasoMapaEntity>,
) {
    var filtroEnfermedad by remember { mutableStateOf("todas") }
    var soloUltimos30Dias by remember { mutableStateOf(true) }
    var selectedVeredaId by remember { mutableStateOf<String?>(null) }

    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    val textMeasurer = rememberTextMeasurer()

    val now = System.currentTimeMillis()
    val cutoff30d = now - 30L * 24 * 60 * 60 * 1000
    val casosFiltrados = casosMapa.filter { c ->
        val matchDisease = when (filtroEnfermedad) {
            "moniliasis" -> c.enfermedad == AppConstants.ENFERMEDAD_MONILIASIS
            "sigatoka" -> c.enfermedad == AppConstants.ENFERMEDAD_SIGATOKA
            else -> true
        }
        val matchFecha = !soloUltimos30Dias || c.fechaEpochMs >= cutoff30d
        val matchVereda = selectedVeredaId == null || c.veredaId == selectedVeredaId
        matchDisease && matchFecha && matchVereda
    }

    val reportados = casosFiltrados.filter { it.estado != "confirmado" }
    val confirmados = casosFiltrados.filter { it.estado == "confirmado" }
    val dateFmt = remember { SimpleDateFormat("dd MMM", Locale("es", "CO")) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Pill Filters
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    AgroPillChip(
                        texto = "Todas",
                        selected = filtroEnfermedad == "todas",
                        onClick = { filtroEnfermedad = "todas" },
                    )
                }
                item {
                    AgroPillChip(
                        texto = "Moniliasis",
                        selected = filtroEnfermedad == "moniliasis",
                        onClick = { filtroEnfermedad = "moniliasis" },
                    )
                }
                item {
                    AgroPillChip(
                        texto = "Sigatoka",
                        selected = filtroEnfermedad == "sigatoka",
                        onClick = { filtroEnfermedad = "sigatoka" },
                    )
                }
                item {
                    AgroPillChip(
                        texto = "Últimos 30 días",
                        selected = soloUltimos30Dias,
                        onClick = { soloUltimos30Dias = !soloUltimos30Dias },
                    )
                }
            }
        }

        // Pantalla 05: Veredas dibujadas como círculos/elipses semitransparentes con colores de alerta y texto en negrita dentro
        item {
            TarjetaBase(contentPadding = PaddingValues(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Mapa por veredas · Curumaní", style = MaterialTheme.typography.titleSmall)
                    if (selectedVeredaId != null) {
                        AgroPillChip(
                            texto = "Ver todas",
                            selected = true,
                            onClick = { selectedVeredaId = null },
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(AgroColors.Bg)
                        .pointerInput(Unit) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                scale = (scale * zoom).coerceIn(1f, 2.2f)
                                offset = Offset(
                                    x = (offset.x + pan.x).coerceIn(-120f, 120f),
                                    y = (offset.y + pan.y).coerceIn(-80f, 80f),
                                )
                            }
                        },
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height

                        // Subtle cartographic grid
                        for (i in 1..4) {
                            drawLine(
                                color = AgroColors.Line,
                                start = Offset(0f, h * i / 5f),
                                end = Offset(w, h * i / 5f),
                                strokeWidth = 1.dp.toPx(),
                            )
                            drawLine(
                                color = AgroColors.Line,
                                start = Offset(w * i / 5f, 0f),
                                end = Offset(w * i / 5f, h),
                                strokeWidth = 1.dp.toPx(),
                            )
                        }

                        // Trunk road across Curumaní
                        drawLine(
                            color = AgroColors.Muted.copy(alpha = 0.35f),
                            start = Offset(w * 0.44f, 0f),
                            end = Offset(w * 0.55f, h),
                            strokeWidth = 3.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f)),
                        )

                        CurumaniCatalogos.veredas.forEach { vereda ->
                            val clima = climaList.firstOrNull { it.veredaId == vereda.id }
                            val zoneColor = when (clima?.nivel?.lowercase()) {
                                "alto" -> AgroColors.Danger
                                "medio" -> AgroColors.Warn
                                else -> AgroColors.Primary
                            }
                            val center = Offset(
                                x = (w * vereda.mapXFraction - w / 2f) * scale + w / 2f + offset.x,
                                y = (h * vereda.mapYFraction - h / 2f) * scale + h / 2f + offset.y,
                            )
                            val countInVereda = casosFiltrados.count { it.veredaId == vereda.id }
                            val ovalWidth = (94.dp.toPx() + countInVereda * 10f) * scale
                            val ovalHeight = (54.dp.toPx() + countInVereda * 6f) * scale
                            val topLeft = Offset(center.x - ovalWidth / 2f, center.y - ovalHeight / 2f)

                            // Semitransparent ellipse for each vereda
                            drawOval(
                                color = zoneColor.copy(alpha = 0.28f),
                                topLeft = topLeft,
                                size = Size(ovalWidth, ovalHeight),
                            )
                            drawOval(
                                color = zoneColor,
                                topLeft = topLeft,
                                size = Size(ovalWidth, ovalHeight),
                                style = Stroke(width = if (selectedVeredaId == vereda.id) 3.dp.toPx() else 1.5.dp.toPx()),
                            )

                            val shortLabel = vereda.nombre
                                .replace("Cabecera ", "")
                                .let { if (countInVereda > 0) "$it ($countInVereda)" else it }
                            val textLayout = textMeasurer.measure(
                                text = shortLabel,
                                style = TextStyle(
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = AgroColors.Ink,
                                ),
                            )
                            drawText(
                                textLayoutResult = textLayout,
                                topLeft = Offset(
                                    x = center.x - textLayout.size.width / 2f,
                                    y = center.y - textLayout.size.height / 2f,
                                ),
                            )
                        }
                    }

                    Text(
                        text = "© OpenStreetMap contributors",
                        style = MaterialTheme.typography.labelSmall,
                        color = AgroColors.Muted,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(8.dp)
                            .background(Color.White.copy(alpha = 0.85f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(CurumaniCatalogos.veredas) { v ->
                        val clima = climaList.firstOrNull { it.veredaId == v.id }
                        val dotColor = when (clima?.nivel?.lowercase()) {
                            "alto" -> AgroColors.Danger
                            "medio" -> AgroColors.Warn
                            else -> AgroColors.Primary
                        }
                        AgroPillChip(
                            texto = v.nombre,
                            selected = selectedVeredaId == v.id,
                            leadingDotColor = dotColor,
                            onClick = {
                                selectedVeredaId = if (selectedVeredaId == v.id) null else v.id
                            },
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    ChipNivel("Alto", NivelVisual.ALTO_ROJO)
                    ChipNivel("Medio", NivelVisual.MEDIO_AMARILLO)
                    ChipNivel("Bajo", NivelVisual.BAJO_VERDE)
                }
            }
        }

        // RN-11 separation: Confirmados vs Reportados
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                TarjetaBase(modifier = Modifier.weight(1f), containerColor = AgroColors.DangerSoft) {
                    Text("Confirmados", style = MaterialTheme.typography.labelMedium, color = AgroColors.Danger)
                    Text("${confirmados.size}", style = MaterialTheme.typography.headlineMedium, color = AgroColors.Danger)
                    Text("Validados en web", style = MaterialTheme.typography.labelSmall, color = AgroColors.Muted)
                }
                TarjetaBase(modifier = Modifier.weight(1f), containerColor = AgroColors.WarnSoft) {
                    Text("Reportados", style = MaterialTheme.typography.labelMedium, color = Color(0xFF92400E))
                    Text("${reportados.size}", style = MaterialTheme.typography.headlineMedium, color = Color(0xFF92400E))
                    Text("Pendientes de validar", style = MaterialTheme.typography.labelSmall, color = AgroColors.Muted)
                }
            }
        }

        if (casosFiltrados.isEmpty()) {
            item {
                TarjetaBase {
                    Text(
                        text = "No hay casos en el filtro seleccionado.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AgroColors.Muted,
                    )
                }
            }
        } else {
            items(casosFiltrados, key = { it.id }) { caso ->
                val esConfirmado = caso.estado == "confirmado"
                TarjetaBase {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                Icons.Filled.LocationOn,
                                contentDescription = null,
                                tint = if (esConfirmado) AgroColors.Danger else AgroColors.Warn,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(caso.veredaNombre, style = MaterialTheme.typography.titleSmall)
                        }
                        ChipNivel(
                            texto = if (esConfirmado) "Confirmado" else "Reportado",
                            nivel = if (esConfirmado) NivelVisual.ALTO_ROJO else NivelVisual.MEDIO_AMARILLO,
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${caso.enfermedad.replace("_", " ").replaceFirstChar { it.uppercase() }} (${caso.cultivo}) · ${dateFmt.format(Date(caso.fechaEpochMs))}",
                        style = MaterialTheme.typography.bodySmall,
                        color = AgroColors.Muted,
                    )
                }
            }
        }

        item {
            AvisoPiePantalla("Privacidad RN-03: el mapa muestra únicamente veredas generales, nunca ubicaciones exactas de fincas.")
        }
    }
}
