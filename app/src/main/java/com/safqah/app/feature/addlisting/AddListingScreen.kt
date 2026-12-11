package com.safqah.app.feature.addlisting

import android.content.ActivityNotFoundException
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.safqah.app.core.designsystem.*
import com.safqah.app.core.designsystem.components.SubScreenTopBar
import com.safqah.app.core.util.CurrencyFormatter
import com.safqah.app.core.util.TimeFormatter
import com.safqah.app.core.i18n.tr
import com.safqah.app.domain.model.AuctionCategory
import com.safqah.app.domain.model.PropertyType
import java.io.File
import java.util.Calendar
import java.util.TimeZone
import com.safqah.app.core.i18n.Text

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddListingScreen(
    initialCategory: AuctionCategory,
    onBack: () -> Unit,
    onPublished: (String, AuctionCategory) -> Unit,
    viewModel: AddListingViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(initialCategory) { viewModel.applyInitialCategory(initialCategory) }
    LaunchedEffect(state.publishedId) { state.publishedId?.let { onPublished(it, state.publishedCategory) } }
    LaunchedEffect(state.message) {
        state.message?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.clearMessage()
        }
    }

    // ---------- الكاميرا ----------
    // المسار بيتحفظ عشان لو الأندرويد قفل التطبيق وقت فتح الكاميرا الصورة ما تضيعش
    var pendingPath by rememberSaveable { mutableStateOf<String?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        pendingPath?.let { viewModel.onCameraResult(File(it), ok) }
        pendingPath = null
    }
    fun openCamera() {
        if (state.photos.size >= MAX_PHOTOS) {
            Toast.makeText(context, "الحد الأقصى $MAX_PHOTOS صور", Toast.LENGTH_SHORT).show()
            return
        }
        val file = viewModel.newCameraFile()
        pendingPath = file.absolutePath
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        try {
            cameraLauncher.launch(uri)
        } catch (e: ActivityNotFoundException) {
            pendingPath = null
            Toast.makeText(context, "لا يوجد تطبيق كاميرا على الجهاز", Toast.LENGTH_SHORT).show()
        }
    }

    // ---------- المعرض ----------
    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(MAX_PHOTOS)
    ) { uris -> viewModel.onGalleryPicked(uris) }
    fun openGallery() {
        if (state.photos.size >= MAX_PHOTOS) {
            Toast.makeText(context, "الحد الأقصى $MAX_PHOTOS صور", Toast.LENGTH_SHORT).show()
            return
        }
        galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    // ---------- اختيار الموعد ----------
    var showDate by remember { mutableStateOf(false) }
    var showTime by remember { mutableStateOf(false) }
    var pickedDay by remember { mutableStateOf<Calendar?>(null) } // يوم محلي مختار

    Column(Modifier.fillMaxSize().background(SafqahBackground)) {
        SubScreenTopBar(title = "مزاد جديد", onBack = onBack)

        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            // ===== الصور =====
            FormSection("الصور", "صوّر بالكاميرا أو اختار من المعرض (${state.photos.size}/$MAX_PHOTOS). أول صورة هي الغلاف.") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    item { PhotoActionTile("الكاميرا", Icons.Filled.AddAPhoto, ::openCamera) }
                    item { PhotoActionTile("المعرض", Icons.Filled.PhotoLibrary, ::openGallery) }
                    items(state.photos, key = { it }) { uri ->
                        PhotoThumb(
                            uri = uri,
                            isCover = uri == state.photos.first(),
                            onClick = { viewModel.makeCover(uri) },
                            onRemove = { viewModel.removePhoto(uri) },
                        )
                    }
                }
                if (state.showErrors && !state.photosValid) ErrorLine("أضف صورة واحدة على الأقل")
                else if (state.photos.size > 1) {
                    Text("اضغط على أي صورة لجعلها الغلاف", style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
                }
            }

            // ===== البيانات الأساسية =====
            FormSection("بيانات المزاد") {
                Text("القسم", style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ListingCategories) { c ->
                        ChoiceChip(c.label, selected = c == state.category) { viewModel.onCategory(c) }
                    }
                }
                if (state.isRealEstate) {
                    Text("نوع العقار", style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(PropertyType.entries.toList()) { t ->
                            ChoiceChip(t.label, selected = t == state.type) { viewModel.onType(t) }
                        }
                    }
                } else {
                    Text("الحالة", style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(Conditions) { c ->
                            ChoiceChip(c, selected = c == state.condition) { viewModel.onCondition(c) }
                        }
                    }
                }
                AppField("عنوان الإعلان", state.title, viewModel::onTitle,
                    error = if (state.showErrors && !state.titleValid) "اكتب عنواناً من 5 أحرف على الأقل" else null)
                AppField(if (state.isRealEstate) "الموقع (المدينة • الحي)" else "المدينة", state.location, viewModel::onLocation,
                    error = if (state.showErrors && !state.locationValid) "حدد موقع العقار" else null)
                if (state.isRealEstate) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    AppField("المساحة", state.area, viewModel::onArea, Modifier.weight(1f),
                        error = if (state.showErrors && !state.areaValid) "غير صحيحة" else null,
                        keyboard = KeyboardType.Number, suffix = "م²", ltr = true)
                    AppField("عدد الغرف", state.rooms, viewModel::onRooms, Modifier.weight(1f),
                        keyboard = KeyboardType.Number, ltr = true)
                }
                AppField("الوصف (اختياري)", state.description, viewModel::onDescription,
                    singleLine = false, minLines = 3)
            }

            // ===== الأسعار =====
            FormSection("الأسعار", "${tr("الأسعار بعملة")} ${CurrencyFormatter.current.label} (${CurrencyFormatter.SYMBOL}). ${tr("غيّر العملة من الإعدادات")}") {
                AppField("السعر الافتتاحي", state.price, viewModel::onPrice,
                    error = if (state.showErrors && !state.priceValid) "اكتب السعر الافتتاحي" else null,
                    helper = if (state.priceValue > 0) "${CurrencyFormatter.number(state.priceValue)} ${CurrencyFormatter.SYMBOL}" else null,
                    keyboard = KeyboardType.Number, suffix = CurrencyFormatter.SYMBOL, ltr = true)
                AppField("الحد الأدنى للزيادة", state.increment, viewModel::onIncrement,
                    error = if (state.showErrors && !state.incrementValid) "لازم يكون أكبر من صفر وأقل من السعر" else null,
                    helper = if (state.incrementValue > 0) "+${CurrencyFormatter.number(state.incrementValue)} ${CurrencyFormatter.SYMBOL}" else null,
                    keyboard = KeyboardType.Number, suffix = CurrencyFormatter.SYMBOL, ltr = true)
                if (state.priceValue > 0) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf(0.005, 0.01, 0.02, 0.05)) { pct ->
                            val raw = (state.priceValue * pct).toLong()
                            val step = when {
                                raw >= 1000 -> raw / 100 * 100
                                raw >= 100 -> raw / 10 * 10
                                else -> raw.coerceAtLeast(1)
                            }
                            ChoiceChip("+${CurrencyFormatter.number(step)} ${CurrencyFormatter.SYMBOL}", selected = state.incrementValue == step) {
                                viewModel.onIncrement(step.toString())
                            }
                        }
                    }
                }
            }

            // ===== التوقيت =====
            FormSection("موعد المزاد") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChoiceChip("ابدأ فوراً", selected = state.startNow) { viewModel.onStartNow(true) }
                    ChoiceChip("جدولة موعد", selected = !state.startNow) {
                        viewModel.onStartNow(false)
                        if (state.startMillis == 0L) showDate = true
                    }
                }
                if (!state.startNow) {
                    Surface(
                        onClick = { showDate = true },
                        shape = MaterialTheme.shapes.large,
                        color = SurfaceHigh,
                        border = BorderStroke(1.dp, if (state.showErrors && !state.startValid) Danger else OutlineSoft),
                    ) {
                        Row(
                            Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(Icons.Filled.CalendarMonth, null, tint = AccentText)
                            Column(Modifier.weight(1f)) {
                                Text("يبدأ المزاد", style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
                                Text(
                                    if (state.startMillis > 0) TimeFormatter.formatSchedule(state.startMillis)
                                    else "اختر التاريخ والوقت",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = OnSurfaceText,
                                )
                            }
                        }
                    }
                    if (state.showErrors && !state.startValid) ErrorLine("اختر موعداً بعد 5 دقائق على الأقل من الآن")
                }
                Text("مدة المزاد", style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf(15, 60, 240, 720, 1440, 4320)) { m ->
                        ChoiceChip(TimeFormatter.formatDuration(m * 60_000L), selected = state.durationMinutes == m) {
                            viewModel.onDuration(m)
                        }
                    }
                }
                val startAt = if (state.startNow) System.currentTimeMillis() else state.startMillis
                if (startAt > 0) {
                    Row(
                        Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium).background(SurfaceLow)
                            .border(1.dp, OutlineSoft, MaterialTheme.shapes.medium).padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(Icons.Filled.Schedule, null, tint = AccentText)
                        Column {
                            Text("ينتهي المزاد", style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
                            Text(
                                TimeFormatter.formatSchedule(startAt + state.durationMinutes * 60_000L),
                                style = MaterialTheme.typography.labelLarge,
                                color = OnSurfaceText,
                            )
                        }
                    }
                }
            }

            Text(
                "بعد النشر يمر المزاد بمراجعة الفحص الفني والتوثيق قبل اعتماده.",
                style = MaterialTheme.typography.labelSmall,
                color = OnSurfaceMuted,
            )
        }

        Column(Modifier.fillMaxWidth().background(SurfaceLow).padding(16.dp)) {
            Button(
                onClick = viewModel::publish,
                enabled = !state.publishing,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = MaterialTheme.shapes.large,
                colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = OnAccent),
            ) {
                if (state.publishing) {
                    CircularProgressIndicator(Modifier.size(20.dp), color = OnAccent, strokeWidth = 2.dp)
                } else {
                    Text("نشر المزاد", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }

    // ---------- نوافذ التاريخ والوقت ----------
    if (showDate) {
        val todayUtc = Calendar.getInstance().let {
            Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                clear(); set(it[Calendar.YEAR], it[Calendar.MONTH], it[Calendar.DAY_OF_MONTH])
            }.timeInMillis
        }
        val dateState = rememberDatePickerState(
            initialSelectedDateMillis = todayUtc,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis >= todayUtc
            },
        )
        DatePickerDialog(
            onDismissRequest = { showDate = false },
            confirmButton = {
                TextButton(onClick = {
                    dateState.selectedDateMillis?.let { utc ->
                        val u = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = utc }
                        pickedDay = Calendar.getInstance().apply {
                            clear(); set(u[Calendar.YEAR], u[Calendar.MONTH], u[Calendar.DAY_OF_MONTH])
                        }
                        showDate = false
                        showTime = true
                    }
                }) { Text("التالي", color = AccentText) }
            },
            dismissButton = { TextButton(onClick = { showDate = false }) { Text("إلغاء", color = OnSurfaceMuted) } },
        ) { DatePicker(state = dateState) }
    }

    if (showTime) {
        val timeState = rememberTimePickerState(
            initialHour = (Calendar.getInstance()[Calendar.HOUR_OF_DAY] + 1) % 24,
            initialMinute = 0,
            is24Hour = false,
        )
        AlertDialog(
            onDismissRequest = { showTime = false },
            containerColor = SurfaceMid,
            text = { TimePicker(state = timeState) },
            confirmButton = {
                TextButton(onClick = {
                    pickedDay?.let { day ->
                        val millis = (day.clone() as Calendar).apply {
                            set(Calendar.HOUR_OF_DAY, timeState.hour)
                            set(Calendar.MINUTE, timeState.minute)
                            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
                        }.timeInMillis
                        viewModel.onStartMillis(millis)
                    }
                    showTime = false
                }) { Text("تأكيد", color = AccentText) }
            },
            dismissButton = { TextButton(onClick = { showTime = false }) { Text("إلغاء", color = OnSurfaceMuted) } },
        )
    }
}

// ---------------- مكونات الشاشة ----------------

@Composable
private fun FormSection(
    title: String,
    subtitle: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Column {
            Text(title, style = MaterialTheme.typography.titleMedium, color = OnSurfaceText)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
        }
        content()
    }
}

@Composable
private fun ErrorLine(text: String) =
    Text(text, style = MaterialTheme.typography.labelSmall, color = Danger)

@Composable
private fun PhotoActionTile(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Column(
        Modifier
            .size(96.dp)
            .clip(MaterialTheme.shapes.large)
            .background(Accent.copy(alpha = 0.10f))
            .border(1.dp, Accent.copy(alpha = 0.5f), MaterialTheme.shapes.large)
            .clickable(onClick = onClick),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(icon, null, tint = AccentText, modifier = Modifier.size(28.dp))
        Spacer(Modifier.height(6.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = AccentText)
    }
}

@Composable
private fun PhotoThumb(uri: String, isCover: Boolean, onClick: () -> Unit, onRemove: () -> Unit) {
    Box(
        Modifier
            .size(96.dp)
            .clip(MaterialTheme.shapes.large)
            .background(SurfaceHigh)
            .border(
                if (isCover) 2.dp else 1.dp,
                if (isCover) Accent else OutlineSoft,
                MaterialTheme.shapes.large,
            )
            .clickable(onClick = onClick),
    ) {
        AsyncImage(
            model = uri,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            placeholder = ColorPainter(SurfaceHigh),
            error = ColorPainter(SurfaceHigh),
            modifier = Modifier.fillMaxSize(),
        )
        if (isCover) {
            Text(
                "الغلاف",
                modifier = Modifier.align(Alignment.BottomStart).padding(6.dp)
                    .clip(CircleShape).background(Accent).padding(horizontal = 8.dp, vertical = 2.dp),
                style = MaterialTheme.typography.labelSmall,
                color = OnAccent,
            )
        }
        Box(
            Modifier.align(Alignment.TopEnd).padding(6.dp).size(24.dp)
                .clip(CircleShape).background(MediaScrim)
                .clickable(onClick = onRemove),
            contentAlignment = Alignment.Center,
        ) { Icon(Icons.Filled.Close, "حذف الصورة", tint = OnMedia, modifier = Modifier.size(14.dp)) }
    }
}

@Composable
private fun ChoiceChip(text: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = if (selected) Accent else SurfaceHigh,
        border = BorderStroke(1.dp, if (selected) Accent else OutlineSoft),
    ) {
        Text(
            text,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) OnAccent else OnSurfaceText,
            maxLines = 1,
        )
    }
}

@Composable
private fun AppField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    error: String? = null,
    helper: String? = null,
    keyboard: KeyboardType = KeyboardType.Text,
    suffix: String? = null,
    ltr: Boolean = false,
    singleLine: Boolean = true,
    minLines: Int = 1,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        singleLine = singleLine,
        minLines = minLines,
        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
        isError = error != null,
        supportingText = when {
            error != null -> ({ Text(error, style = MaterialTheme.typography.labelSmall) })
            helper != null -> ({ Text(helper, style = MaterialTheme.typography.labelSmall, color = AccentText) })
            else -> null
        },
        suffix = suffix?.let { { Text(it, style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted) } },
        keyboardOptions = KeyboardOptions(keyboardType = keyboard),
        shape = MaterialTheme.shapes.large,
        textStyle = if (ltr) MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr)
        else MaterialTheme.typography.bodyMedium,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = SurfaceHigh,
            unfocusedContainerColor = SurfaceHigh,
            errorContainerColor = SurfaceHigh,
            focusedBorderColor = Accent,
            unfocusedBorderColor = OutlineSoft,
            errorBorderColor = Danger,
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
