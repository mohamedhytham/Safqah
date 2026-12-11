package com.safqah.app.feature.addlisting

import android.net.Uri
import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.safqah.app.core.common.toAppError
import com.safqah.app.core.i18n.tr
import com.safqah.app.core.util.ArabicNumberFormat
import com.safqah.app.core.util.CurrencyFormatter
import com.safqah.app.data.notification.AppNotifier
import com.safqah.app.di.AppModule
import com.safqah.app.domain.model.AuctionCategory
import com.safqah.app.domain.model.NewListing
import com.safqah.app.domain.model.NotificationType
import com.safqah.app.domain.model.PropertyType
import com.safqah.app.domain.repository.AuctionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class AddListingViewModel(
    private val repository: AuctionRepository = AppModule.auctionRepository,
    private val notifier: AppNotifier = AppModule.notifier,
) : ViewModel() {

    private val _state = MutableStateFlow(AddListingUiState())
    val uiState: StateFlow<AddListingUiState> = _state.asStateFlow()
    private var initialApplied = false

    private val photosDir: File
        get() = File(AppModule.context.filesDir, "listings").apply { mkdirs() }

    /** القسم المبدئي القادم من الشاشة السابقة (مرة واحدة فقط). */
    fun applyInitialCategory(category: AuctionCategory) {
        if (initialApplied) return
        initialApplied = true
        _state.update { it.copy(category = category) }
    }

    fun newCameraFile(): File = File(photosDir, "IMG_${System.currentTimeMillis()}.jpg")

    fun onCameraResult(file: File, success: Boolean) {
        if (success && file.exists() && file.length() > 0) addPhotoPaths(listOf(file)) else file.delete()
    }

    fun onGalleryPicked(uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            val room = MAX_PHOTOS - _state.value.photos.size
            val copied = withContext(Dispatchers.IO) {
                uris.take(room.coerceAtLeast(0)).mapNotNull { uri ->
                    runCatching {
                        val out = File(photosDir, "IMG_${System.nanoTime()}.jpg")
                        AppModule.context.contentResolver.openInputStream(uri)?.use { input ->
                            out.outputStream().use { input.copyTo(it) }
                        } ?: return@runCatching null
                        out
                    }.getOrNull()
                }
            }
            if (copied.isEmpty()) _state.update { it.copy(message = tr("تعذر تحميل الصور")) }
            else addPhotoPaths(copied)
            if (uris.size > room) _state.update { it.copy(message = tr("الحد الأقصى 10 صور")) }
        }
    }

    private fun addPhotoPaths(files: List<File>) = _state.update {
        it.copy(photos = (it.photos + files.map { f -> f.toUri().toString() }).take(MAX_PHOTOS))
    }

    fun removePhoto(uri: String) {
        runCatching { File(Uri.parse(uri).path.orEmpty()).delete() }
        _state.update { it.copy(photos = it.photos - uri) }
    }

    fun makeCover(uri: String) = _state.update { it.copy(photos = listOf(uri) + (it.photos - uri)) }

    fun onCategory(v: AuctionCategory) = _state.update { it.copy(category = v) }
    fun onTitle(v: String) = _state.update { it.copy(title = v.take(80)) }
    fun onType(v: PropertyType) = _state.update { it.copy(type = v) }
    fun onCondition(v: String) = _state.update { it.copy(condition = v) }
    fun onLocation(v: String) = _state.update { it.copy(location = v.take(60)) }
    fun onArea(v: String) = _state.update { it.copy(area = ArabicNumberFormat.digitsOnly(v).take(7)) }
    fun onRooms(v: String) = _state.update { it.copy(rooms = ArabicNumberFormat.digitsOnly(v).take(2)) }
    fun onDescription(v: String) = _state.update { it.copy(description = v.take(500)) }
    fun onPrice(v: String) = _state.update { it.copy(price = ArabicNumberFormat.digitsOnly(v).take(12).trimStart('0')) }
    fun onIncrement(v: String) = _state.update { it.copy(increment = ArabicNumberFormat.digitsOnly(v).take(10).trimStart('0')) }
    fun onStartNow(v: Boolean) = _state.update { it.copy(startNow = v) }
    fun onStartMillis(v: Long) = _state.update { it.copy(startMillis = v, startNow = false) }
    fun onDuration(minutes: Int) = _state.update { it.copy(durationMinutes = minutes) }
    fun clearMessage() = _state.update { it.copy(message = null) }

    fun publish() {
        val s = _state.value
        if (s.publishing) return
        if (!s.allValid) {
            _state.update { it.copy(showErrors = true, message = tr("راجع الحقول المطلوبة")) }
            return
        }
        _state.update { it.copy(publishing = true) }
        viewModelScope.launch {
            val result = repository.addListing(
                NewListing(
                    category = s.category,
                    title = s.title.trim(),
                    propertyType = if (s.isRealEstate) s.type else null,
                    condition = if (s.isRealEstate) null else s.condition,
                    location = s.location.trim(),
                    areaSqm = if (s.isRealEstate) s.area.toInt() else 0,
                    rooms = if (s.isRealEstate) s.rooms.toIntOrNull() ?: 0 else 0,
                    description = s.description.trim(),
                    // المستخدم كتب بالعملة المختارة، والتخزين بالعملة الأساسية
                    startingPrice = CurrencyFormatter.toBase(s.priceValue),
                    minIncrement = CurrencyFormatter.toBase(s.incrementValue).coerceAtLeast(1),
                    startsAtMillis = if (s.startNow) 0L else s.startMillis,
                    durationMillis = s.durationMinutes * 60_000L,
                    photoUris = s.photos,
                )
            )
            result
                .onSuccess { id ->
                    notifier.notify(
                        tr("تمت إضافة مزادك"),
                        "${s.title.trim()} ${tr("بانتظار مراجعة الفحص الفني")}",
                        NotificationType.AUCTION,
                    )
                    _state.update { it.copy(publishing = false, publishedId = id, publishedCategory = s.category) }
                }
                .onFailure { e ->
                    _state.update { it.copy(publishing = false, message = e.toAppError().userMessage) }
                }
        }
    }
}
