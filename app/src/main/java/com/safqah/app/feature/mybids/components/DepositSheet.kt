package com.safqah.app.feature.mybids.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.safqah.app.core.designsystem.*
import com.safqah.app.core.util.CurrencyFormatter
import com.safqah.app.domain.model.PaymentCard
import com.safqah.app.core.i18n.Text

private val Amounts = listOf(5_000L, 10_000L, 25_000L, 50_000L)

/** نافذة اختيار مبلغ وبطاقة. تُستخدم للإيداع وللسحب (بتغيير العنوان و maxAmount). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DepositSheet(
    cards: List<PaymentCard>,
    onAddCard: () -> Unit,
    onConfirm: (amount: Long, card: PaymentCard) -> Unit,
    onDismiss: () -> Unit,
    title: String = "إيداع رصيد",
    cardsLabel: String = "اختر البطاقة",
    confirmLabel: (Long) -> String = { "إيداع ${CurrencyFormatter.money(it)}" },
    maxAmount: Long? = null,
    footnote: String = "عملية تجريبية: لا يتم خصم أي مبلغ فعلي من بطاقتك. الدفع الحقيقي يحتاج ربط بوابة دفع.",
) {
    fun allowed(value: Long) = maxAmount == null || value <= maxAmount
    var amount by remember { mutableLongStateOf(Amounts.firstOrNull { allowed(it) } ?: Amounts.first()) }
    // الاختيار بيتحسب من القائمة الحالية كل مرة: لو أضفت بطاقة جديدة تظهر وتتفعل فوراً
    // (كان بيتثبت على أول قيمة وقت فتح النافذة فالبطاقة الجديدة ما كانتش بتتحدد)
    var selectedId by remember { mutableStateOf<String?>(null) }
    val selectedCard = cards.firstOrNull { it.id == selectedId }
        ?: cards.firstOrNull { it.isDefault }
        ?: cards.firstOrNull()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = SurfaceMid,
        dragHandle = { BottomSheetDefaults.DragHandle(color = OutlineColor) },
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 16.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = OnSurfaceText)

            Text("اختر المبلغ", style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Amounts.forEach { value ->
                    val selected = value == amount
                    val enabled = allowed(value)
                    Surface(
                        onClick = { amount = value },
                        enabled = enabled,
                        modifier = Modifier.weight(1f),
                        shape = MaterialTheme.shapes.medium,
                        color = if (selected) Accent.copy(alpha = 0.14f) else SurfaceHigh,
                        border = BorderStroke(1.dp, if (selected) Accent else OutlineSoft),
                    ) {
                        Text(
                            CurrencyFormatter.compact(value),
                            modifier = Modifier.padding(vertical = 12.dp),
                            style = MaterialTheme.typography.labelLarge,
                            color = when {
                                !enabled -> OutlineColor
                                selected -> AccentText
                                else -> OnSurfaceText
                            },
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
            if (maxAmount != null) {
                Text(
                    "المتاح للسحب: ${CurrencyFormatter.money(maxAmount)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = OnSurfaceMuted,
                )
            }

            Text(cardsLabel, style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
            if (cards.isEmpty()) {
                OutlinedButton(
                    onClick = onAddCard,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = MaterialTheme.shapes.large,
                ) {
                    Icon(Icons.Filled.Add, null, tint = AccentText, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("أضف بطاقة للمتابعة", style = MaterialTheme.typography.labelLarge, color = AccentText)
                }
            } else {
                cards.forEach { card ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.medium)
                            .background(SurfaceLow)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        RadioButton(
                            selected = card.id == selectedCard?.id,
                            onClick = { selectedId = card.id },
                            colors = RadioButtonDefaults.colors(selectedColor = Accent),
                        )
                        Icon(Icons.Filled.CreditCard, null, tint = AccentText)
                        Text(
                            "${card.brand.label} •••• ${card.last4}",
                            style = MaterialTheme.typography.labelLarge,
                            color = OnSurfaceText,
                            modifier = Modifier.weight(1f),
                        )
                        Text(card.expiry, style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
                    }
                }
                TextButton(onClick = onAddCard) {
                    Text("+ إضافة بطاقة أخرى", color = AccentText, style = MaterialTheme.typography.labelLarge)
                }
            }

            Button(
                onClick = { selectedCard?.let { onConfirm(amount, it) } },
                enabled = selectedCard != null && allowed(amount),
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = MaterialTheme.shapes.large,
                colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = OnAccent),
            ) {
                Text(confirmLabel(amount), style = MaterialTheme.typography.labelLarge)
            }
            Text(footnote, style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
        }
    }
}
