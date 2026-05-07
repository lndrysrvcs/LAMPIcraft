package es.laundryservic.lampicraft.ui


import es.laundryservic.lampicraft.LAMPIcraft.LAMPI_CHANNEL
import es.laundryservic.lampicraft.enums.SyncDirection
import es.laundryservic.lampicraft.model.LampiControlBlockConfigModel
import es.laundryservic.lampicraft.network.C2SLampiBlockConfigUpdate
import io.wispforest.owo.ui.base.BaseUIModelScreen
import io.wispforest.owo.ui.component.ButtonComponent
import io.wispforest.owo.ui.component.DiscreteSliderComponent
import io.wispforest.owo.ui.container.FlowLayout
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier

class LampiConfigScreen(val pos: net.minecraft.core.BlockPos, val model: LampiControlBlockConfigModel) : BaseUIModelScreen<FlowLayout>(
    FlowLayout::class.java,
    DataSource.asset(Identifier.fromNamespaceAndPath("lampicraft", "lampi_block_config_model"))
) {
    private var effectiveRange: Int = model.effectiveRange
    private var inputOutput: SyncDirection = model.inputOutput
    private var playerHandlingMode: es.laundryservic.lampicraft.enums.PlayerHandlingMode = model.playerHandlingMode

    override fun build(rootComponent: FlowLayout) {
        val slider = rootComponent.childById(DiscreteSliderComponent::class.java, "effectiveRangeSlider")
        slider?.value(effectiveRange.toDouble())
        slider?.onChanged()?.subscribe { value ->
            effectiveRange = value.toInt()
        }

        val modeButton = rootComponent.childById(ButtonComponent::class.java, "Mode")
        modeButton?.setMessage(getModeTranslation(inputOutput))
        modeButton?.onPress { button: ButtonComponent ->
            inputOutput = if (inputOutput == SyncDirection.LAMPI_TO_MINECRAFT) {
                SyncDirection.MINECRAFT_TO_LAMPI
            } else {
                SyncDirection.LAMPI_TO_MINECRAFT
            }
            button.setMessage(getModeTranslation(inputOutput))
        }

        rootComponent.childById(ButtonComponent::class.java, "Save")?.onPress { button: ButtonComponent ->
            val updatedModel = LampiControlBlockConfigModel(effectiveRange, inputOutput, playerHandlingMode)
            LAMPI_CHANNEL.clientHandle().send(C2SLampiBlockConfigUpdate(pos, updatedModel))

            this.onClose()
        }

        rootComponent.childById(ButtonComponent::class.java, "Cancel")?.onPress { button: ButtonComponent ->
            this.onClose()
        }
    }

    private fun getModeTranslation(direction: SyncDirection): Component {
        val key = when (direction) {
            SyncDirection.LAMPI_TO_MINECRAFT -> "text.lampicraft.config.mode.lampi_to_minecraft"
            SyncDirection.MINECRAFT_TO_LAMPI -> "text.lampicraft.config.mode.minecraft_to_lampi"
        }
        return Component.translatable(key)
    }

}