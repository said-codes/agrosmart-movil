package com.example.agrosmart.core

object AppConstants {
    const val CONFIDENCE_THRESHOLD = 0.70f
    const val SYNC_BATCH_SIZE = 50
    val SYNC_RETRY_DELAYS_MS = longArrayOf(30_000L, 120_000L, 600_000L)
    const val MAX_SYNC_RETRIES = 5

    const val CONSENT_VERSION = "Ley-1581-v1.0"
    const val DEMO_BADGE = "[EJEMPLO – por validar]"

    const val CULTIVO_CACAO = "cacao"
    const val CULTIVO_PLATANO = "platano"

    const val ENFERMEDAD_MONILIASIS = "moniliasis"
    const val ENFERMEDAD_SIGATOKA = "sigatoka_negra"
    const val ENFERMEDAD_SANO = "sano"
    const val ENFERMEDAD_NO_CONCLUYENTE = "no_concluyente"

    const val SYNC_PENDIENTE = "pendiente"
    const val SYNC_EN_PROGRESO = "en_progreso"
    const val SYNC_APLICADA = "aplicada"
    const val SYNC_RECHAZADA = "rechazada"

    const val SEMAFORO_ROJO_DIAS = 30L
    const val SEMAFORO_AMARILLO_DIAS = 60L

    // API Contract P1 (/api/v1) - configure via backend endpoint when deployed
    const val DEFAULT_API_BASE_URL = "https://api.agrosmart-curumani.example/api/v1/"
    const val FEATURE_FIREBASE_PUSH = false

    const val RN01_AVISO_FIJO =
        "Este resultado es una orientación preliminar por imagen y no reemplaza la visita de un ingeniero agrónomo certificado."
    const val RN10_AVISO_ZOOTECNISTA =
        "Orientación general de ración. Consulta a un médico veterinario o zootecnista antes de ajustar la alimentación."
}

data class VeredaInfo(
    val id: String,
    val nombre: String,
    val lat: Double,
    val lon: Double,
    val mapXFraction: Float,
    val mapYFraction: Float,
)

object CurumaniCatalogos {
    val veredas = listOf(
        VeredaInfo("ver-cabecera", "Cabecera Curumaní", 9.2008, -73.5419, 0.48f, 0.45f),
        VeredaInfo("ver-sabanagrande", "Sabanagrande", 9.2540, -73.5820, 0.25f, 0.24f),
        VeredaInfo("ver-san-roque", "San Roque", 9.2610, -73.4910, 0.72f, 0.22f),
        VeredaInfo("ver-santa-isabel", "Santa Isabel", 9.1680, -73.4750, 0.78f, 0.56f),
        VeredaInfo("ver-el-champan", "El Champán", 9.1420, -73.5710, 0.28f, 0.68f),
        VeredaInfo("ver-el-animito", "El Animito", 9.2190, -73.6120, 0.16f, 0.42f),
        VeredaInfo("ver-guaymaral", "Guaymaral", 9.1810, -73.5120, 0.60f, 0.50f),
        VeredaInfo("ver-la-mata", "La Mata", 9.1230, -73.5240, 0.52f, 0.80f),
    )

    fun nombreVereda(veredaId: String): String =
        veredas.firstOrNull { it.id == veredaId }?.nombre ?: "Cabecera Curumaní"
}
