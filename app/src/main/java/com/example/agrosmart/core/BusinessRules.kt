package com.example.agrosmart.core

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.agrosmart.data.local.AplicacionEntity
import com.example.agrosmart.data.local.CatalogoEntity
import com.example.agrosmart.data.local.DiagnosticoEntity
import com.example.agrosmart.data.local.InsumoEntity
import java.io.File
import java.io.FileOutputStream
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.ceil

enum class SemaforoEstado {
    ROJO,
    AMARILLO,
    VERDE,
}

object InventarioSemaforo {
    fun calcular(
        insumo: InsumoEntity,
        nowMs: Long = System.currentTimeMillis(),
    ): SemaforoEstado = calcular(insumo.cantidad, insumo.fechaVencimientoEpochMs, nowMs)

    fun calcular(
        cantidad: Double,
        fechaVencimientoEpochMs: Long,
        nowMs: Long = System.currentTimeMillis(),
    ): SemaforoEstado {
        if (cantidad <= 0.0) return SemaforoEstado.ROJO
        val diffMs = fechaVencimientoEpochMs - nowMs
        if (diffMs <= 0L) return SemaforoEstado.ROJO
        val daysLeft = ceil(diffMs.toDouble() / (24.0 * 60.0 * 60.0 * 1000.0)).toLong()
        return when {
            daysLeft <= AppConstants.SEMAFORO_ROJO_DIAS -> SemaforoEstado.ROJO
            daysLeft <= AppConstants.SEMAFORO_AMARILLO_DIAS -> SemaforoEstado.AMARILLO
            else -> SemaforoEstado.VERDE
        }
    }

    fun diasRestantes(fechaVencimientoEpochMs: Long, nowMs: Long = System.currentTimeMillis()): Long {
        val diffMs = fechaVencimientoEpochMs - nowMs
        return if (diffMs <= 0L) 0L else ceil(diffMs.toDouble() / (24.0 * 60.0 * 60.0 * 1000.0)).toLong()
    }
}

sealed class ResultadoCalculoDosis {
    data class Valido(
        val totalDosis: Double,
        val unidad: String,
        val fuente: String,
        val esEjemplo: Boolean,
    ) : ResultadoCalculoDosis()

    data class NoDisponible(val motivo: String) : ResultadoCalculoDosis()
}

object DosisCalculator {
    fun calcular(
        catalogo: CatalogoEntity?,
        cantidadBase: Double,
        porHectarea: Boolean,
        nowMs: Long = System.currentTimeMillis(),
    ): ResultadoCalculoDosis {
        if (catalogo == null) {
            return ResultadoCalculoDosis.NoDisponible(
                "No hay dosis vigente registrada para esta selección. Consulte a un técnico agrícola antes de aplicar."
            )
        }
        if (catalogo.vigenciaHastaEpochMs < nowMs) {
            return ResultadoCalculoDosis.NoDisponible(
                "La tabla de dosis '${catalogo.titulo}' está vencida. No es seguro calcular sin validación técnica vigente."
            )
        }
        if (cantidadBase <= 0.0) {
            return ResultadoCalculoDosis.NoDisponible("Ingrese un área o número de plantas mayor que cero.")
        }
        val factor = if (porHectarea) catalogo.dosisPorHa else catalogo.dosisPorPlanta
        if (factor == null || factor <= 0.0) {
            return ResultadoCalculoDosis.NoDisponible(
                "Esta tabla no tiene dosis definida para ${if (porHectarea) "hectáreas" else "plantas"}. Consulte al técnico."
            )
        }
        return ResultadoCalculoDosis.Valido(
            totalDosis = factor * cantidadBase,
            unidad = catalogo.unidad,
            fuente = catalogo.fuente,
            esEjemplo = catalogo.esEjemplo,
        )
    }
}

object WhatsAppLinkBuilder {
    fun buildWaMeUrl(
        telefono: String,
        nombreAgricultor: String,
        vereda: String,
        lote: String?,
        diagnostico: String?,
        confianzaPct: Int?,
    ): String {
        val cleanPhone = telefono.filter { it.isDigit() }
        val message = buildString {
            append("Hola, solicito apoyo técnico desde AgroSmart Curumaní.\n")
            append("• Agricultor: ").append(nombreAgricultor.ifBlank { "Sin nombre" }).append("\n")
            append("• Vereda: ").append(vereda.ifBlank { "Curumaní" }).append("\n")
            if (!lote.isNullOrBlank()) append("• Lote: ").append(lote).append("\n")
            if (!diagnostico.isNullOrBlank()) {
                append("• Diagnóstico preliminar: ").append(diagnostico)
                if (confianzaPct != null) append(" ($confianzaPct% confianza)")
                append("\n")
            }
            append("Quedo atento a su orientación.")
        }
        val encoded = URLEncoder.encode(message, "UTF-8").replace("+", "%20")
        return "https://wa.me/$cleanPhone?text=$encoded"
    }
}

object PdfExporter {
    fun generarReportePdf(
        context: Context,
        nombreUsuario: String,
        vereda: String,
        diagnosticos: List<DiagnosticoEntity>,
        aplicaciones: List<AplicacionEntity>,
    ): Uri {
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = doc.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val titlePaint = Paint().apply {
            textSize = 18f
            isFakeBoldText = true
        }
        val headingPaint = Paint().apply {
            textSize = 13f
            isFakeBoldText = true
        }
        val bodyPaint = Paint().apply {
            textSize = 10.5f
        }
        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("es", "CO"))

        var y = 48f
        canvas.drawText("AgroSmart Curumaní · Reporte de Campo", 40f, y, titlePaint)
        y += 22f
        canvas.drawText(
            "Productor: ${nombreUsuario.ifBlank { "Agricultor" }} · Vereda: $vereda",
            40f,
            y,
            bodyPaint,
        )
        y += 16f
        canvas.drawText("Generado: ${dateFormat.format(Date())}", 40f, y, bodyPaint)
        y += 26f

        canvas.drawText("1. Historial de diagnósticos (${diagnosticos.size})", 40f, y, headingPaint)
        y += 18f
        if (diagnosticos.isEmpty()) {
            canvas.drawText("Sin diagnósticos registrados.", 48f, y, bodyPaint)
            y += 16f
        } else {
            diagnosticos.take(12).forEach { d ->
                val pct = (d.confianza * 100).toInt()
                val line = "• ${dateFormat.format(Date(d.createdAt))} | ${d.cultivo.uppercase()} | ${d.nombreEnfermedad} ($pct%)"
                canvas.drawText(line.take(85), 48f, y, bodyPaint)
                y += 15f
            }
        }

        y += 18f
        canvas.drawText("2. Bitácora de aplicaciones (${aplicaciones.size})", 40f, y, headingPaint)
        y += 18f
        if (aplicaciones.isEmpty()) {
            canvas.drawText("Sin aplicaciones registradas.", 48f, y, bodyPaint)
            y += 16f
        } else {
            aplicaciones.take(14).forEach { a ->
                val line = "• ${dateFormat.format(Date(a.fechaEpochMs))} | ${a.loteNombre} | ${a.insumoNombre}: ${String.format(Locale.US, "%.2f", a.dosisCalculada)} ${a.unidadDosis}"
                canvas.drawText(line.take(85), 48f, y, bodyPaint)
                y += 15f
            }
        }

        y += 24f
        canvas.drawText(AppConstants.RN01_AVISO_FIJO.take(92), 40f, y, bodyPaint)
        doc.finishPage(page)

        val outFile = File(context.filesDir, "reporte_agrosmart_curumani.pdf")
        FileOutputStream(outFile).use { doc.writeTo(it) }
        doc.close()

        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
    }
}

object LocalNotifier {
    private const val CHANNEL_ID = "agrosmart_alertas"

    fun notifyInsumoRojo(context: Context, nombreInsumo: String, dias: Long) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Alertas de finca e inventario",
                NotificationManager.IMPORTANCE_DEFAULT,
            )
            nm.createNotificationChannel(channel)
        }
        val msg = if (dias <= 0L) {
            "$nombreInsumo requiere atención inmediata (vencido o agotado)."
        } else {
            "$nombreInsumo vence en $dias días (estado rojo)."
        }
        val notif = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("Semáforo de inventario en rojo")
            .setContentText(msg)
            .setAutoCancel(true)
            .build()
        nm.notify(nombreInsumo.hashCode(), notif)
    }
}
