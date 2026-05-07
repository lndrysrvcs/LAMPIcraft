package es.laundryservic.lampicraft.block

import es.laundryservic.lampicraft.enums.PlayerHandlingMode
import es.laundryservic.lampicraft.enums.SyncDirection
import es.laundryservic.lampicraft.model.LampiColor
import es.laundryservic.lampicraft.model.LampiControlBlockConfigModel
import es.laundryservic.lampicraft.model.LampiState
import es.laundryservic.lampicraft.network.LampiSyncRegistry
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.HolderLookup
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.protocol.Packet
import net.minecraft.network.protocol.game.ClientGamePacketListener
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.storage.ValueInput
import net.minecraft.world.level.storage.ValueOutput

class LampiBlockEntity(pos: BlockPos, state: BlockState) :
    BlockEntity(ModBlockEntities.LAMPI_CONTROL_BLOCK_ENTITY, pos, state) {

    var isOn: Boolean = false
    var hue: Double = 0.0
    var saturation: Double = 0.0
    var brightness: Double = 0.0

    var config: LampiControlBlockConfigModel = LampiControlBlockConfigModel()

    fun getState(): LampiState {
        return LampiState(isOn, brightness, color = LampiColor(hue, saturation))
    }

    fun reportMinecraftChange() {
        LampiSyncRegistry.recordMinecraftChange(worldPosition, getState())
    }


    private fun redstoneToNormalized(signal: Int): Double =
        signal.coerceIn(0, 15) / 15.0

    private fun directionalPower(level: Level, pos: BlockPos, direction: Direction): Double {
        val relativePos = pos.relative(direction)
        val blockState = level.getBlockState(relativePos)

        val block = blockState.block
        val isRedstoneComponent = block == Blocks.REDSTONE_BLOCK ||
                block == Blocks.REDSTONE_WIRE ||
                block == Blocks.REPEATER ||
                block == Blocks.COMPARATOR ||
                block == Blocks.LEVER ||
                block == Blocks.REDSTONE_TORCH ||
                block == Blocks.REDSTONE_WALL_TORCH ||
                block == Blocks.DAYLIGHT_DETECTOR ||
                block == Blocks.OBSERVER ||
                block == Blocks.TRAPPED_CHEST ||
                block == Blocks.LECTERN ||
                block == Blocks.TARGET ||
                block == Blocks.SCULK_SENSOR ||
                block == Blocks.CALIBRATED_SCULK_SENSOR ||
                block == Blocks.JUKEBOX ||
                block == Blocks.DETECTOR_RAIL ||
                block == Blocks.STONE_PRESSURE_PLATE ||
                block == Blocks.POLISHED_BLACKSTONE_PRESSURE_PLATE ||
                block == Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE ||
                block == Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE ||
                block == Blocks.OAK_PRESSURE_PLATE ||
                block == Blocks.SPRUCE_PRESSURE_PLATE ||
                block == Blocks.BIRCH_PRESSURE_PLATE ||
                block == Blocks.JUNGLE_PRESSURE_PLATE ||
                block == Blocks.ACACIA_PRESSURE_PLATE ||
                block == Blocks.DARK_OAK_PRESSURE_PLATE ||
                block == Blocks.CRIMSON_PRESSURE_PLATE ||
                block == Blocks.WARPED_PRESSURE_PLATE ||
                block == Blocks.MANGROVE_PRESSURE_PLATE ||
                block == Blocks.BAMBOO_PRESSURE_PLATE ||
                block == Blocks.CHERRY_PRESSURE_PLATE ||
                block == Blocks.TRIPWIRE_HOOK ||
                block == Blocks.STONE_BUTTON ||
                block == Blocks.POLISHED_BLACKSTONE_BUTTON ||
                block == Blocks.OAK_BUTTON ||
                block == Blocks.SPRUCE_BUTTON ||
                block == Blocks.BIRCH_BUTTON ||
                block == Blocks.JUNGLE_BUTTON ||
                block == Blocks.ACACIA_BUTTON ||
                block == Blocks.DARK_OAK_BUTTON ||
                block == Blocks.CRIMSON_BUTTON ||
                block == Blocks.WARPED_BUTTON ||
                block == Blocks.MANGROVE_BUTTON ||
                block == Blocks.BAMBOO_BUTTON ||
                block == Blocks.CHERRY_BUTTON

        if (blockState.isAir) {
            return 1.0
        }

        if (!isRedstoneComponent) {
            return 1.0
        }

        val signal = level.getSignal(relativePos, direction)

        return redstoneToNormalized(
            signal
        )
    }

    fun getRedstoneSignal(direction: Direction): Int {
        if (config.inputOutput != SyncDirection.LAMPI_TO_MINECRAFT) return 0

        return when (direction) {
            Direction.NORTH -> (hue * 15).toInt().coerceIn(0, 15)
            Direction.EAST -> (saturation * 15).toInt().coerceIn(0, 15)
            Direction.SOUTH -> (brightness * 15).toInt().coerceIn(0, 15)
            Direction.WEST -> if (isOn) 15 else 0
            else -> 0
        }
    }

    fun updateFromRedstone(level: Level, pos: BlockPos) {
        if (config.inputOutput != SyncDirection.MINECRAFT_TO_LAMPI) return

        val northHuePower = directionalPower(level, pos, Direction.NORTH)
        val eastSatPower = directionalPower(level, pos, Direction.EAST)
        val southBrightPower = directionalPower(level, pos, Direction.SOUTH)
        val westOnPowered = directionalPower(level, pos, Direction.WEST) > 0.001

        val changed =
            isOn != westOnPowered ||
                    hue != northHuePower ||
                    saturation != eastSatPower ||
                    brightness != southBrightPower

        isOn = westOnPowered
        hue = northHuePower
        saturation = eastSatPower
        brightness = southBrightPower

        if (changed) {
            setChanged()

            level.sendBlockUpdated(pos, blockState, blockState, 3)

            reportMinecraftChange()
        }
    }

    fun applyStateFromSync(state: LampiState) {
        val oldIsOn = isOn
        val oldHue = hue
        val oldSat = saturation
        val oldBright = brightness

        isOn = state.on
        hue = state.color.h
        saturation = state.color.s
        brightness = state.brightness

        val changed = oldIsOn != isOn || oldHue != hue || oldSat != saturation || oldBright != brightness

        if (changed) {
            setChanged()
            level?.sendBlockUpdated(worldPosition, blockState, blockState, 3)
            if (config.inputOutput == SyncDirection.LAMPI_TO_MINECRAFT) {
                level?.updateNeighborsAt(worldPosition, blockState.block)
            }
        }
    }

    override fun getUpdatePacket(): Packet<ClientGamePacketListener> {
        return ClientboundBlockEntityDataPacket.create(this)
    }

    override fun getUpdateTag(registries: HolderLookup.Provider): CompoundTag {
        return saveWithoutMetadata(registries)
    }

    override fun saveAdditional(output: ValueOutput) {
        super.saveAdditional(output)

        output.putBoolean("is_on", isOn)
        output.putDouble("hue", hue)
        output.putDouble("saturation", saturation)
        output.putDouble("brightness", brightness)

        output.putInt("config_range", config.effectiveRange)
        output.putString("config_direction", config.inputOutput.name)
        output.putString("config_player_mode", config.playerHandlingMode.name)
    }

    override fun loadAdditional(input: ValueInput) {
        super.loadAdditional(input)

        isOn = input.getBooleanOr("is_on", isOn)
        hue = input.getDoubleOr("hue", hue)
        saturation = input.getDoubleOr("saturation", saturation)
        brightness = input.getDoubleOr("brightness", brightness)

        val range = input.getIntOr("config_range", 10)
        val directionName = input.getStringOr("config_direction", SyncDirection.LAMPI_TO_MINECRAFT.name)
        val playerModeName = input.getStringOr("config_player_mode", PlayerHandlingMode.FIRST.name)

        config = LampiControlBlockConfigModel(
            effectiveRange = range,
            inputOutput = SyncDirection.valueOf(directionName),
            playerHandlingMode = PlayerHandlingMode.valueOf(playerModeName)
        )
        LampiSyncRegistry.setMode(worldPosition, config.inputOutput)
        LampiSyncRegistry.setRange(worldPosition, config.effectiveRange)
    }
}