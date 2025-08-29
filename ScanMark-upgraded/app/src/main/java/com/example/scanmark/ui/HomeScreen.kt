package com.example.scanmark.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
fun HomeScreen(onCreateOmr: () -> Unit, onScan: () -> Unit, onSettings: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("ScanMark")
        Button(onClick = onCreateOmr) { Text("Create OMR Sheet") }
        Button(onClick = onScan) { Text("Scan OMR (Camera)") }
        Button(onClick = onSettings) { Text("Settings") }
    }
}
