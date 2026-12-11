package com.safqah.app.feature.assetdetails

import com.safqah.app.core.common.AppError
import com.safqah.app.domain.model.Asset

data class AssetDetailsUiState(
    val asset: Asset? = null,
    val bookmarked: Boolean = false,
    val isLoading: Boolean = true,
    val error: AppError? = null,
)
