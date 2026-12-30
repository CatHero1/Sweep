package com.sweep.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sweep.app.ui.SweepAppRoot
import com.sweep.app.ui.theme.SweepTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            val vm: SweepViewModel = viewModel()
            SweepTheme(darkTheme = vm.isDark) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    SweepAppRoot(vm)
                }
            }
        }
    }
}
