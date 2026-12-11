package com.safqah.app.core.designsystem.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.safqah.app.core.designsystem.Accent
import com.safqah.app.core.designsystem.OnAccent
import com.safqah.app.core.i18n.Text

@Composable
fun PrimaryBidButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    amount: Long? = null,
    height: Dp = 52.dp,
    enabled: Boolean = true,
    loading: Boolean = false,
) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(height),
        enabled = enabled && !loading,
        shape = MaterialTheme.shapes.large,
        colors = ButtonDefaults.buttonColors(
            containerColor = Accent,
            contentColor = OnAccent,
            disabledContainerColor = Accent.copy(alpha = 0.45f),
            disabledContentColor = OnAccent.copy(alpha = 0.6f),
        ),
        contentPadding = PaddingValues(horizontal = 16.dp),
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = OnAccent,
                strokeWidth = 2.dp,
            )
        } else {
            Icon(Icons.Filled.Gavel, contentDescription = null, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(8.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.weight(1f),
        )
        if (amount != null) {
            PriceText(amount, color = OnAccent)
        }
    }
}
