package com.example.scanmark.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class DriveUploadWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result {
        // TODO: Perform Drive API upload (requires user sign-in & token)
        return Result.retry()
    }
}
