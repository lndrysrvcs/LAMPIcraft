package es.laundryservic.lampicraft.model

@JvmRecord
data class LampiControlBlockStateModel(
    val config: LampiControlBlockConfigModel,
    val on: Boolean,
    val brightness: Double,
    val color: LampiColor,
)
