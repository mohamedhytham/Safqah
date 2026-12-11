package com.safqah.app.core.designsystem.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp
import com.safqah.app.core.designsystem.AccentText
import com.safqah.app.core.util.CurrencyFormatter
import com.safqah.app.core.i18n.Text

/**
 * السعر + العملة في نص واحد على نفس السطر الأساسي:
 * الرقم كبير والعملة أصغر منه وجنبه مباشرة، ومن غير ما ينفصلوا على سطرين.
 */
@Composable
fun PriceText(
    amount: Long,
    modifier: Modifier = Modifier,
    color: Color = AccentText,
    style: TextStyle = MaterialTheme.typography.titleLarge,
) {
    Text(
        text = buildAnnotatedString {
            append(CurrencyFormatter.amount(amount))
            append("\u00A0")
            withStyle(
                SpanStyle(
                    fontSize = (style.fontSize.value * 0.55f).coerceIn(11f, 15f).sp,
                    fontWeight = FontWeight.Medium,
                    color = color.copy(alpha = 0.85f),
                )
            ) { append(CurrencyFormatter.SYMBOL) }
        },
        modifier = modifier,
        style = style.copy(fontFeatureSettings = "tnum"),
        color = color,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Ellipsis,
    )
}
