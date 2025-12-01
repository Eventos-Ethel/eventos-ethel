package com.example.registroeventosethel

import android.app.Application
import android.content.Context
import com.jhonboop.eventosethel.FirestoreHelper

class AppContext : Application() {

    override fun onCreate() {
        super.onCreate()
        appContext = applicationContext

        FirestoreHelper.init(this)
    }

    companion object {
        lateinit var appContext: Context
            private set
    }
}
