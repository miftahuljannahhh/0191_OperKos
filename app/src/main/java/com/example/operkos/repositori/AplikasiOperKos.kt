package com.example.operkos.repositori

import android.app.Application

class AplikasiOperKos : Application() {
    lateinit var container: ContainerApp

    override fun onCreate() {
        super.onCreate()
        container = DefaultContainerApp(this)
    }
}