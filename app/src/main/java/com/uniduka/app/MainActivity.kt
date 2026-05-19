package com.uniduka.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.uniduka.app.data.api.ApiClient
import com.uniduka.app.data.local.SessionManager
import com.uniduka.app.ui.navigation.NavGraph
import com.uniduka.app.ui.theme.UniDukaTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize API client with application context
        ApiClient.init(applicationContext)

        // Warm up session cache (loads token into memory for OkHttp interceptor)
        lifecycleScope.launch {
            SessionManager.getInstance(applicationContext).loadSession()
        }

        enableEdgeToEdge()

        setContent {
            UniDukaTheme {
                NavGraph()
            }
        }
    }
}
