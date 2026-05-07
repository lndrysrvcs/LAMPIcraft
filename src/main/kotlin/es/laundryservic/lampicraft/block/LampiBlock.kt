package es.laundryservic.lampicraft.block

import com.mojang.serialization.MapCodec
import es.laundryservic.lampicraft.LAMPIcraft
import es.laundryservic.lampicraft.network.S2COpenLampiConfigPacket
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.block.BaseEntityBlock
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.RenderShape
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.BooleanProperty
import net.minecraft.world.level.redstone.Orientation
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape
import org.jetbrains.annotations.Nullable

class LampiBlock(settings: Properties) : BaseEntityBlock(settings) {

    companion object {
        val isActivated: BooleanProperty = BooleanProperty.create("activated")

        private val SHAPE: VoxelShape = Shapes.or(
            box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0),
            box(2.5, 1.0, 3.0, 13.5, 28.75, 12.5)
        )
    }

    init {
        registerDefaultState(stateDefinition.any().setValue(isActivated, false))
    }

    override fun codec(): MapCodec<out BaseEntityBlock> {
        return simpleCodec(::LampiBlock)
    }

    override fun getRenderShape(state: BlockState): RenderShape {
        return RenderShape.MODEL
    }

    override fun getShape(state: BlockState, level: BlockGetter, pos: BlockPos, context: CollisionContext): VoxelShape {
        return SHAPE
    }

    @Nullable
    override fun newBlockEntity(worldPosition: BlockPos, blockState: BlockState): BlockEntity {
        return LampiBlockEntity(worldPosition, blockState)
    }


    override fun neighborChanged(
        state: BlockState,
        level: Level,
        pos: BlockPos,
        block: Block,
        orientation: Orientation?,
        isMoving: Boolean
    ) {
        super.neighborChanged(state, level, pos, block, orientation, isMoving)

        if (!level.isClientSide) {
            (level.getBlockEntity(pos) as? LampiBlockEntity)?.updateFromRedstone(level, pos)
        }
    }

    override fun setPlacedBy(
        level: Level,
        pos: BlockPos,
        state: BlockState,
        placer: LivingEntity?,
        itemStack: ItemStack
    ) {
        super.setPlacedBy(level, pos, state, placer, itemStack)

        if (!level.isClientSide) {
            val be = level.getBlockEntity(pos) as? LampiBlockEntity
            be?.updateFromRedstone(level, pos)
            be?.let {
                es.laundryservic.lampicraft.network.LampiSyncRegistry.setMode(pos, it.config.inputOutput)
                es.laundryservic.lampicraft.network.LampiSyncRegistry.setRange(pos, it.config.effectiveRange)
            }
        }
    }

    override fun useWithoutItem(
        state: BlockState,
        level: Level,
        pos: BlockPos,
        player: Player,
        hitResult: BlockHitResult
    ): InteractionResult {
        if (!level.isClientSide) {
            val be = level.getBlockEntity(pos) as? LampiBlockEntity ?: return InteractionResult.FAIL
            LAMPIcraft.LAMPI_CHANNEL.serverHandle(player).send(
                S2COpenLampiConfigPacket(
                    pos,
                    be.config,
                    hitResult
                ) as Record
            )
        }
        return InteractionResult.SUCCESS
    }


    override fun destroy(level: LevelAccessor, pos: BlockPos, state: BlockState) {
        es.laundryservic.lampicraft.network.LampiSyncRegistry.remove(pos)
        super.destroy(level, pos, state)
    }

    override fun isSignalSource(state: BlockState): Boolean {
        return true
    }

    override fun getSignal(state: BlockState, level: BlockGetter, pos: BlockPos, direction: Direction): Int {
        val be = level.getBlockEntity(pos) as? LampiBlockEntity ?: return 0
        return be.getRedstoneSignal(direction.opposite)
    }

    override fun getDirectSignal(state: BlockState, level: BlockGetter, pos: BlockPos, direction: Direction): Int {
        return getSignal(state, level, pos, direction)
    }

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block, BlockState>) {
        builder.add(isActivated)
    }
}