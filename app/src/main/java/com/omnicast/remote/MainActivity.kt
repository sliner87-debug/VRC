package com.omnicast.remote

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.omnicast.remote.ui.OmniCastApp
import com.omnicast.remote.ui.theme.OmniCastTheme
import com.omnicast.remote.viewmodel.OmniCastViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: OmniCastViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            OmniCastTheme(darkTheme = uiState.isDark) {
                OmniCastApp(
                    uiState = uiState,
                    viewModel = viewModel
                )
            }
        }
    }
}
