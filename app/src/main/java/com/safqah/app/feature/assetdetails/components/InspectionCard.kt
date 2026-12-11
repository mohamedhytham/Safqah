package com.safqah.app.feature.assetdetails.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.safqah.app.core.designsystem.*
import com.safqah.app.domain.model.InspectionItem
import com.safqah.app.domain.model.InspectionReport
import com.safqah.app.core.i18n.Text

private val ItemIcons = listOf(Icons.Filled.Shield, Icons.Filled.Description, Icons.Filled.TaskAlt, Icons.Filled.Bolt)

@Composable
fun InspectionCard(
    report: InspectionReport,
    onDownload: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(SurfaceLow)
            .border(1.dp, OutlineSoft, MaterialTheme.shapes.large)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Filled.Shield, null, tint = AccentText, modifier = Modifier.size(20.dp))
                    Text("وثيقة الفحص الفني المعتمد", style = MaterialTheme.typography.titleMedium, color = OnSurfaceText)
                }
                Text(
                    "تم التدقيق الميداني وفق معايير الجودة والاستدامة",
                    style = MaterialTheme.typography.labelSmall,
                    color = OnSurfaceMuted,
                )
            }
            Column(
                Modifier
                    .clip(MaterialTheme.shapes.medium)
                    .background(Success.copy(alpha = 0.12f))
                    .border(1.dp, Success.copy(alpha = 0.35f), MaterialTheme.shapes.medium)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (report.score > 0) {
                    Text("${report.score}/100", style = MaterialTheme.typography.titleMedium, color = Success)
                    Text("فحص امتياز", style = MaterialTheme.typography.labelSmall, color = Success)
                } else {
                    Text("قيد المراجعة", style = MaterialTheme.typography.labelLarge, color = AccentText)
                }
            }
        }

        report.items.chunked(2).forEachIndexed { rowIndex, pair ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEachIndexed { i, item ->
                    InspectionItemCell(
                        item = item,
                        icon = ItemIcons.getOrElse(rowIndex * 2 + i) { Icons.Filled.Verified },
                        modifier = Modifier.weight(1f),
                    )
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }

        if (report.pdfSizeMb > 0) Surface(
            onClick = onDownload,
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            color = SurfaceHigh,
            border = BorderStroke(1.dp, OutlineSoft),
        ) {
            Row(
                Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(Icons.Filled.PictureAsPdf, null, tint = AccentText)
                Text(
                    "تحميل التقرير الفني الشامل (PDF)",
                    style = MaterialTheme.typography.labelLarge,
                    color = OnSurfaceText,
                    modifier = Modifier.weight(1f),
                )
                Icon(Icons.Filled.Download, null, tint = OnSurfaceMuted, modifier = Modifier.size(18.dp))
                Text("${report.pdfSizeMb} MB", style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
            }
        }
    }
}

@Composable
private fun InspectionItemCell(item: InspectionItem, icon: ImageVector, modifier: Modifier = Modifier) {
    Row(
        modifier
            .clip(MaterialTheme.shapes.medium)
            .background(SurfaceHigh)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(icon, null, tint = Success, modifier = Modifier.size(20.dp))
        Column {
            Text(item.title, style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
            Text(item.value, style = MaterialTheme.typography.labelLarge, color = OnSurfaceText)
        }
    }
}
