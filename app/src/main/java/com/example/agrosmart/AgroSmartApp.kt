package com.example.agrosmart

import android.app.Application
import com.example.agrosmart.data.AgroSmartRepository
import com.example.agrosmart.data.local.AgroSmartDatabase
import com.example.agrosmart.data.remote.ApiClientFactory
import com.example.agrosmart.data.remote.SessionTokenStore
import com.example.agrosmart.data.sync.ConnectivityObserver
import com.example.agrosmart.data.sync.RetrofitSyncGateway
import com.example.agrosmart.data.sync.SyncService
import com.example.agrosmart.features.diagnostico.dominio.DiagnosticoService
import com.example.agrosmart.features.diagnostico.dominio.TfliteClasificador
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AgroSmartContainer(app: Application) {
    val database: AgroSmartDatabase = AgroSmartDatabase.getInstance(app)
    val dao = database.dao()
    val tokenStore = SessionTokenStore()
    val apiService = ApiClientFactory.create(tokenStore)
    val connectivityObserver = ConnectivityObserver(app)
    val syncService = SyncService(dao, RetrofitSyncGateway(apiService))
    val clasificador = TfliteClasificador(app)
    val diagnosticoService = DiagnosticoService(dao, clasificador)
    val repository = AgroSmartRepository(
        appContext = app,
        dao = dao,
        api = apiService,
        tokenStore = tokenStore,
        syncService = syncService,
        diagnosticoService = diagnosticoService,
    )
}

class AgroSmartApp : Application() {
    lateinit var container: AgroSmartContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AgroSmartContainer(this)
        appScope.launch {
            container.syncService.seedInitialOfflineCatalogIfNeeded()
        }
    }
}
