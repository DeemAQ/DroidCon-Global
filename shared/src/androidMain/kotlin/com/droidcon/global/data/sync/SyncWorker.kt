package com.droidcon.global.data.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.droidcon.global.core.domain.isRetryable
import com.droidcon.global.domain.usecase.RefreshScheduleUseCase
import com.droidcon.global.core.domain.Result as DroidConResult

class SyncWorker(
    context: Context,
    params: WorkerParameters,
    private val refreshScheduleUseCase: RefreshScheduleUseCase
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        return when (val result = refreshScheduleUseCase(Unit)) {
            is DroidConResult.Success -> Result.success()
            is DroidConResult.Error -> if (result.error.isRetryable) Result.retry() else Result.failure()
        }
    }
}
