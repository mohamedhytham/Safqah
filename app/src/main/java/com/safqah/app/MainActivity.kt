package com.safqah.app

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toArgb
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.safqah.app.core.designsystem.DarkPalette
import com.safqah.app.core.designsystem.LightPalette
import com.safqah.app.core.designsystem.SafqahTheme
import com.safqah.app.di.AppModule
import com.safqah.app.domain.model.ThemeMode
import com.safqah.app.feature.splash.SplashScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen() // لازم قبل super.onCreate
        super.onCreate(savedInstanceState)
        setContent {
            val mode by AppModule.settingsRepository.themeMode.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val dark = when (mode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            var splashDone by rememberSaveable { mutableStateOf(false) }

            // أيقونات شريط الحالة والتنقل تتبع الوضع المختار (مش فقط إعداد الجهاز)
            DisposableEffect(dark) {
                this@MainActivity.enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT) { dark },
                    navigationBarStyle = SystemBarStyle.auto(
                        LightPalette.background.copy(alpha = 0.9f).toArgb(),
                        DarkPalette.surfaceLowest.copy(alpha = 0.5f).toArgb(),
                    ) { dark },
                )
                onDispose {}
            }

            SafqahTheme(darkTheme = dark) {
                Crossfade(targetState = splashDone, animationSpec = tween(300), label = "splash") { done ->
                    if (done) SafqahApp(isDark = dark)
                    else SplashScreen(onFinished = { splashDone = true })
                }
            }
        }
    }
}
