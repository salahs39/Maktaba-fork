package com.ElOuedUniv.maktaba.data.model

// TODO: Complete the Category data class implementation
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Category(
    val id: String,
    val name: String,
    val description: String,
    @SerialName("icon_res")
    val iconRes: Int
)