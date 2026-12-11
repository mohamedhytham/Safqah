package com.safqah.app.data.repository

import com.safqah.app.core.common.AppError
import com.safqah.app.core.common.AppException
import com.safqah.app.core.util.TimeFormatter
import com.safqah.app.data.FakeApi
import com.safqah.app.domain.model.*
import com.safqah.app.domain.repository.AuctionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.util.concurrent.ConcurrentHashMap

/** تغيّر حالة مزاد (جاري/انتهى) لتنبيه المستخدم. */
data class StatusChange(val auction: Auction, val to: AuctionStatus)

class FakeAuctionRepository : AuctionRepository {
    private val auctions = MutableStateFlow(FakeData.auctions)
    private val createdAssets = ConcurrentHashMap<String, Asset>()

    override fun observeAuctions(): Flow<List<Auction>> = auctions.asStateFlow()

    override fun observeAuction(id: String): Flow<Auction?> =
        auctions.map { list -> list.firstOrNull { it.id == id } }.distinctUntilChanged()

    override suspend fun refresh(): Result<Unit> = FakeApi.call { Unit }

    override suspend fun getAuction(id: String): Result<Auction> = FakeApi.call(latencyMs = 150) {
        auctions.value.firstOrNull { it.id == id } ?: throw AppException(AppError.NotFound)
    }

    override suspend fun getAsset(id: String): Result<Asset> = FakeApi.call(latencyMs = 200) {
        createdAssets[id]
            ?: if (auctions.value.any { it.id == id }) FakeData.assetFor(id) else throw AppException(AppError.NotFound)
    }

    // ---------- أدوات للمحاكاة (تُحذف مع ربط API) ----------

    fun snapshot(): List<Auction> = auctions.value

    fun applyBid(auctionId: String, amount: Long) = auctions.update { list ->
        list.map {
            if (it.id == auctionId) it.copy(currentBid = amount, bidsCount = it.bidsCount + 1) else it
        }
    }

    /** يحدّث حالات المزادات حسب الوقت ويرجّع اللي اتغيّر. */
    fun tick(now: Long): List<StatusChange> {
        val changes = mutableListOf<StatusChange>()
        auctions.update { list ->
            changes.clear()
            list.map { a ->
                when {
                    a.status == AuctionStatus.UPCOMING && a.startsAtMillis in 1..now -> {
                        a.copy(status = AuctionStatus.LIVE).also { changes += StatusChange(it, AuctionStatus.LIVE) }
                    }
                    a.status == AuctionStatus.LIVE && a.endsAtMillis <= now -> {
                        a.copy(status = AuctionStatus.ENDED).also { changes += StatusChange(it, AuctionStatus.ENDED) }
                    }
                    else -> a
                }
            }
        }
        return changes.toList()
    }

    override suspend fun addListing(listing: NewListing): Result<String> = FakeApi.call(latencyMs = 600) {
        val now = System.currentTimeMillis()
        val id = "L$now"
        val startsNow = listing.startsAtMillis <= now + 60_000
        val start = if (startsNow) now else listing.startsAtMillis
        val end = start + listing.durationMillis
        val photos = listing.photoUris
        val isRealEstate = listing.category == AuctionCategory.REAL_ESTATE
        val label = if (isRealEstate) "${listing.propertyType?.label ?: "عقار"} • عقار"
        else "${listing.category.label} • ${listing.condition.orEmpty()}".trimEnd(' ', '•')

        val auction = Auction(
            id = id,
            title = listing.title,
            categoryLabel = label,
            category = listing.category,
            imageUrl = photos.first(),
            gallery = photos,
            status = if (startsNow) AuctionStatus.LIVE else AuctionStatus.UPCOMING,
            currentBid = listing.startingPrice,
            startingPrice = listing.startingPrice,
            minIncrement = listing.minIncrement,
            bidsCount = 0,
            viewers = 0,
            startsAtMillis = start,
            endsAtMillis = end,
            totalDurationMillis = listing.durationMillis,
            inspectionVerified = false,
            inspectionScore = 0,
            location = listing.location,
            sellerName = "أنت",
            sellerRating = 0.0,
            sellerReviews = 0,
            isMine = true,
        )

        val specs = buildList {
            if (isRealEstate) {
                add(AssetSpec("المساحة الإجمالية", "${listing.areaSqm} م²", SpecKind.AREA))
                add(AssetSpec("نوع العقار", listing.propertyType?.label.orEmpty(), SpecKind.FACADE))
                if (listing.rooms > 0) add(AssetSpec("عدد الغرف", "${listing.rooms} غرف", SpecKind.ROOMS))
            }
            add(AssetSpec("الموقع", listing.location, SpecKind.FACILITIES))
        }

        createdAssets[id] = Asset(
            id = id,
            code = "NEW-${id.takeLast(5)}",
            title = listing.title,
            categoryLabel = label,
            imageUrls = photos,
            electronicDeedNo = "بانتظار التوثيق",
            inspectorName = "بانتظار تعيين جهة فاحصة",
            inspectorRating = 0.0,
            inspection = InspectionReport(
                score = 0,
                items = listOf(
                    InspectionItem("حالة الفحص", "قيد المراجعة"),
                    InspectionItem("التوثيق", "بانتظار التوثيق"),
                ),
                pdfSizeMb = 0.0,
            ),
            specs = specs,
            energyTitle = "وصف المعروض",
            energySubtitle = listing.description.ifBlank { "لم يتم إضافة وصف" },
            startingPrice = listing.startingPrice,
            minIncrement = listing.minIncrement,
            depositAmount = FakeData.depositFor(listing.startingPrice),
            startsAtMillis = start,
            startsAtLabel = TimeFormatter.formatSchedule(start),
        )
        auctions.update { listOf(auction) + it }
        id
    }
}
