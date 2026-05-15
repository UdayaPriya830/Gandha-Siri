package com.gandhasiri.app

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.rememberNavController
import com.gandhasiri.app.navigation.GandhaSiriNavGraph
import com.gandhasiri.app.ui.theme.GandhaSiriTheme
import com.gandhasiri.app.viewmodel.GandhaSiriViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GandhaSiriTheme {
                val navController = rememberNavController()
                val vm: GandhaSiriViewModel = hiltViewModel()

                // Show toast messages from ViewModel
                LaunchedEffect(Unit) {
                    vm.toastMsg.collect { msg ->
                        Toast.makeText(this@MainActivity, msg, Toast.LENGTH_SHORT).show()
                    }
                }

                Surface(modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background) {
                    GandhaSiriNavGraph(navController)
                }
            }
        }
    }
}
