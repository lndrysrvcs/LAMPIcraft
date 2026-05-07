package es.laundryservic.lampicraft.network

import es.laundryservic.lampicraft.model.LampiColor

@JvmRecord
data class C2SLampiStateUpdate(
    val color: LampiColor,
    val brightness: Double,
    val on: Boolean
)
