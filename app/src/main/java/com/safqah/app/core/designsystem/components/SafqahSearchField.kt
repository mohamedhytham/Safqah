package com.safqah.app.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.safqah.app.core.designsystem.*
import com.safqah.app.core.i18n.Text

@Composable
fun SafqahSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "ابحث عن عقار، سيارة فاخرة، تحفة فنية...",
    filterActive: Boolean = false,
    onFilterClick: () -> Unit = {},
    showFilter: Boolean = true,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
        shape = MaterialTheme.shapes.large,
        placeholder = { Text(placeholder, style = MaterialTheme.typography.bodyMedium, color = OnSurfaceMuted) },
        leadingIcon = { Icon(Icons.Filled.Search, null, tint = OnSurfaceMuted) },
        trailingIcon = {
            if (showFilter) {
                IconButton(onClick = onFilterClick) {
                    Box {
                        Icon(Icons.Filled.Tune, contentDescription = "تصفية", tint = AccentText)
                        if (filterActive) {
                            Box(
                                Modifier
                                    .size(9.dp)
                                    .align(Alignment.TopEnd)
                                    .background(LiveRed, CircleShape)
                            )
                        }
                    }
                }
            } else if (value.isNotEmpty()) {
                IconButton(onClick = { onValueChange("") }) {
                    Icon(Icons.Filled.Close, contentDescription = "مسح", tint = OnSurfaceMuted)
                }
            }
        },
        textStyle = MaterialTheme.typography.bodyMedium,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = SurfaceHigh,
            unfocusedContainerColor = SurfaceHigh,
            focusedBorderColor = Accent,
            unfocusedBorderColor = OutlineSoft,
            cursorColor = Accent,
            focusedTextColor = OnSurfaceText,
            unfocusedTextColor = OnSurfaceText,
        ),
    )
}
