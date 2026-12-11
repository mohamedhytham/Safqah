package com.safqah.app.feature.assetdetails.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.safqah.app.core.designsystem.*
import com.safqah.app.domain.model.AssetSpec
import com.safqah.app.domain.model.SpecKind
import com.safqah.app.core.i18n.Text

private fun SpecKind.icon(): ImageVector = when (this) {
    SpecKind.AREA -> Icons.Filled.Straighten
    SpecKind.FACADE -> Icons.Filled.Explore
    SpecKind.ROOMS -> Icons.Filled.Bed
    SpecKind.FACILITIES -> Icons.Filled.Pool
}

@Composable
fun SpecsGrid(
    specs: List<AssetSpec>,
    energyTitle: String,
    energySubtitle: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Filled.Dashboard, null, tint = AccentText)
            Text("المواصفات الفنية الموثقة", style = MaterialTheme.typography.headlineSmall, color = OnSurfaceText)
        }
        specs.chunked(2).forEach { pair ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                pair.forEach { spec ->
                    Column(
                        Modifier
                            .weight(1f)
                            .clip(MaterialTheme.shapes.large)
                            .background(SurfaceLow)
                            .border(1.dp, OutlineSoft, MaterialTheme.shapes.large)
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(spec.kind.icon(), null, tint = AccentText, modifier = Modifier.size(20.dp))
                            Text(spec.label, style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
                        }
                        Text(spec.value, style = MaterialTheme.typography.titleMedium, color = OnSurfaceText)
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        Row(
            Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.large)
                .background(SurfaceLow)
                .border(1.dp, OutlineSoft, MaterialTheme.shapes.large)
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(Icons.Filled.CheckCircle, null, tint = Success)
            Column(Modifier.weight(1f)) {
                Text(energyTitle, style = MaterialTheme.typography.labelLarge, color = OnSurfaceText)
                Text(energySubtitle, style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
            }
            Icon(Icons.Filled.Bolt, null, tint = AccentText)
        }
    }
}
