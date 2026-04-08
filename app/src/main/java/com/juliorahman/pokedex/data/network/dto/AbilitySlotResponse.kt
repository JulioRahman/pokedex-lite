package com.juliorahman.pokedex.data.network.dto

import com.google.gson.annotations.SerializedName

data class AbilitySlotResponse(
    val ability: NamedResourceResponse,
    @SerializedName("is_hidden")
    val isHidden: Boolean,
    val slot: Int,
)
