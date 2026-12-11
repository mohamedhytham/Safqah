package com.safqah.app.feature.cards

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.safqah.app.core.designsystem.*
import com.safqah.app.core.designsystem.components.SubScreenTopBar
import com.safqah.app.domain.model.PaymentCard
import com.safqah.app.core.i18n.Text

@Composable
fun CardsScreen(
    onBack: () -> Unit,
    onAddCard: () -> Unit,
    viewModel: CardsViewModel = viewModel(),
) {
    val cards by viewModel.cards.collectAsStateWithLifecycle()
    var toDelete by remember { mutableStateOf<PaymentCard?>(null) }

    Column(Modifier.fillMaxSize().background(SafqahBackground)) {
        SubScreenTopBar(title = "بطاقاتي", onBack = onBack)

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (cards.isEmpty()) {
                item {
                    Column(
                        Modifier.fillMaxWidth().padding(vertical = 48.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(Icons.Filled.CreditCard, null, tint = OnSurfaceMuted, modifier = Modifier.size(56.dp))
                        Text("لا توجد بطاقات محفوظة", style = MaterialTheme.typography.titleMedium, color = OnSurfaceText)
                        Text(
                            "أضف بطاقتك لإيداع الرصيد في محفظتك بسهولة",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceMuted,
                        )
                    }
                }
            }
            items(cards, key = { it.id }) { card ->
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CardFace(
                        brand = card.brand,
                        numberText = "•••• •••• •••• ${card.last4}",
                        holder = card.holder,
                        expiry = card.expiry,
                        isDefault = card.isDefault,
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (!card.isDefault) {
                            OutlinedButton(
                                onClick = { viewModel.setDefault(card.id) },
                                modifier = Modifier.weight(1f),
                                shape = MaterialTheme.shapes.medium,
                            ) { Text("جعلها الأساسية", style = MaterialTheme.typography.labelLarge, color = AccentText) }
                        }
                        OutlinedButton(
                            onClick = { toDelete = card },
                            modifier = Modifier.weight(1f),
                            shape = MaterialTheme.shapes.medium,
                        ) {
                            Icon(Icons.Filled.Delete, null, tint = Danger, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("حذف", style = MaterialTheme.typography.labelLarge, color = Danger)
                        }
                    }
                }
            }
            item {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.Lock, null, tint = Success, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "نحفظ آخر 4 أرقام فقط. لا نخزن رقم البطاقة الكامل ولا CVV.",
                        style = MaterialTheme.typography.labelSmall,
                        color = OnSurfaceMuted,
                    )
                }
            }
        }

        Column(Modifier.fillMaxWidth().background(SurfaceLow).padding(16.dp)) {
            Button(
                onClick = onAddCard,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = MaterialTheme.shapes.large,
                colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = OnAccent),
            ) {
                Icon(Icons.Filled.Add, null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("إضافة بطاقة جديدة", style = MaterialTheme.typography.labelLarge)
            }
        }
    }

    toDelete?.let { card ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            containerColor = SurfaceMid,
            title = { Text("حذف البطاقة؟", color = OnSurfaceText, style = MaterialTheme.typography.titleMedium) },
            text = {
                Text(
                    "سيتم حذف ${card.brand.label} المنتهية بـ ${card.last4} من جهازك.",
                    color = OnSurfaceMuted,
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                TextButton(onClick = { viewModel.remove(card.id); toDelete = null }) {
                    Text("حذف", color = Danger)
                }
            },
            dismissButton = {
                TextButton(onClick = { toDelete = null }) { Text("إلغاء", color = OnSurfaceText) }
            },
        )
    }
}
