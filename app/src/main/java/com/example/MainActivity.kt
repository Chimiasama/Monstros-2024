package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppContainer
import com.example.ui.BestiaryApp
import com.example.ui.viewmodel.BestiaryViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = AppContainer(applicationContext)
        setContent {
            val viewModel: BestiaryViewModel = viewModel(
                factory = BestiaryViewModel.Factory(container)
            )
            BestiaryApp(viewModel = viewModel)
        }
    }
}
