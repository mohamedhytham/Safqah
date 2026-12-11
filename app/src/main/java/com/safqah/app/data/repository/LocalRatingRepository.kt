package com.safqah.app.data.repository

import android.content.SharedPreferences
import com.safqah.app.domain.model.Rating
import com.safqah.app.domain.model.RatingRole
import com.safqah.app.domain.repository.RatingRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** يحفظ تقييماتي على الجهاز. عند ربط API: POST /ratings. */
class LocalRatingRepository(private val prefs: SharedPreferences) : RatingRepository {

    private val ratings = MutableStateFlow(load())

    override fun observeMyRatings(): Flow<Map<String, Rating>> = ratings.asStateFlow()

    override suspend fun submit(rating: Rating): Result<Unit> {
        delay(300)
        if (rating.stars !in 1..5) return Result.failure(IllegalArgumentException("اختر عدد النجوم"))
        ratings.update { it + (rating.key to rating) }
        save()
        return Result.success(Unit)
    }

    private fun clean(text: String) = text.replace("|", " ").replace("\n", " ").replace(",", "،").trim()

    private fun save() {
        val text = ratings.value.values.joinToString("\n") {
            listOf(it.auctionId, it.role.name, it.stars, it.tags.joinToString(",") { t -> clean(t) }, clean(it.comment), it.timeMillis)
                .joinToString("|")
        }
        prefs.edit().putString(KEY, text).apply()
    }

    private fun load(): Map<String, Rating> {
        val text = prefs.getString(KEY, "").orEmpty()
        if (text.isBlank()) return emptyMap()
        return text.lines().mapNotNull { line ->
            val p = line.split("|")
            if (p.size < 6) return@mapNotNull null
            val role = runCatching { RatingRole.valueOf(p[1]) }.getOrNull() ?: return@mapNotNull null
            Rating(
                auctionId = p[0], role = role, stars = p[2].toIntOrNull() ?: return@mapNotNull null,
                tags = p[3].split(",").filter { it.isNotBlank() }, comment = p[4], timeMillis = p[5].toLongOrNull() ?: 0L,
            )
        }.associateBy { it.key }
    }

    private companion object { const val KEY = "ratings_v1" }
}
