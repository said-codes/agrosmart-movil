package com.example.agrosmart.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "perfil")
data class PerfilEntity(
    @PrimaryKey val id: String,
    val nombre: String,
    val telefono: String,
    val correo: String,
    val veredaId: String,
    val veredaNombre: String,
    val cultivos: String,
    val consentimientoLey1581: Boolean,
    val consentimientoVersion: String,
    val sesionActiva: Boolean,
    val updatedAt: Long,
)

@Entity(tableName = "lotes")
data class LoteEntity(
    @PrimaryKey val id: String,
    val nombre: String,
    val cultivo: String,
    val areaHa: Double,
    val plantasCount: Int,
    val veredaId: String,
    val syncEstado: String,
    val updatedAt: Long,
    val deletedAt: Long? = null,
)

@Entity(tableName = "diagnosticos")
data class DiagnosticoEntity(
    @PrimaryKey val id: String,
    val cultivo: String,
    val codigoEnfermedad: String,
    val nombreEnfermedad: String,
    val confianza: Float,
    val concluyente: Boolean,
    val esPositivo: Boolean,
    val fotoUri: String,
    val fotoAutorizada: Boolean,
    val loteId: String?,
    val loteNombre: String?,
    val recomendaciones: String,
    val syncEstado: String,
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long? = null,
)

@Entity(tableName = "reportes_casos")
data class ReporteCasoEntity(
    @PrimaryKey val id: String,
    val diagnosticoId: String,
    val enfermedad: String,
    val cultivo: String,
    val veredaId: String,
    val veredaNombre: String,
    val loteId: String?,
    val loteNombre: String?,
    val estado: String,
    val fechaDia: String,
    val compartirFoto: Boolean,
    val syncEstado: String,
    val createdAt: Long,
    val updatedAt: Long,
)

@Entity(tableName = "insumos")
data class InsumoEntity(
    @PrimaryKey val id: String,
    val nombre: String,
    val categoria: String,
    val cantidad: Double,
    val unidad: String,
    val fechaVencimientoEpochMs: Long,
    val loteAsociado: String,
    val notas: String,
    val syncEstado: String,
    val updatedAt: Long,
    val deletedAt: Long? = null,
)

@Entity(tableName = "aplicaciones")
data class AplicacionEntity(
    @PrimaryKey val id: String,
    val loteId: String,
    val loteNombre: String,
    val insumoId: String?,
    val insumoNombre: String,
    val dosisCalculada: Double,
    val unidadDosis: String,
    val baseCalculo: String,
    val cantidadBase: Double,
    val fechaEpochMs: Long,
    val observaciones: String,
    val syncEstado: String,
    val updatedAt: Long,
    val deletedAt: Long? = null,
)

@Entity(tableName = "cola_sync")
data class ColaSyncEntity(
    @PrimaryKey val opId: String,
    val tipo: String,
    val entidad: String,
    val entidadId: String,
    val creadoAt: Long,
    val payloadJson: String,
    val estado: String,
    val intentos: Int = 0,
    val ultimoError: String? = null,
)

@Entity(tableName = "cache_clima")
data class CacheClimaEntity(
    @PrimaryKey val veredaId: String,
    val veredaNombre: String,
    val temperaturaC: Double,
    val humedadPct: Int,
    val lluvia48hMm: Double,
    val nivel: String,
    val motivo: String,
    val pronosticoJson: String,
    val actualizadoAt: Long,
)

@Entity(tableName = "catalogo")
data class CatalogoEntity(
    @PrimaryKey val id: String,
    val tipo: String,
    val cultivo: String,
    val codigo: String,
    val titulo: String,
    val descripcion: String,
    val dosisPorHa: Double?,
    val dosisPorPlanta: Double?,
    val unidad: String,
    val fuente: String,
    val vigenciaHastaEpochMs: Long,
    val esEjemplo: Boolean,
    val updatedAt: Long,
)

@Entity(tableName = "casos_mapa")
data class CasoMapaEntity(
    @PrimaryKey val id: String,
    val veredaId: String,
    val veredaNombre: String,
    val latitud: Double,
    val longitud: Double,
    val enfermedad: String,
    val cultivo: String,
    val estado: String,
    val fechaEpochMs: Long,
)

@Entity(tableName = "meta_sync")
data class MetaSyncEntity(
    @PrimaryKey val clave: String,
    val valor: String,
)
