package com.safqah.app.feature.qr

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.safqah.app.core.designsystem.*
import com.safqah.app.core.qr.rememberQrImage
import com.safqah.app.core.i18n.Text

/** صف صغير يفتح QR المزاد: يتحط في أي شاشة. */
@Composable
fun QrShareRow(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = SurfaceLow,
    ) {
        Row(
            Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(Icons.Filled.QrCode2, null, tint = AccentText, modifier = Modifier.size(26.dp))
            Column(Modifier.weight(1f)) {
                Text("رمز QR للمزاد", style = MaterialTheme.typography.labelLarge, color = OnSurfaceText)
                Text("شارك المزاد أو اعرضه ليمسحه غيرك", style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
            }
            Icon(Icons.Filled.Share, null, tint = OnSurfaceMuted, modifier = Modifier.size(20.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QrSheet(title: String, link: String, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val image = rememberQrImage(link, 720, QrForeground, QrBackground)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = SurfaceMid,
        dragHandle = { BottomSheetDefaults.DragHandle(color = OutlineColor) },
    ) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 20.dp).navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("رمز QR", style = MaterialTheme.typography.titleMedium, color = OnSurfaceText)
            Text(title, style = MaterialTheme.typography.labelLarge, color = OnSurfaceMuted, textAlign = TextAlign.Center, maxLines = 2)

            // أسود على أبيض دائماً عشان الكاميرا تقرأه حتى في الوضع الداكن
            Box(
                Modifier
                    .size(250.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(QrBackground)
                    .padding(12.dp),
            ) {
                Image(image, contentDescription = "QR", modifier = Modifier.fillMaxSize())
            }

            Text(
                "امسح الكود من داخل صفقة (زر المسح في الرئيسية) أو بكاميرا الهاتف.",
                style = MaterialTheme.typography.labelSmall,
                color = OnSurfaceMuted,
                textAlign = TextAlign.Center,
            )

            Button(
                onClick = {
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, title)
                        putExtra(Intent.EXTRA_TEXT, "$title\n$link")
                    }
                    context.startActivity(Intent.createChooser(send, null))
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = MaterialTheme.shapes.large,
                colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = OnAccent),
            ) {
                Icon(Icons.Filled.Share, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("مشاركة الرابط", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
