package com.safqah.app.feature.cards

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.safqah.app.core.designsystem.*
import com.safqah.app.domain.model.CardBrand
import com.safqah.app.core.i18n.Text

/** شكل البطاقة (يستخدم في قائمة البطاقات وفي معاينة إضافة بطاقة). */
@Composable
fun CardFace(
    brand: CardBrand,
    numberText: String,
    holder: String,
    expiry: String,
    isDefault: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier
            .fillMaxWidth()
            .height(190.dp)
            .clip(MaterialTheme.shapes.extraLarge)
            .background(Brush.linearGradient(listOf(CardGradientStart, CardGradientEnd)))
            .padding(20.dp),
    ) {
        Row(
            Modifier.fillMaxWidth().align(Alignment.TopStart),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(brand.label, style = MaterialTheme.typography.titleMedium, color = OnMedia)
            if (isDefault) {
                Text(
                    "الأساسية",
                    modifier = Modifier
                        .clip(MaterialTheme.shapes.small)
                        .background(OnMedia.copy(alpha = 0.2f))
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = OnMedia,
                )
            }
        }
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Text(
                numberText,
                modifier = Modifier.align(Alignment.CenterStart),
                style = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = "tnum"),
                color = OnMedia,
            )
        }
        Row(
            Modifier.fillMaxWidth().align(Alignment.BottomStart),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Column {
                Text("اسم حامل البطاقة", style = MaterialTheme.typography.labelSmall, color = OnMedia.copy(alpha = 0.7f))
                Text(
                    holder.ifBlank { "—" },
                    style = MaterialTheme.typography.labelLarge,
                    color = OnMedia,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("ينتهي", style = MaterialTheme.typography.labelSmall, color = OnMedia.copy(alpha = 0.7f))
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        expiry.ifBlank { "MM/YY" },
                        style = MaterialTheme.typography.labelLarge,
                        color = OnMedia,
                    )
                }
            }
        }
    }
}
