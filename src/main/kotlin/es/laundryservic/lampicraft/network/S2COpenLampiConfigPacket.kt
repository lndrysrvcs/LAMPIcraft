package es.laundryservic.lampicraft.network

import es.laundryservic.lampicraft.model.LampiControlBlockConfigModel
import net.minecraft.core.BlockPos
import net.minecraft.world.phys.BlockHitResult

@JvmRecord
data class S2COpenLampiConfigPacket(
    val pos: BlockPos,
    val config: LampiControlBlockConfigModel,
    val hitResult: BlockHitResult
)