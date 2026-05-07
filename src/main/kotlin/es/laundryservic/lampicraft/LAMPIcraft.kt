package es.laundryservic.lampicraft

import es.laundryservic.lampicraft.block.LampiBlockEntity
import es.laundryservic.lampicraft.block.LampicraftBlocks
import es.laundryservic.lampicraft.block.ModBlockEntities
import es.laundryservic.lampicraft.config.LampiCraftConfig
import es.laundryservic.lampicraft.model.LampiState
import es.laundryservic.lampicraft.network.*
import io.wispforest.owo.network.OwoNetChannel
import net.fabricmc.api.ModInitializer
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents
import net.minecraft.core.BlockPos
import net.minecraft.resources.Identifier
import org.slf4j.LoggerFactory

object LAMPIcraft : ModInitializer {
    val logger = LoggerFactory.getLogger("lampicraft")
	public const val MOD_ID = "lampicraft"
	val config: LampiCraftConfig = LampiCraftConfig.createAndLoad()

	val LAMPI_CHANNEL: OwoNetChannel = OwoNetChannel.create(Identifier.fromNamespaceAndPath(MOD_ID, "lampi_channel"))



	override fun onInitialize() {
		logger.info("initializing LAMPIcraft")
		LampicraftBlocks.initialize()
		ModBlockEntities.initialize()
		LAMPI_CHANNEL.registerClientboundDeferred(S2COpenLampiConfigPacket::class.java as Class<Record>?)
		LAMPI_CHANNEL.registerClientboundDeferred(S2CLampiStateOutput::class.java as Class<Record>)
		LAMPI_CHANNEL.registerServerbound(C2SLampiStateUpdate::class.java, { message, access ->
			val player = access.player()
			val nearbyStates = LampiSyncRegistry.nearby(player)
			
			for (syncState in nearbyStates) {
				LampiSyncRegistry.recordClientChange(syncState.blockPos,
					LampiState(message.on, message.brightness, message.color)
				)
			}
		})
		
		LAMPI_CHANNEL.registerServerbound(C2SLampiBlockConfigUpdate::class.java, { message, access ->
			val level = access.player().level()
			val blockEntity = level.getBlockEntity(message.pos) as? LampiBlockEntity ?: return@registerServerbound
			blockEntity.config = message.config
			LampiSyncRegistry.setMode(message.pos, message.config.inputOutput)
			LampiSyncRegistry.setRange(message.pos, message.config.effectiveRange)
			blockEntity.setChanged()
			level.sendBlockUpdated(message.pos, blockEntity.blockState, blockEntity.blockState, 3)
		})

		fun broadcastLampiState(state: LampiState, pos: BlockPos, server: net.minecraft.server.MinecraftServer) {
			val packet = S2CLampiStateOutput(state, pos)

			for (player in server.playerList.players) {
				LAMPI_CHANNEL.serverHandle(player).send(packet)
			}
		}


		ServerTickEvents.END_SERVER_TICK.register { server ->
			for (level in server.allLevels) {
				val updates = LampiSyncRegistry.drainPending()

				for ((pos, state) in updates) {
					val be = level.getBlockEntity(pos) as? LampiBlockEntity ?: continue
					be.applyStateFromSync(state)
					broadcastLampiState(state, pos, server)
				}
			}
		}
	}
}