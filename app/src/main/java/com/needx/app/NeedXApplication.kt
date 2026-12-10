package com.needx.app

import android.app.Application
import com.needx.app.data.InMemoryNeedRepository
import com.needx.app.data.NeedRepository

/** Simple manual dependency container. Swap the repository here when Firebase is added. */
class AppContainer {
    val needRepository: NeedRepository = InMemoryNeedRepository()
}

class NeedXApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer()
    }
}
