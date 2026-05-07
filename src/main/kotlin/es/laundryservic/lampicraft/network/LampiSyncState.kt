package es.laundryservic.lampicraft.network

import es.laundryservic.lampicraft.enums.SyncDirection
import es.laundryservic.lampicraft.model.LampiState
import net.minecraft.core.BlockPos

data class LampiSyncState(
    val blockPos : BlockPos,
    var direction : SyncDirection = SyncDirection.MINECRAFT_TO_LAMPI,
    var range: Int = 10,
    var state: LampiState? = null,
    var pending: LampiState? = null
)

