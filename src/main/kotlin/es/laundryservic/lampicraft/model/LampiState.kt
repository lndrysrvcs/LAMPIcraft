package es.laundryservic.lampicraft.model

data class LampiState(
    val on: Boolean,
    val brightness: Double,
    val color: LampiColor,
)