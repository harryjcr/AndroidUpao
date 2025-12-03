package com.cas_harry.registrocriminal

import android.app.Application
import com.cas_harry.registrocriminal.data.repositorio.CrimenRepository

class RegistroCriminalApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        CrimenRepository.inicializar(context = this)
    }
}