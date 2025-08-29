package com.example.scanmark

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.*
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.scanmark.ui.*
import com.example.scanmark.ui.theme.ScanMarkTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ScanMarkTheme {
                val nav = rememberNavController()
                Scaffold { _ ->
                    NavHost(navController = nav, startDestination = "home") {
                        composable("home") { HomeScreen(
                            onCreateOmr = { nav.navigate("omrForm") },
                            onScan = { nav.navigate("camera") },
                            onSettings = { nav.navigate("settings") }
                        ) }
                        composable("omrForm") { OmrFormScreen(onPreview = { /* TODO preview */ }) }
                        composable("camera") { com.example.scanmark.scan.CameraScreen() }
                        composable("settings") { SettingsScreen() }
                    }
                }
            }
        }
    }
}
