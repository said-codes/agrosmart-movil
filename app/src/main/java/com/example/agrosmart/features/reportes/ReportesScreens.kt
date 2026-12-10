package com.example.agrosmart.features.reportes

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.unit.dp
import com.example.agrosmart.core.AppConstants
import com.example.agrosmart.core.CurumaniCatalogos
import com.example.agrosmart.data.local.DiagnosticoEntity
import com.example.agrosmart.data.local.LoteEntity
import com.example.agrosmart.data.local.PerfilEntity
import com.example.agrosmart.data.local.ReporteCasoEntity
import com.example.agrosmart.ui.components.AgroPillChip
import com.example.agrosmart.ui.components.AvisoPiePantalla
import com.example.agrosmart.ui.components.BotonPrimario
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
fun ReportarCasoScreen(
    diagnostico: DiagnosticoEntity?,
    perfil: PerfilEntity?,
    lotes: List<LoteEntity>,
    isOnline: Boolean,
    onBack: () -> Unit,
    onEnviarReporte: (DiagnosticoEntity, veredaId: String, loteId: String?, loteNombre: String?, compartirFoto: Boolean) -> Unit,
) {
    var selectedVeredaId by remember(perfil) {
        mutableStateOf(perfil?.veredaId ?: CurumaniCatalogos.veredas.first().id)
    }
    var selectedLoteId by remember(diagnostico) { mutableStateOf(diagnostico?.loteId) }
    var compartirFoto by remember(diagnostico) { mutableStateOf(diagnostico?.fotoAutorizada == true) }
    val selectedLote = lotes.firstOrNull { it.id == selectedLoteId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AgroColors.Bg),
    ) {
        TopAppBar(
            title = { Text("Reportar caso comunitario", style = MaterialTheme.typography.titleLarge) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = AgroColors.Surface),
        )

        if (diagnostico == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Diagnóstico no encontrado.", color = AgroColors.Muted)
            }
            return
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                TarjetaBase {
                    Text("Resumen del caso", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Enfermedad: ${diagnostico.nombreEnfermedad}", style = MaterialTheme.typography.bodyMedium)
                    Text("Cultivo: ${diagnostico.cultivo.uppercase()}", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = if (isOnline) "Estado inicial: pendiente de confirmación técnica" else "Sin conexión: quedará en cola local para enviar al reconectar",
                        style = MaterialTheme.typography.bodySmall,
                        color = AgroColors.Muted,
                    )
                }
            }

            item {
                TarjetaBase {
                    Text("Vereda del reporte", style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(8.dp))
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
            }

            if (lotes.isNotEmpty()) {
                item {
                    TarjetaBase {
                        Text("Lote asociado (máx. 1 reporte/día por lote)", style = MaterialTheme.typography.titleSmall)
                        Spacer(modifier = Modifier.height(8.dp))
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

            if (diagnostico.fotoAutorizada) {
                item {
                    InterruptorConTexto(
                        titulo = "Adjuntar foto para validación técnica",
                        subtitulo = "Ayuda al equipo agronómico a confirmar el caso.",
                        checked = compartirFoto,
                        onCheckedChange = { compartirFoto = it },
                    )
                }
            }

            item {
                BotonPrimario(
                    texto = if (isOnline) "Enviar reporte de caso" else "Guardar reporte en cola",
                    icono = Icons.Filled.Flag,
                    containerColor = AgroColors.Danger,
                    testTag = "btn_confirmar_reporte",
                    onClick = {
                        onEnviarReporte(
                            diagnostico,
                            selectedVeredaId,
                            selectedLote?.id,
                            selectedLote?.nombre,
                            compartirFoto,
                        )
                    },
                )
            }

            item {
                AvisoPiePantalla(
                    "Privacidad por vereda (RN-03): el mapa comunitario nunca muestra tu finca exacta ni datos personales.",
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MisReportesScreen(
    reportes: List<ReporteCasoEntity>,
    onBack: () -> Unit,
) {
    val dateFmt = remember { SimpleDateFormat("dd MMM yyyy · HH:mm", Locale("es", "CO")) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AgroColors.Bg),
    ) {
        TopAppBar(
            title = { Text("Mis reportes", style = MaterialTheme.typography.titleLarge) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = AgroColors.Surface),
        )

        if (reportes.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Text(
                    text = "Todavía no has enviado reportes de casos.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AgroColors.Muted,
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(reportes, key = { it.id }) { rep ->
                    val esCola = rep.syncEstado != AppConstants.SYNC_APLICADA
                    val chipText = when {
                        esCola -> "En cola (${rep.syncEstado})"
                        rep.estado == "confirmado" -> "Confirmado"
                        else -> "Reportado"
                    }
                    val chipNivel = when {
                        esCola -> NivelVisual.MEDIO_AMARILLO
                        rep.estado == "confirmado" -> NivelVisual.ALTO_ROJO
                        else -> NivelVisual.NEUTRO
                    }
                    TarjetaBase {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = rep.enfermedad.replace("_", " ").replaceFirstChar { it.uppercase() },
                                style = MaterialTheme.typography.titleMedium,
                                color = AgroColors.Ink,
                            )
                            ChipNivel(texto = chipText, nivel = chipNivel)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Vereda: ${rep.veredaNombre} · Cultivo: ${rep.cultivo.uppercase()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = AgroColors.Ink,
                        )
                        if (!rep.loteNombre.isNullOrBlank()) {
                            Text("Lote: ${rep.loteNombre}", style = MaterialTheme.typography.bodySmall, color = AgroColors.Muted)
                        }
                        Text(
                            text = dateFmt.format(Date(rep.createdAt)),
                            style = MaterialTheme.typography.labelSmall,
                            color = AgroColors.Muted,
                        )
                    }
                }
            }
        }
    }
}
