package com.safqah.app.feature.category

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Watch
import androidx.compose.ui.graphics.vector.ImageVector
import com.safqah.app.domain.model.AuctionCategory

/** أيقونة كل قسم. غيّرها من هنا. */
fun AuctionCategory.icon(): ImageVector = when (this) {
    AuctionCategory.ALL -> Icons.Filled.Gavel
    AuctionCategory.CARS -> Icons.Filled.DirectionsCar
    AuctionCategory.REAL_ESTATE -> Icons.Filled.Home
    AuctionCategory.WATCHES -> Icons.Filled.Watch
    AuctionCategory.JEWELRY -> Icons.Filled.Star
}
