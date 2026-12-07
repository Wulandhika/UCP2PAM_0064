package com.example.ternakku

import android.app.Application
import com.example.ternakku.repositori.ContainerApp
import com.example.ternakku.repositori.DefaultContainerApp
import com.example.ternakku.session.SessionManager

class TernakApplication : Application() {

    lateinit var container: ContainerApp
        private set

    lateinit var sessionManager: SessionManager
        private set

    override fun onCreate() {
        super.onCreate()

        container = DefaultContainerApp()
        sessionManager = SessionManager(this)
    }
}