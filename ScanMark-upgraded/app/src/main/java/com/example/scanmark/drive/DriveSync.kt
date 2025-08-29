package com.example.scanmark.drive

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import androidx.activity.result.contract.ActivityResultContracts

object DriveSync {
    // Placeholder: In production, implement Drive REST API (files.create / permissions).
    // Here we provide a Storage Access Framework picker to choose a local folder or cloud provider folder.

    fun pickFolder(activity: Activity) {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE)
        activity.startActivityForResult(intent, 999)
    }

    fun persistFolderPermission(context: Context, uri: Uri) {
        context.contentResolver.takePersistableUriPermission(
            uri, Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        )
        // Save URI string to preferences for later background writes.
        context.getSharedPreferences("drive", Context.MODE_PRIVATE).edit().putString("folderUri", uri.toString()).apply()
    }

    fun getFolderUri(context: Context): Uri? {
        val s = context.getSharedPreferences("drive", Context.MODE_PRIVATE).getString("folderUri", null)
        return if (s != null) Uri.parse(s) else null
    }
}
