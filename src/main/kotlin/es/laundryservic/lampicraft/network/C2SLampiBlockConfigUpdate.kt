package es.laundryservic.lampicraft.network

import es.laundryservic.lampicraft.model.LampiControlBlockConfigModel
import net.minecraft.core.BlockPos

@JvmRecord
data class C2SLampiBlockConfigUpdate (
    val pos: BlockPos,
    val config: LampiControlBlockConfigModel
)