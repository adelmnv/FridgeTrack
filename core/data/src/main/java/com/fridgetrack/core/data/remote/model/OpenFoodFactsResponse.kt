package com.fridgetrack.core.data.remote.model

import com.google.gson.annotations.SerializedName

data class OpenFoodFactsResponse(
    // API v3 returns "success" or "failure" as a string, not 0/1
    val status: String?,
    val result: OpenFoodFactsResult?,
    val product: RemoteProduct?
)

data class OpenFoodFactsResult(
    val id: String?  // "product_found" or "product_not_found"
)

data class RemoteProduct(
    @SerializedName("product_name")
    val productName: String?,

    // Fallback to Russian name if English is empty
    @SerializedName("product_name_ru")
    val productNameRu: String?,

    @SerializedName("product_name_en")
    val productNameEn: String?,

    @SerializedName("image_front_url")
    val imageFrontUrl: String?,

    @SerializedName("categories_tags")
    val categoryTags: List<String>?,

    val brands: String?,
    val code: String?
)