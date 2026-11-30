package com.mpholo.project.grocery.android.data.model

/** A shared cheap-product tip in the broadcast feed. */
data class Recommendation(
    val id: Int,
    val productName: String,
    val price: Double,
    val store: String?,
    val note: String?,
    val sharedBy: String?,
    val createdDate: String?
)

/** POST /api/recommendations */
data class ShareRequest(
    val productName: String,
    val price: Double,
    val store: String?,
    val note: String?
)

/** GET /api/recommendations/preferences */
data class RecPreferences(val receiveRecommendations: Boolean)
