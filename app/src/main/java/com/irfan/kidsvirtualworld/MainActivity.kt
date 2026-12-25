package com.irfan.kidsvirtualworld

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.irfan.kidsvirtualworld.ui.AppRoot
import com.irfan.kidsvirtualworld.ui.AppViewModel
import com.irfan.kidsvirtualworld.ui.theme.KidsWorldTheme

class MainActivity : ComponentActivity() {

    private val viewModel: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        setContent {
            KidsWorldTheme {
                AppRoot(viewModel)
            }
        }
    }
}
