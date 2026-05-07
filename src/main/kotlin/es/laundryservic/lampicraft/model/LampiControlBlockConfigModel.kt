package es.laundryservic.lampicraft.model

import es.laundryservic.lampicraft.enums.PlayerHandlingMode
import es.laundryservic.lampicraft.enums.SyncDirection

@JvmRecord
data class LampiControlBlockConfigModel(
    val effectiveRange: Int = 10,
    val inputOutput: SyncDirection = SyncDirection.LAMPI_TO_MINECRAFT,
    val playerHandlingMode: PlayerHandlingMode = PlayerHandlingMode.FIRST,
)
