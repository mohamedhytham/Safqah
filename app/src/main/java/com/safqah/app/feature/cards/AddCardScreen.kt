package com.safqah.app.feature.cards

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.safqah.app.core.designsystem.*
import com.safqah.app.core.designsystem.components.SubScreenTopBar
import com.safqah.app.core.i18n.Text

@Composable
fun AddCardScreen(
    onBack: () -> Unit,
    viewModel: AddCardViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.saved) { if (state.saved) onBack() }

    Column(Modifier.fillMaxSize().background(SafqahBackground)) {
        SubScreenTopBar(title = "إضافة بطاقة", onBack = onBack)

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            CardFace(
                brand = state.brand,
                numberText = if (state.number.isEmpty()) "•••• •••• •••• ••••" else state.numberFormatted,
                holder = state.holder.uppercase(),
                expiry = state.expiryFormatted,
            )

            CardField(
                label = "رقم البطاقة",
                value = state.numberFormatted,
                onValueChange = viewModel::onNumber,
                isError = state.showErrors && !state.numberValid,
                errorText = "رقم البطاقة غير صحيح",
                keyboardType = KeyboardType.Number,
                ltr = true,
            )
            CardField(
                label = "الاسم على البطاقة",
                value = state.holder,
                onValueChange = viewModel::onHolder,
                isError = state.showErrors && !state.holderValid,
                errorText = "اكتب الاسم كما هو على البطاقة",
                keyboardType = KeyboardType.Text,
                ltr = false,
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CardField(
                    label = "الانتهاء (MM/YY)",
                    value = state.expiryFormatted,
                    onValueChange = viewModel::onExpiry,
                    isError = state.showErrors && !state.expiryValid,
                    errorText = "تاريخ غير صالح",
                    keyboardType = KeyboardType.Number,
                    ltr = true,
                    modifier = Modifier.weight(1f),
                )
                CardField(
                    label = "CVV",
                    value = state.cvv,
                    onValueChange = viewModel::onCvv,
                    isError = state.showErrors && !state.cvvValid,
                    errorText = "غير صحيح",
                    keyboardType = KeyboardType.NumberPassword,
                    ltr = true,
                    modifier = Modifier.weight(1f),
                )
            }

            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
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

        Column(Modifier.fillMaxWidth().background(SurfaceLow).padding(16.dp)) {
            Button(
                onClick = viewModel::save,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = MaterialTheme.shapes.large,
                colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = OnAccent),
            ) { Text("حفظ البطاقة", style = MaterialTheme.typography.labelLarge) }
        }
    }
}

@Composable
private fun CardField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    isError: Boolean,
    errorText: String,
    keyboardType: KeyboardType,
    ltr: Boolean,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
        isError = isError,
        supportingText = if (isError) {
            { Text(errorText, style = MaterialTheme.typography.labelSmall) }
        } else null,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = MaterialTheme.shapes.large,
        textStyle = if (ltr) {
            MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr)
        } else {
            MaterialTheme.typography.bodyMedium
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = SurfaceHigh,
            unfocusedContainerColor = SurfaceHigh,
            focusedBorderColor = Accent,
            unfocusedBorderColor = OutlineSoft,
            errorBorderColor = Danger,
            errorContainerColor = SurfaceHigh,
            cursorColor = Accent,
            focusedTextColor = OnSurfaceText,
            unfocusedTextColor = OnSurfaceText,
            focusedLabelColor = AccentText,
            unfocusedLabelColor = OnSurfaceMuted,
            errorLabelColor = Danger,
            errorSupportingTextColor = Danger,
        ),
    )
}
