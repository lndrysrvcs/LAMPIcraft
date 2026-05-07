package es.laundryservic.lampicraft.model

import kotlinx.serialization.Serializable

@Serializable
data class LampiSetConfigMqttMessage(
    val color: LampiColor,
    val brightness: Double,
    val on: Boolean,
    val client: String,
)
@Serializable
data class LampiColor(
    val h: Double,
    val s: Double,
)