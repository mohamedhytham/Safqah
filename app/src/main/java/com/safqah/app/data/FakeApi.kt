package com.safqah.app.data

import com.safqah.app.core.common.AppError
import com.safqah.app.core.common.AppException
import com.safqah.app.core.config.AppConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlin.random.Random

/** يحاكي طلب شبكة: تأخير + احتمال فشل. يُحذف مع الـ Fake repositories عند ربط API. */
object FakeApi {
    suspend fun <T> call(
        latencyMs: Long = AppConfig.FAKE_LATENCY_MS,
        block: suspend () -> T,
    ): Result<T> {
        if (latencyMs > 0) delay(latencyMs)
        if (AppConfig.FAKE_FAILURE_RATE > 0 && Random.nextDouble() < AppConfig.FAKE_FAILURE_RATE) {
            return Result.failure(AppException(AppError.Network))
        }
        return try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            Result.failure(e)
        }
    }
}
