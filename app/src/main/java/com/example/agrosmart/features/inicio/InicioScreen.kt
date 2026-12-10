package com.example.agrosmart.features.inicio

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbCloudy
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.agrosmart.core.AppConstants
import com.example.agrosmart.core.CurumaniCatalogos
import com.example.agrosmart.core.InventarioSemaforo
import com.example.agrosmart.core.SemaforoEstado
import com.example.agrosmart.data.local.CacheClimaEntity
import com.example.agrosmart.data.local.DiagnosticoEntity
import com.example.agrosmart.data.local.InsumoEntity
import com.example.agrosmart.data.local.LoteEntity
import com.example.agrosmart.data.local.PerfilEntity
import com.example.agrosmart.ui.components.AvisoPiePantalla
import com.example.agrosmart.ui.components.BannerEstadoConexion
import com.example.agrosmart.ui.components.BotonPrimario
import com.example.agrosmart.ui.components.ChipNivel
import com.example.agrosmart.ui.components.NivelVisual
import com.example.agrosmart.ui.components.TarjetaBase
import com.example.ui.theme.AgroColors

@Composable
fun InicioScreen(
    perfil: PerfilEntity?,
    clima: CacheClimaEntity?,
    diagnosticos: List<DiagnosticoEntity>,
    lotes: List<LoteEntity>,
    insumos: List<InsumoEntity>,
    isOnline: Boolean,
    pendientesSync: Int,
    onDiagnosticarClick: () -> Unit,
    onAlertasClimaClick: () -> Unit,
    onMapaClick: () -> Unit,
    onHistorialClick: () -> Unit,
    onDosisClick: () -> Unit,
    onInventarioClick: () -> Unit,
    onLotesClick: () -> Unit,
    onRacionesClick: () -> Unit,
    onWhatsappClick: () -> Unit,
    onColaSyncClick: () -> Unit,
    onPerfilClick: () -> Unit,
) {
    val activeVereda = perfil?.veredaNombre ?: CurumaniCatalogos.veredas.first().nombre
    val insumosRojos = insumos.count { InventarioSemaforo.calcular(it) == SemaforoEstado.ROJO }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(AgroColors.Bg),
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Verde Oscuro (#1B4D2E) header / bienvenida block
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        AgroColors.PrimaryDark,
                        shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
                    )
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                BannerEstadoConexion(
                    online = isOnline,
                    pendientesSync = pendientesSync,
                    onClickSync = onColaSyncClick,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (perfil != null) "Hola, ${perfil.nombre}" else "AgroSmart Curumaní",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                        )
                        Text(
                            text = "Diagnóstico en campo sin internet",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f),
                        )
                    }
                    Surface(
                        color = AgroColors.PrimarySoft,
                        shape = RoundedCornerShape(50.dp),
                        onClick = onPerfilClick,
                    ) {
                        Text(
                            text = activeVereda,
                            style = MaterialTheme.typography.labelMedium,
                            color = AgroColors.PrimaryDark,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp)
                        .clip(RoundedCornerShape(16.dp)),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_farm_1796924504701),
                        contentDescription = "Finca de cacao y plátano en Curumaní",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        AgroColors.PrimaryDark.copy(alpha = 0.78f),
                                    )
                                )
                            )
                            .padding(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.align(Alignment.BottomStart),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Surface(color = AgroColors.CacaoSoft, shape = RoundedCornerShape(50.dp)) {
                                Text(
                                    text = "Cacao · Moniliasis",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AgroColors.Cacao,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                            Surface(color = AgroColors.PrimarySoft, shape = RoundedCornerShape(50.dp)) {
                                Text(
                                    text = "Plátano · Sigatoka",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AgroColors.PrimaryDark,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }
                }

                BotonPrimario(
                    texto = "Diagnosticar por foto",
                    icono = Icons.Filled.CameraAlt,
                    onClick = onDiagnosticarClick,
                    testTag = "btn_diagnosticar_inicio",
                )
            }
        }

        // Climate risk card for user's vereda
        item {
            val nivelVisual = when (clima?.nivel?.lowercase()) {
                "alto" -> NivelVisual.ALTO_ROJO
                "medio" -> NivelVisual.MEDIO_AMARILLO
                "bajo" -> NivelVisual.BAJO_VERDE
                else -> NivelVisual.NEUTRO
            }
            val nivelLabel = when (clima?.nivel?.lowercase()) {
                "alto" -> "Riesgo Alto"
                "medio" -> "Riesgo Medio"
                "bajo" -> "Riesgo Bajo"
                else -> "Sin datos locales"
            }
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                TarjetaBase(onClick = onAlertasClimaClick) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.WbCloudy,
                                contentDescription = "Riesgo climático",
                                tint = AgroColors.Primary,
                            )
                            Text(
                                text = "Clima · $activeVereda",
                                style = MaterialTheme.typography.titleMedium,
                                color = AgroColors.Ink,
                            )
                        }
                        ChipNivel(texto = nivelLabel, nivel = nivelVisual)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    if (clima != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            MiniMetrica(Icons.Filled.Thermostat, "Temp", "${clima.temperaturaC}°C")
                            MiniMetrica(Icons.Filled.WaterDrop, "Humedad", "${clima.humedadPct}%")
                            MiniMetrica(Icons.Filled.WbCloudy, "Lluvia 48h", "${clima.lluvia48hMm} mm")
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = clima.motivo,
                            style = MaterialTheme.typography.bodySmall,
                            color = AgroColors.Muted,
                        )
                    } else {
                        Text(
                            text = "Conéctate para descargar el pronóstico de tu vereda.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = AgroColors.Muted,
                        )
                    }
                }
            }
        }

        // Quick actions 2-column grid
        item {
            Text(
                text = "Herramientas de tu finca",
                style = MaterialTheme.typography.titleMedium,
                color = AgroColors.Ink,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AccesoRapidoCard(
                    titulo = "Historial",
                    subtitulo = "${diagnosticos.size} diagnóstico(s)",
                    icono = Icons.Filled.History,
                    accent = AgroColors.Primary,
                    onClick = onHistorialClick,
                    modifier = Modifier.weight(1f),
                    testTag = "card_historial",
                )
                AccesoRapidoCard(
                    titulo = "Mapa de casos",
                    subtitulo = "Por vereda",
                    icono = Icons.Filled.Map,
                    accent = AgroColors.Primary,
                    onClick = onMapaClick,
                    modifier = Modifier.weight(1f),
                    testTag = "card_mapa",
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AccesoRapidoCard(
                    titulo = "Dosis y Bitácora",
                    subtitulo = "Tablas vigentes",
                    icono = Icons.Filled.Calculate,
                    accent = AgroColors.Cacao,
                    onClick = onDosisClick,
                    modifier = Modifier.weight(1f),
                    testTag = "card_dosis",
                )
                AccesoRapidoCard(
                    titulo = "Inventario",
                    subtitulo = if (insumosRojos > 0) "$insumosRojos en rojo" else "${insumos.size} insumo(s)",
                    icono = Icons.Filled.Inventory2,
                    accent = if (insumosRojos > 0) AgroColors.Danger else AgroColors.Primary,
                    onClick = onInventarioClick,
                    modifier = Modifier.weight(1f),
                    testTag = "card_inventario",
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AccesoRapidoCard(
                    titulo = "Mis Lotes",
                    subtitulo = "${lotes.size} lote(s) activos",
                    icono = Icons.Filled.Agriculture,
                    accent = AgroColors.Primary,
                    onClick = onLotesClick,
                    modifier = Modifier.weight(1f),
                    testTag = "card_lotes",
                )
                AccesoRapidoCard(
                    titulo = "Ración Porcina",
                    subtitulo = "Cálculo en línea",
                    icono = Icons.Filled.Pets,
                    accent = AgroColors.Cacao,
                    onClick = onRacionesClick,
                    modifier = Modifier.weight(1f),
                    testTag = "card_racion",
                )
            }
        }

        item {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                TarjetaBase(
                    containerColor = AgroColors.PrimarySoft,
                    borderColor = AgroColors.Primary.copy(alpha = 0.25f),
                    onClick = onWhatsappClick,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Chat,
                            contentDescription = "Ayuda por WhatsApp",
                            tint = AgroColors.PrimaryDark,
                            modifier = Modifier.size(28.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Ayuda técnica por WhatsApp",
                                style = MaterialTheme.typography.titleMedium,
                                color = AgroColors.PrimaryDark,
                            )
                            Text(
                                text = "Envía tu diagnóstico, vereda y lote al técnico asignado.",
                                style = MaterialTheme.typography.bodySmall,
                                color = AgroColors.Muted,
                            )
                        }
                    }
                }
            }
        }

        item {
            AvisoPiePantalla(
                texto = "Orientación automática de apoyo agrícola · ${AppConstants.DEMO_BADGE}",
            )
        }
    }
}

@Composable
private fun MiniMetrica(
    icon: ImageVector,
    label: String,
    value: String,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = AgroColors.Primary,
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Column {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = AgroColors.Muted)
            Text(text = value, style = MaterialTheme.typography.titleSmall, color = AgroColors.Ink)
        }
    }
}

@Composable
private fun AccesoRapidoCard(
    titulo: String,
    subtitulo: String,
    icono: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String,
) {
    TarjetaBase(
        modifier = modifier.testTag(testTag),
        onClick = onClick,
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(accent.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icono,
                contentDescription = titulo,
                tint = accent,
                modifier = Modifier.size(22.dp),
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = titulo,
            style = MaterialTheme.typography.titleSmall,
            color = AgroColors.Ink,
        )
        Text(
            text = subtitulo,
            style = MaterialTheme.typography.bodySmall,
            color = AgroColors.Muted,
        )
    }
}
