package com.example.codelearn

import android.app.Application
import com.example.codelearn.data.AppContainer

class CodeLearnApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
