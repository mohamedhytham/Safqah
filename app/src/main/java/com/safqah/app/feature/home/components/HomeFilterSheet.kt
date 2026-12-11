package com.safqah.app.feature.home.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.safqah.app.core.designsystem.*
import com.safqah.app.domain.model.AuctionCategory
import com.safqah.app.feature.category.SortOption
import com.safqah.app.feature.category.StatusFilter
import com.safqah.app.feature.home.HomeFilters
import com.safqah.app.feature.home.PriceRange
import com.safqah.app.core.i18n.Text

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HomeFilterSheet(
    filters: HomeFilters,
    onApply: (HomeFilters) -> Unit,
    onDismiss: () -> Unit,
) {
    var draft by remember { mutableStateOf(filters) }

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
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("تصفية المزادات", style = MaterialTheme.typography.titleMedium, color = OnSurfaceText)
                TextButton(onClick = { draft = HomeFilters() }) {
                    Text("إعادة تعيين", color = AccentText, style = MaterialTheme.typography.labelLarge)
                }
            }

            Group("حالة المزاد") {
                StatusFilter.entries.forEach { st ->
                    Choice(st.label, draft.status == st) { draft = draft.copy(status = st) }
                }
            }
            Group("القسم") {
                AuctionCategory.entries.forEach { c ->
                    Choice(c.label, draft.category == c) { draft = draft.copy(category = c) }
                }
            }
            Group("السعر الحالي") {
                PriceRange.entries.forEach { r ->
                    Choice(r.label, draft.priceRange == r) { draft = draft.copy(priceRange = r) }
                }
            }
            Group("الترتيب") {
                SortOption.entries.forEach { o ->
                    Choice(o.label, draft.sort == o) { draft = draft.copy(sort = o) }
                }
            }

            ToggleRow("فحص معتمد فقط", draft.onlyVerified) { draft = draft.copy(onlyVerified = it) }
            ToggleRow("البث المباشر فقط", draft.onlyStreaming) { draft = draft.copy(onlyStreaming = it) }

            Button(
                onClick = { onApply(draft); onDismiss() },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = MaterialTheme.shapes.large,
                colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = OnAccent),
            ) { Text("تطبيق الفلاتر", style = MaterialTheme.typography.labelLarge) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Group(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.labelLarge, color = OnSurfaceMuted)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) { content() }
    }
}

@Composable
private fun Choice(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = if (selected) Accent else SurfaceHigh,
        border = BorderStroke(1.dp, if (selected) Accent else OutlineSoft),
    ) {
        Text(
            label,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) OnAccent else OnSurfaceText,
        )
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = OnSurfaceText)
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = OnAccent,
                checkedTrackColor = Accent,
                uncheckedThumbColor = OnSurfaceMuted,
                uncheckedTrackColor = SurfaceHigh,
                uncheckedBorderColor = OutlineSoft,
            ),
        )
    }
}
