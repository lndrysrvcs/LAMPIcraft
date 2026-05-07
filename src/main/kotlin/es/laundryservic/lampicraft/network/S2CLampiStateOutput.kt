package es.laundryservic.lampicraft.network

import es.laundryservic.lampicraft.model.LampiState
import net.minecraft.core.BlockPos

@JvmRecord
data class S2CLampiStateOutput(
    val state: LampiState,
    val blockPos: BlockPos
)
