package es.laundryservic.lampicraft.block

import es.laundryservic.lampicraft.LAMPIcraft
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents
import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.CreativeModeTabs
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.SoundType
import net.minecraft.world.level.block.state.BlockBehaviour


object LampicraftBlocks {

    val LAMPI_CONTROL_BLOCK: Block = register(
        "lampi_control_block",
        ::LampiBlock,
        BlockBehaviour.Properties.of().sound(SoundType.LANTERN).strength(0.5f, 0.5f).isRedstoneConductor { _, _, _ -> false}
    )

    fun register(
        name: String,
        blockFactory: (BlockBehaviour.Properties) -> Block,
        settings: BlockBehaviour.Properties,
        shouldRegisterItem: Boolean = true
    ): Block {

        val blockKey = keyOfBlock(name)
        val block = blockFactory(settings.setId(blockKey))

        if (shouldRegisterItem) {
            val itemKey = keyOfItem(name)
            val blockItem = BlockItem(block, Item.Properties().setId(itemKey).useBlockDescriptionPrefix())
            Registry.register(BuiltInRegistries.ITEM, itemKey, blockItem)
        }

        return Registry.register(BuiltInRegistries.BLOCK, blockKey, block)
    }

    private fun keyOfBlock(name: String): ResourceKey<Block> {
        return ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(LAMPIcraft.MOD_ID, name))
    }

    private fun keyOfItem(name: String): ResourceKey<Item> {
        return ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(LAMPIcraft.MOD_ID, name))
    }

    fun initialize() {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS)
            .register { itemGroup -> itemGroup.accept(LAMPI_CONTROL_BLOCK.asItem()) }
    }
}

