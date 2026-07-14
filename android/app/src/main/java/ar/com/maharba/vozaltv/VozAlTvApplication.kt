package ar.com.maharba.vozaltv

import android.app.Application

class VozAlTvApplication : Application() {
    lateinit var coordinator: SearchCoordinator
        private set
    override fun onCreate() {
        super.onCreate()
        coordinator = SearchCoordinator(this)
    }
}

