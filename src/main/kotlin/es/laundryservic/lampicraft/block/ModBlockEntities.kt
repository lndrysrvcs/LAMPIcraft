package es.laundryservic.lampicraft.block

import es.laundryservic.lampicraft.LAMPIcraft
import net.fabricmc.fabric.api.`object`.builder.v1.block.entity.FabricBlockEntityTypeBuilder
import net.fabricmc.fabric.api.`object`.builder.v1.block.entity.FabricBlockEntityTypeBuilder.Factory
import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.Identifier
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType

object ModBlockEntities {
    val LAMPI_CONTROL_BLOCK_ENTITY =
        register(::LampiBlockEntity, "lampi_control_block_entity", LampicraftBlocks.LAMPI_CONTROL_BLOCK)

    private fun <T : BlockEntity> register(
        blockEntity: Factory<T>,
        id: String,
        vararg blocks: Block
    ): BlockEntityType<T> {
        return Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE,
            Identifier.fromNamespaceAndPath(LAMPIcraft.MOD_ID, id),
            FabricBlockEntityTypeBuilder.create(blockEntity).addBlocks(*blocks).build()
        )
    }


    fun initialize() {

    }

}