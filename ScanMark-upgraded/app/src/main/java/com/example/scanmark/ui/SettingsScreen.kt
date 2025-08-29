package com.example.scanmark.ui

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.scanmark.drive.DriveSync

@Composable
fun SettingsScreen() {
    val ctx = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri: Uri? ->
        if (uri != null) {
            DriveSync.persistFolderPermission(ctx, uri)
        }
    }
    Column(Modifier.padding(16.dp)) {
        Text("Settings")
        Button(onClick = { launcher.launch(null) }, modifier = Modifier.padding(top = 8.dp)) {
            Text("Pick Drive/Cloud folder (SAF)")
        }
    }
}
