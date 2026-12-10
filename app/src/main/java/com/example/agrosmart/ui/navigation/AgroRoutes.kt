package com.example.agrosmart.ui.navigation

object AgroRoutes {
    // 5 main tabs
    const val INICIO = "inicio"                      // 01
    const val DIAGNOSTICAR = "camara"                // 02
    const val CLIMA_MAPA = "clima_mapa"              // 04 + 05
    const val FINCA = "finca"                        // 06 + 07 + Lotes + 15
    const val PERFIL = "perfil"                      // 14

    // Dedicated routes for all 16 screens
    const val RESULTADO = "resultado/{diagnosticoId}"
    const val ALERTAS_CLIMA = "alertas_clima"        // 04
    const val MAPA_CASOS = "mapa_casos"              // 05
    const val INVENTARIO = "inventario"              // 06
    const val DOSIS_BITACORA = "dosis_bitacora"      // 07
    const val LOTES = "lotes"                        // Lotes CRUD
    const val LOGIN = "login"                        // 08
    const val REGISTRO = "registro"                  // 09
    const val HISTORIAL = "historial"                // 10
    const val REPORTAR_CASO = "reportar_caso/{diagnosticoId}" // 11
    const val MIS_REPORTES = "mis_reportes"          // 12
    const val WHATSAPP = "whatsapp?diagnosticoId={diagnosticoId}" // 13
    const val RACION_PORCINA = "racion_porcina"      // 15
    const val COLA_SYNC = "cola_sync"                // 16

    fun resultado(diagnosticoId: String) = "resultado/$diagnosticoId"
    fun reportarCaso(diagnosticoId: String) = "reportar_caso/$diagnosticoId"
    fun whatsapp(diagnosticoId: String? = null): String =
        if (diagnosticoId.isNullOrBlank()) "whatsapp" else "whatsapp?diagnosticoId=$diagnosticoId"
}
