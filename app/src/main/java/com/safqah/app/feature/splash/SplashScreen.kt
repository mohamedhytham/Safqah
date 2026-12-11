package com.safqah.app.feature.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.safqah.app.core.designsystem.Accent
import com.safqah.app.core.designsystem.AccentText
import com.safqah.app.core.designsystem.OnSurfaceMuted
import com.safqah.app.core.designsystem.SafqahBackground
import com.safqah.app.core.designsystem.components.AppLogo
import kotlin.math.roundToInt
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.safqah.app.core.i18n.Text

/**
 * شاشة الافتتاح المتحركة:
 * أولاً: اسم «صفقة» يظهر في أعلى الشاشة (يتكشف من اليمين لليسار).
 * ثانياً: ينزل لنص الشاشة بارتداد خفيف، واللوجو يظهر ويكبر في المنتصف.
 * ثالثاً: اللوجو في نص الشاشة بالظبط والاسم تحته، ثم تختفي الشاشة ويظهر التطبيق.
 */
@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val reveal = remember { Animatable(0f) }
    val drop = remember { Animatable(0f) }
    val logoScale = remember { Animatable(0f) }
    val ring = remember { Animatable(0f) }
    val tagline = remember { Animatable(0f) }
    val exit = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        reveal.animateTo(1f, tween(900, easing = FastOutSlowInEasing))
        delay(200)
        coroutineScope {
            launch {
                drop.animateTo(
                    1f,
                    spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow),
                )
            }
            launch {
                delay(350)
                logoScale.animateTo(
                    1f,
                    spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
                )
            }
        }
        launch { ring.animateTo(1f, tween(700)) }
        tagline.animateTo(1f, tween(400))
        delay(450)
        exit.animateTo(0f, tween(300))
        onFinished()
    }

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .background(SafqahBackground)
            .graphicsLayer { alpha = exit.value },
    ) {
        val density = LocalDensity.current
        val logoSize = 120.dp
        val heightPx = with(density) { maxHeight.toPx() }
        val startY = heightPx * 0.12f
        val endY = heightPx / 2f + with(density) { (logoSize / 2 + 22.dp).toPx() }
        val taglineY = endY + with(density) { 62.dp.toPx() }

        // حلقة تتوسع حول اللوجو بعد ما يستقر
        Box(
            Modifier
                .align(Alignment.Center)
                .size(logoSize)
                .graphicsLayer {
                    val s = 1f + 0.9f * ring.value
                    scaleX = s
                    scaleY = s
                    alpha = if (logoScale.value >= 0.95f) (1f - ring.value) * 0.5f else 0f
                }
                .border(3.dp, Accent, CircleShape),
        )

        // اللوجو في نص الشاشة
        AppLogo(
            size = logoSize,
            modifier = Modifier
                .align(Alignment.Center)
                .graphicsLayer {
                    scaleX = logoScale.value
                    scaleY = logoScale.value
                    alpha = logoScale.value.coerceIn(0f, 1f)
                },
        )

        // الاسم: يبدأ فوق وينزل لتحت اللوجو
        Text(
            "صفقة",
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset { IntOffset(0, lerp(startY, endY, drop.value).roundToInt()) }
                .drawWithContent {
                    // كشف الاسم من اليمين لليسار
                    clipRect(left = size.width * (1f - reveal.value)) {
                        this@drawWithContent.drawContent()
                    }
                },
            style = MaterialTheme.typography.headlineMedium.copy(
                fontSize = 46.sp,
                fontWeight = FontWeight.Bold,
            ),
            color = AccentText,
        )

        Text(
            "منصة المزادات الحيّة",
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset { IntOffset(0, taglineY.roundToInt()) }
                .graphicsLayer { alpha = tagline.value },
            style = MaterialTheme.typography.labelLarge,
            color = OnSurfaceMuted,
        )
    }
}
