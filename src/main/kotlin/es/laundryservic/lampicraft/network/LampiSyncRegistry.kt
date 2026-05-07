package es.laundryservic.lampicraft.network

import es.laundryservic.lampicraft.enums.SyncDirection
import es.laundryservic.lampicraft.model.LampiState
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerPlayer
import java.util.concurrent.ConcurrentHashMap

object LampiSyncRegistry {
    private val states = ConcurrentHashMap<BlockPos, LampiSyncState>()

    fun getOrCreate(blockPos: BlockPos): LampiSyncState {
        return states.computeIfAbsent(blockPos) {
            LampiSyncState(
                blockPos = blockPos,
            )
        }
    }

    fun remove(blockPos: BlockPos) {
        states.remove(blockPos)
    }

    fun setMode(blockPos: BlockPos, mode: SyncDirection) {
        getOrCreate(blockPos).direction = mode
    }

    fun setRange(blockPos: BlockPos, range: Int) {
        getOrCreate(blockPos).range = range
    }

    fun recordMinecraftChange(blockPos: BlockPos, newState: LampiState) {
        val syncState = getOrCreate(blockPos)
        if (syncState.direction != SyncDirection.MINECRAFT_TO_LAMPI) return

        syncState.state = newState
        syncState.pending = newState
    }

    fun recordClientChange(blockPos: BlockPos, newState: LampiState) {
        val syncState = getOrCreate(blockPos)
        if (syncState.direction != SyncDirection.LAMPI_TO_MINECRAFT) return

        syncState.state = newState
        syncState.pending = newState
    }


    fun drainPending(): List<Pair<BlockPos, LampiState>> {
        val updates = mutableListOf<Pair<BlockPos, LampiState>>()

        for ((pos, syncState) in states) {
            val pendingState = syncState.pending ?: continue
            updates += pos to pendingState
            syncState.pending = null
        }

        return updates
    }

    fun nearby(player: ServerPlayer): List<LampiSyncState> {
        val playerPos = player.position()

        return states.values.filter { syncState ->
            val rangeSq = syncState.range.toDouble() * syncState.range.toDouble()
            val blockPos = syncState.blockPos

            val dx = blockPos.x - playerPos.x
            val dy = blockPos.y - playerPos.y
            val dz = blockPos.z - playerPos.z

            (dx * dx + dy * dy + dz * dz) <= rangeSq
        }
    }

    fun snapshot(blockPos: BlockPos): LampiSyncState?{
        return states[blockPos]
    }
}