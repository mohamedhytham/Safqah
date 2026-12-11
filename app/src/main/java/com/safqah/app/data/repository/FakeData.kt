package com.safqah.app.data.repository

import com.safqah.app.core.util.TimeFormatter
import com.safqah.app.domain.model.*

/** بيانات تجريبية. لما تربط API حقيقي احذف هذا الملف وبدّل الـ Fake repositories. */
object FakeData {
    const val LIVE_ID = "9921"
    private const val MIN = 60_000L
    private const val HOUR = 60 * MIN

    /** رقم مزايدي (أنا) في بيانات المزايدات. */
    const val ME_ID = "771"

    private val now = System.currentTimeMillis()

    /** التأمين المطلوب لحجز المشاركة في مزاد حسب سعره الافتتاحي. */
    fun depositFor(startingPrice: Long): Long = DepositPolicy.forStartingPrice(startingPrice)

    val auctions: List<Auction> = listOf(
        Auction(
            id = LIVE_ID,
            title = "بورش 911 GT3 RS إصدار حلبات",
            categoryLabel = "مركبات استثنائية • طراز 2024",
            category = AuctionCategory.CARS,
            imageUrl = ImageUrls.PORSCHE,
            gallery = listOf(ImageUrls.PORSCHE_ROOM, ImageUrls.PORSCHE, ImageUrls.PORSCHE_SHOWROOM, ImageUrls.PORSCHE_ROOM),
            status = AuctionStatus.LIVE,
            currentBid = 585_000, startingPrice = 400_000, minIncrement = 2_500,
            bidsCount = 48, viewers = 1_240,
            endsAtMillis = now + 3 * MIN + 22_000, totalDurationMillis = 15 * MIN,
            inspectionVerified = true, inspectionScore = 98, isStreaming = true,
        ),
        Auction(
            id = "2",
            title = "قصر المودرن الذكي 950م²",
            categoryLabel = "عقار استثماري فاخر",
            category = AuctionCategory.REAL_ESTATE,
            imageUrl = ImageUrls.VILLA,
            gallery = listOf(ImageUrls.VILLA, ImageUrls.VILLA_DETAILS),
            status = AuctionStatus.LIVE,
            currentBid = 9_450_000, startingPrice = 8_200_000, minIncrement = 50_000,
            bidsCount = 22, viewers = 310,
            endsAtMillis = now + 2 * HOUR + 15 * MIN + 40_000, totalDurationMillis = 4 * HOUR,
            inspectionVerified = true, inspectionScore = 96,
            location = "الرياض • حي حطين",
        ),
        Auction(
            id = "3",
            title = "رولكس دايتونا كوزموغراف ذهب أصفر",
            categoryLabel = "مقتنيات نادرة • ساعات يد",
            category = AuctionCategory.WATCHES,
            imageUrl = ImageUrls.ROLEX,
            gallery = listOf(ImageUrls.ROLEX, ImageUrls.ROLEX_BLACK),
            status = AuctionStatus.LIVE,
            currentBid = 92_000, startingPrice = 60_000, minIncrement = 2_000,
            bidsCount = 59, viewers = 540,
            endsAtMillis = now + 38 * MIN + 12_000, totalDurationMillis = 2 * HOUR,
            inspectionVerified = true, inspectionScore = 95,
            location = "توثيق جنيف الأصلي",
        ),
        Auction(
            id = "4",
            title = "طقم مجوهرات زمرد كولومبي والماس",
            categoryLabel = "مجوهرات ملكية نادرة",
            category = AuctionCategory.JEWELRY,
            imageUrl = ImageUrls.JEWELRY,
            status = AuctionStatus.ENDED,
            currentBid = 240_000, startingPrice = 150_000, minIncrement = 5_000,
            bidsCount = 31, viewers = 0,
            endsAtMillis = now - HOUR, totalDurationMillis = 2 * HOUR,
            inspectionVerified = true, inspectionScore = 99,
        ),
        // ---------- سيارات ----------
        Auction(
            id = "5", title = "مرسيدس AMG G63 إصدار 2023",
            categoryLabel = "مركبات استثنائية • دفع رباعي", category = AuctionCategory.CARS,
            imageUrl = ImageUrls.PORSCHE_SHOWROOM, gallery = listOf(ImageUrls.PORSCHE_SHOWROOM),
            status = AuctionStatus.LIVE,
            currentBid = 720_000, startingPrice = 600_000, minIncrement = 5_000,
            bidsCount = 36, viewers = 420,
            endsAtMillis = now + 52 * MIN, totalDurationMillis = 2 * HOUR,
            inspectionVerified = true, inspectionScore = 97,
        ),
        Auction(
            id = "6", title = "لامبورغيني أوراكان EVO",
            categoryLabel = "مركبات استثنائية • سبورت", category = AuctionCategory.CARS,
            imageUrl = ImageUrls.PORSCHE_ROOM, gallery = listOf(ImageUrls.PORSCHE_ROOM),
            status = AuctionStatus.UPCOMING,
            currentBid = 850_000, startingPrice = 850_000, minIncrement = 10_000,
            bidsCount = 0, viewers = 0,
            startsAtMillis = now + 5 * HOUR + 20 * MIN,
            endsAtMillis = now + 8 * HOUR + 20 * MIN, totalDurationMillis = 3 * HOUR,
            inspectionVerified = true, inspectionScore = 96,
        ),
        // ---------- عقارات ----------
        Auction(
            id = "7", title = "برج مكاتب تجاري - طريق الملك فهد",
            categoryLabel = "عقار تجاري استثماري", category = AuctionCategory.REAL_ESTATE,
            imageUrl = ImageUrls.VILLA_DETAILS, gallery = listOf(ImageUrls.VILLA_DETAILS, ImageUrls.VILLA),
            status = AuctionStatus.LIVE,
            currentBid = 24_500_000, startingPrice = 22_000_000, minIncrement = 100_000,
            bidsCount = 14, viewers = 180,
            endsAtMillis = now + 6 * HOUR, totalDurationMillis = 12 * HOUR,
            inspectionVerified = true, inspectionScore = 94,
            location = "الرياض • طريق الملك فهد",
        ),
        Auction(
            id = "8", title = "بنتهاوس الواجهة البحرية - جدة",
            categoryLabel = "عقار سكني فاخر", category = AuctionCategory.REAL_ESTATE,
            imageUrl = ImageUrls.VILLA, gallery = listOf(ImageUrls.VILLA, ImageUrls.VILLA_DETAILS),
            status = AuctionStatus.UPCOMING,
            currentBid = 6_800_000, startingPrice = 6_800_000, minIncrement = 50_000,
            bidsCount = 0, viewers = 0,
            startsAtMillis = now + 27 * HOUR,
            endsAtMillis = now + 31 * HOUR, totalDurationMillis = 4 * HOUR,
            inspectionVerified = true, inspectionScore = 95,
            location = "جدة • الواجهة البحرية",
        ),
        // ---------- ساعات ----------
        Auction(
            id = "9", title = "باتيك فيليب نوتيلوس 5711",
            categoryLabel = "مقتنيات نادرة • ساعات يد", category = AuctionCategory.WATCHES,
            imageUrl = ImageUrls.ROLEX_BLACK, gallery = listOf(ImageUrls.ROLEX_BLACK, ImageUrls.ROLEX),
            status = AuctionStatus.LIVE,
            currentBid = 1_150_000, startingPrice = 900_000, minIncrement = 10_000,
            bidsCount = 41, viewers = 610,
            endsAtMillis = now + 85 * MIN, totalDurationMillis = 3 * HOUR,
            inspectionVerified = true, inspectionScore = 99,
            location = "توثيق سويسرا الأصلي",
        ),
        Auction(
            id = "10", title = "أوديمار بيجيه رويال أوك",
            categoryLabel = "مقتنيات نادرة • ساعات يد", category = AuctionCategory.WATCHES,
            imageUrl = ImageUrls.ROLEX, gallery = listOf(ImageUrls.ROLEX),
            status = AuctionStatus.ENDED,
            currentBid = 410_000, startingPrice = 300_000, minIncrement = 5_000,
            bidsCount = 52, viewers = 0,
            endsAtMillis = now - 3 * HOUR, totalDurationMillis = 2 * HOUR,
            inspectionVerified = true, inspectionScore = 98,
        ),
        // ---------- مجوهرات ----------
        Auction(
            id = "11", title = "خاتم ألماس 5 قيراط - درجة D",
            categoryLabel = "مجوهرات ملكية نادرة", category = AuctionCategory.JEWELRY,
            imageUrl = ImageUrls.JEWELRY, gallery = listOf(ImageUrls.JEWELRY),
            status = AuctionStatus.LIVE,
            currentBid = 330_000, startingPrice = 250_000, minIncrement = 5_000,
            bidsCount = 27, viewers = 260,
            endsAtMillis = now + 3 * HOUR + 10 * MIN, totalDurationMillis = 5 * HOUR,
            inspectionVerified = true, inspectionScore = 99,
        ),
    )

    fun auction(id: String): Auction? = auctions.firstOrNull { it.id == id }

    /** يبني تفاصيل أصل من بيانات المزاد (قالب الفيلا للمواصفات). */
    fun assetFor(id: String): Asset {
        val a = auction(id) ?: return villaAsset
        return villaAsset.copy(
            id = a.id,
            code = "SA-${a.id}",
            title = a.title,
            categoryLabel = a.categoryLabel,
            imageUrls = a.gallery,
            startingPrice = a.startingPrice,
            minIncrement = a.minIncrement,
            depositAmount = depositFor(a.startingPrice),
            startsAtMillis = if (a.startsAtMillis > 0) a.startsAtMillis else villaAsset.startsAtMillis,
            startsAtLabel = TimeFormatter.formatSchedule(
                if (a.startsAtMillis > 0) a.startsAtMillis else villaAsset.startsAtMillis
            ),
        )
    }

    fun initialBids(a: Auction): List<Bid> {
        fun ago(sec: Int) = now - sec * 1_000L
        return when (a.id) {
            // أنا المتصدر في مزاد بورش
            LIVE_ID -> listOf(
                Bid(ME_ID, 585_000, "الرياض", ago(4), true, isMine = true),
                Bid("109", 582_500, "جدة", ago(12), false),
                Bid("764", 575_000, "الخبر", ago(28), false),
                Bid("301", 565_000, "دبي", ago(60), false),
            )
            // تم تجاوزي في رولكس
            "3" -> listOf(
                Bid("482", 92_000, "الرياض", ago(40), true),
                Bid(ME_ID, 90_000, "الرياض", ago(95), false, isMine = true),
                Bid("215", 88_000, "جدة", ago(150), false),
            )
            // فزت بمجوهرات الزمرد
            "4" -> listOf(
                Bid(ME_ID, 240_000, "الرياض", ago(3_700), true, isMine = true),
                Bid("640", 235_000, "الدمام", ago(3_900), false),
                Bid("215", 230_000, "جدة", ago(4_100), false),
            )
            else -> {
                if (a.bidsCount == 0) return emptyList()
                val step = a.minIncrement
                listOf(
                    Bid("482", a.currentBid, "الرياض", ago(9), true),
                    Bid("215", a.currentBid - step, "جدة", ago(35), false),
                    Bid("640", a.currentBid - step * 2, "الدمام", ago(80), false),
                )
            }
        }
    }

    val villaAsset = Asset(
        id = "2",
        code = "SA-904",
        title = "فيلا مودرن ذكية - حي حطين، الرياض",
        categoryLabel = "عقارات استثمارية فاخرة",
        imageUrls = listOf(ImageUrls.VILLA_DETAILS, ImageUrls.VILLA),
        electronicDeedNo = "3109482",
        inspectorName = "معهد تقييم الهندسي للرقابة العقارية",
        inspectorRating = 4.9,
        inspection = InspectionReport(
            score = 96,
            items = listOf(
                InspectionItem("السلامة الإنشائية", "اجتياز كامل 100%"),
                InspectionItem("الصك الإلكتروني", "موثق وناجز مباشر"),
                InspectionItem("براءة الذمة والرهن", "خالٍ من أي التزامات"),
                InspectionItem("الأنظمة الذكية", "نظام KNX معتمد"),
            ),
            pdfSizeMb = 8.4,
        ),
        specs = listOf(
            AssetSpec("المساحة الإجمالية", "450 م²", SpecKind.AREA),
            AssetSpec("الواجهة والشارع", "شمالية (شارع 20م)", SpecKind.FACADE),
            AssetSpec("الأجنحة والغرف", "5 أجنحة ماستر", SpecKind.ROOMS),
            AssetSpec("المرافق الخاصة", "مسبح + مصعد", SpecKind.FACILITIES),
        ),
        energyTitle = "العزل الحراري وترشيد الطاقة",
        energySubtitle = "شهادة كفاءة استهلاك معتمدة (فئة A)",
        startingPrice = 3_200_000,
        minIncrement = 20_000,
        depositAmount = 100_000,
        startsAtMillis = now + 18 * HOUR + 42 * MIN + 10_000,
        startsAtLabel = TimeFormatter.formatSchedule(now + 18 * HOUR + 42 * MIN + 10_000),
    )

}
