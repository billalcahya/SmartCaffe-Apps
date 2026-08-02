package com.smartcaffe.smartcaffe.feature.inventory.data.dto

import com.google.gson.annotations.SerializedName

data class UpdateStockRequestDto(
    @SerializedName("quantity")
    val quantity: Int,  // Jumlah stok baru

    @SerializedName("note")
    val note: String? = null
)

data class AdjustStockRequestDto(
    @SerializedName("adjustment")
    val adjustment: Int,  // +10 atau -5

    @SerializedName("reason")
    val reason: String,  // "Penerimaan barang", "Penjualan", "Damage", dll

    @SerializedName("note")
    val note: String? = null
)