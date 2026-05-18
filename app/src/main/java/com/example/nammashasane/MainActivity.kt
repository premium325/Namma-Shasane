package com.example.nammashasane

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.nammashasane.navigation.SetupNavGraph
import com.example.nammashasane.ui.theme.NammaShasaneTheme
import com.example.nammashasane.viewmodel.ShasaneViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Keep enableEdgeToEdge for a modern full-screen look
        enableEdgeToEdge()

        setContent {
            NammaShasaneTheme {
                // 1. Initialize the NavController (The navigator)
                val navController = rememberNavController()

                // 2. Initialize the ViewModel (The brain)
                val viewModel: ShasaneViewModel = viewModel()

                // 3. Load the Navigation Graph (The roadmap)
                SetupNavGraph(navController = navController, viewModel = viewModel)
            }
        }
    }
}