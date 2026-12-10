package com.example.agrosmart.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        PerfilEntity::class,
        LoteEntity::class,
        DiagnosticoEntity::class,
        ReporteCasoEntity::class,
        InsumoEntity::class,
        AplicacionEntity::class,
        ColaSyncEntity::class,
        CacheClimaEntity::class,
        CatalogoEntity::class,
        CasoMapaEntity::class,
        MetaSyncEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class AgroSmartDatabase : RoomDatabase() {
    abstract fun dao(): AgroSmartDao

    companion object {
        @Volatile
        private var INSTANCE: AgroSmartDatabase? = null

        fun getInstance(context: Context): AgroSmartDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AgroSmartDatabase::class.java,
                    "agrosmart_curumani.db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}
