package com.smartcaffe.smartcaffe.core.network

import com.google.gson.annotations.SerializedName

data class MetaDto(
    @SerializedName("page") val page: Int? = 1,
    @SerializedName("limit") val limit: Int? = 10,
    @SerializedName("total") val total: Int? = 0,
    @SerializedName("total_pages") val totalPages: Int? = 0
)

data class BaseResponse<T>(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: T? = null,
    @SerializedName("meta") val meta: MetaDto? = null
)