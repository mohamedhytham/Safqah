package com.safqah.app.feature.rating

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.safqah.app.core.designsystem.*
import com.safqah.app.domain.model.RatingRole
import com.safqah.app.core.i18n.Text

private val SellerTags = listOf("وصف دقيق", "تواصل ممتاز", "تسليم سريع", "التزام بالموعد", "سعر عادل")
private val BuyerTags = listOf("دفع سريع", "تواصل ممتاز", "التزام بالموعد", "تعامل محترم")
private val StarLabels = listOf("", "سيئ", "مقبول", "جيد", "جيد جداً", "ممتاز")

/** نجوم للعرض فقط (متوسط التقييم). */
@Composable
fun StarsRow(rating: Double, modifier: Modifier = Modifier, size: androidx.compose.ui.unit.Dp = 14.dp) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        repeat(5) { i ->
            Icon(
                if (rating >= i + 0.5) Icons.Filled.Star else Icons.Filled.StarBorder,
                contentDescription = null,
                tint = RatingStar,
                modifier = Modifier.size(size),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RatingSheet(
    role: RatingRole,
    targetName: String,
    auctionTitle: String,
    onSubmit: (stars: Int, tags: List<String>, comment: String) -> Unit,
    onDismiss: () -> Unit,
) {
    var stars by remember { mutableIntStateOf(0) }
    var comment by remember { mutableStateOf("") }
    var tags by remember { mutableStateOf(setOf<String>()) }
    val options = if (role == RatingRole.SELLER) SellerTags else BuyerTags

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = SurfaceMid,
        dragHandle = { BottomSheetDefaults.DragHandle(color = OutlineColor) },
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 16.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("قيّم ${role.label}", style = MaterialTheme.typography.titleMedium, color = OnSurfaceText)
            Text(
                "$targetName • $auctionTitle",
                style = MaterialTheme.typography.labelSmall,
                color = OnSurfaceMuted,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                (1..5).forEach { i ->
                    IconButton(onClick = { stars = i }, modifier = Modifier.size(48.dp)) {
                        Icon(
                            if (i <= stars) Icons.Filled.Star else Icons.Filled.StarBorder,
                            contentDescription = "$i نجوم",
                            tint = if (i <= stars) RatingStar else OutlineColor,
                            modifier = Modifier.size(38.dp),
                        )
                    }
                }
            }
            Text(
                StarLabels[stars],
                style = MaterialTheme.typography.labelLarge,
                color = if (stars == 0) OnSurfaceMuted else AccentText,
            )

            FlowRow(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                options.forEach { tag ->
                    val selected = tag in tags
                    Surface(
                        onClick = { tags = if (selected) tags - tag else tags + tag },
                        shape = MaterialTheme.shapes.large,
                        color = if (selected) AccentContainer else SurfaceHigh,
                        border = BorderStroke(1.dp, if (selected) Accent else OutlineSoft),
                    ) {
                        Text(
                            tag,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) OnAccentContainer else OnSurfaceText,
                        )
                    }
                }
            }

            OutlinedTextField(
                value = comment,
                onValueChange = { comment = it.take(200) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("تعليق (اختياري)", style = MaterialTheme.typography.labelSmall) },
                supportingText = { Text("${comment.length}/200", style = MaterialTheme.typography.labelSmall) },
                minLines = 2,
                shape = MaterialTheme.shapes.large,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SurfaceHigh,
                    unfocusedContainerColor = SurfaceHigh,
                    focusedBorderColor = Accent,
                    unfocusedBorderColor = OutlineSoft,
                    cursorColor = Accent,
                    focusedTextColor = OnSurfaceText,
                    unfocusedTextColor = OnSurfaceText,
                    focusedLabelColor = AccentText,
                    unfocusedLabelColor = OnSurfaceMuted,
                ),
            )

            Button(
                onClick = { onSubmit(stars, tags.toList(), comment) },
                enabled = stars > 0,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = MaterialTheme.shapes.large,
                colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = OnAccent),
            ) { Text("إرسال التقييم", style = MaterialTheme.typography.labelLarge) }
        }
    }
}
