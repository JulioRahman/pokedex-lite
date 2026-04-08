package com.juliorahman.pokedex.core.data.network.dto

import com.google.gson.annotations.SerializedName

data class AbilitySlotResponse(
    val ability: NamedResourceResponse,
    @SerializedName("is_hidden")
    val isHidden: Boolean,
    val slot: Int,
)
