package com.example.codelearn.presentation

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.codelearn.CodeLearnApp
import com.example.codelearn.theme.CodeLearnTheme
import com.example.codelearn.viewmodel.AuthViewModel
import com.example.codelearn.viewmodel.MainViewModel
import com.example.codelearn.viewmodel.VMFactory

class MainActivity : AppCompatActivity() {
    private val factory by lazy { VMFactory((application as CodeLearnApp).container) }
    private val authVm: AuthViewModel by viewModels { factory }
    private val mainVm: MainViewModel by viewModels { factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settings by mainVm.settings.collectAsStateWithLifecycle()
            CodeLearnTheme(settings.themeMode) {
                CompositionLocalProvider(LocalVmFactory provides factory) {
                    AppRoot(authVm, mainVm)
                }
            }
        }
    }
}
