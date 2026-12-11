package com.safqah.app.domain.model

enum class SpecKind { AREA, FACADE, ROOMS, FACILITIES }

data class AssetSpec(val label: String, val value: String, val kind: SpecKind)
