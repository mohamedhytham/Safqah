package com.safqah.app.core.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import kotlinx.coroutines.delay

/**
 * وقت الآن بالملي ثانية، يتحدث كل ثانية بالظبط على حدود الثانية
 * (عشان العداد ما يتأخرش ولا يقفز ثانيتين مرة واحدة).
 */
@Composable
fun rememberNowMillis(intervalMs: Long = 1000L): State<Long> =
    produceState(initialValue = System.currentTimeMillis(), intervalMs) {
        while (true) {
            val t = System.currentTimeMillis()
            delay((intervalMs - t % intervalMs).coerceAtLeast(50L))
            value = System.currentTimeMillis()
        }
    }
