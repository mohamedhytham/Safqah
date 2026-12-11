package com.safqah.app.core.designsystem.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.safqah.app.core.common.AppError
import com.safqah.app.core.designsystem.*
import com.safqah.app.core.i18n.Text

/** تحميل بسيط في منتصف الشاشة. */
@Composable
fun LoadingView(modifier: Modifier = Modifier, message: String = "جارٍ التحميل...") {
    Column(
        modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator(color = Accent, strokeWidth = 3.dp)
        Spacer(Modifier.height(12.dp))
        Text(message, style = MaterialTheme.typography.labelLarge, color = OnSurfaceMuted)
    }
}

/** رسالة خطأ جاهزة لأي AppError + زر إعادة المحاولة لو الخطأ قابل للإعادة. */
@Composable
fun ErrorView(
    error: AppError,
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null,
    onBack: (() -> Unit)? = null,
) {
    val icon = when (error) {
        AppError.Network, AppError.Timeout -> Icons.Filled.CloudOff
        else -> Icons.Filled.ErrorOutline
    }
    Column(
        modifier.fillMaxWidth().padding(28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.size(64.dp).clip(CircleShape).background(ErrorContainer),
            contentAlignment = Alignment.Center,
        ) { Icon(icon, null, tint = Danger, modifier = Modifier.size(30.dp)) }
        Text(
            error.userMessage,
            style = MaterialTheme.typography.bodyMedium,
            color = OnSurfaceText,
            textAlign = TextAlign.Center,
        )
        if (onRetry != null && error.retryable) {
            Button(
                onClick = onRetry,
                shape = MaterialTheme.shapes.large,
                colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = OnAccent),
            ) {
                Icon(Icons.Filled.Refresh, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("إعادة المحاولة", style = MaterialTheme.typography.labelLarge)
            }
        }
        if (onBack != null) {
            TextButton(onClick = onBack) { Text("رجوع", color = AccentText, style = MaterialTheme.typography.labelLarge) }
        }
    }
}

/** حالة فارغة (لا نتائج / لا عناصر). */
@Composable
fun EmptyView(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector = Icons.Filled.SearchOff,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Column(
        modifier.fillMaxWidth().padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(icon, null, tint = OnSurfaceMuted, modifier = Modifier.size(40.dp))
        Text(title, style = MaterialTheme.typography.labelLarge, color = OnSurfaceText, textAlign = TextAlign.Center)
        if (subtitle != null) {
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted, textAlign = TextAlign.Center)
        }
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(actionLabel, color = AccentText, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

/** مستطيل وميض (Skeleton) لحين وصول البيانات. */
@Composable
fun SkeletonBlock(modifier: Modifier = Modifier, height: Dp = 16.dp) {
    val transition = rememberInfiniteTransition(label = "skeleton")
    val alpha by transition.animateFloat(
        initialValue = 0.45f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
        label = "skeletonAlpha",
    )
    Box(
        modifier.height(height).alpha(alpha).clip(MaterialTheme.shapes.medium).background(SurfaceHighest)
    )
}

@Composable
fun AuctionCardSkeleton(modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxWidth().clip(MaterialTheme.shapes.large).background(SurfaceLow).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        SkeletonBlock(Modifier.fillMaxWidth(), height = 150.dp)
        SkeletonBlock(Modifier.fillMaxWidth(0.4f), height = 12.dp)
        SkeletonBlock(Modifier.fillMaxWidth(0.8f), height = 18.dp)
        SkeletonBlock(Modifier.fillMaxWidth(0.5f), height = 24.dp)
    }
}
