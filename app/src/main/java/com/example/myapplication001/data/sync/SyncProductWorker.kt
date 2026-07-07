package com.example.myapplication001.data.sync

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.myapplication001.data.repository.ProductRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent

class SyncProductWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface SyncProductWorkerEntryPoint {
        fun productRepository(): ProductRepository
    }

    override suspend fun doWork(): Result {
        Log.d(TAG, "doWork: Worker iniciado por WorkManager")
        val entryPoint = EntryPointAccessors.fromApplication(
            applicationContext,
            SyncProductWorkerEntryPoint::class.java
        )
        val repository = entryPoint.productRepository()
        val success = repository.syncProducts()
        return if (success) {
            Log.d(TAG, "doWork: sincronización exitosa — Worker finaliza con SUCCESS")
            Result.success()
        } else {
            Log.w(TAG, "doWork: sincronización falló — Worker encola RETRY")
            Result.retry()
        }
    }

    companion object {
        private const val TAG = "SyncWorker"
    }
}
