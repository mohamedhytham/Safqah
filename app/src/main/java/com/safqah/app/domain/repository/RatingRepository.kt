package com.safqah.app.domain.repository

import com.safqah.app.domain.model.Rating
import kotlinx.coroutines.flow.Flow

interface RatingRepository {
    /** كل تقييماتي مفهرسة بـ Rating.key. */
    fun observeMyRatings(): Flow<Map<String, Rating>>
    suspend fun submit(rating: Rating): Result<Unit>
}
