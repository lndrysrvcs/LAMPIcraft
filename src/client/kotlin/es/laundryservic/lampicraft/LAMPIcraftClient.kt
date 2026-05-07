package es.laundryservic.lampicraft

import es.laundryservic.lampicraft.LAMPIcraft.LAMPI_CHANNEL
import es.laundryservic.lampicraft.LAMPIcraft.config
import es.laundryservic.lampicraft.block.LampiBlockEntity
import es.laundryservic.lampicraft.block.LampicraftBlocks
import es.laundryservic.lampicraft.model.LampiSetConfigMqttMessage
import es.laundryservic.lampicraft.network.C2SLampiStateUpdate
import es.laundryservic.lampicraft.network.S2CLampiStateOutput
import es.laundryservic.lampicraft.network.S2COpenLampiConfigPacket
import es.laundryservic.lampicraft.ui.LampiConfigScreen
import kotlinx.serialization.json.Json
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry
import net.minecraft.client.Minecraft
import net.minecraft.client.color.block.BlockTintSource
import net.minecraft.client.color.block.BlockTintSources
import net.minecraft.client.renderer.block.BlockAndTintGetter
import net.minecraft.core.BlockPos
import net.minecraft.world.level.block.state.BlockState
import org.eclipse.paho.client.mqttv3.MqttClient
import org.eclipse.paho.client.mqttv3.MqttConnectOptions
import org.eclipse.paho.client.mqttv3.MqttException
import org.eclipse.paho.client.mqttv3.MqttMessage
import java.util.*
import java.awt.Color as JColor


object LAMPIcraftClient : ClientModInitializer {
    override fun onInitializeClient() {
        val clientId = "lampicraft-${UUID.randomUUID()}"
        val MQTT: MqttClient = MqttClient(config.mqtt_url, clientId)
        try {
            val mqttOptions = MqttConnectOptions()
            mqttOptions.isAutomaticReconnect = true
            mqttOptions.isCleanSession = true
            if (!config.username.isNullOrBlank() && !config.password.isNullOrBlank()) {
                mqttOptions.userName = config.username
                mqttOptions.password = config.password!!.toCharArray()
            }
            MQTT.connect(mqttOptions)
        } catch (e: MqttException) {
            println("Failed to connect to MQTT broker: ${e.message}")
        }


        // This entrypoint is suitable for setting up client-specific logic, such as rendering.

        LAMPI_CHANNEL.registerClientbound(S2COpenLampiConfigPacket::class.java as Class<Record>, { message, access ->
            val client = Minecraft.getInstance()
            message as S2COpenLampiConfigPacket
            client.setScreen(LampiConfigScreen(message.pos, message.config))
        })

        LAMPI_CHANNEL.registerClientbound(S2CLampiStateOutput::class.java, { message, access ->
            if (!MQTT.isConnected) return@registerClientbound

            val client = Minecraft.getInstance()
            val world = client.level ?: return@registerClientbound
            val be = world.getBlockEntity(message.blockPos) as? LampiBlockEntity ?: return@registerClientbound

            if (be.config.inputOutput != es.laundryservic.lampicraft.enums.SyncDirection.MINECRAFT_TO_LAMPI) return@registerClientbound

            if (MQTT.isConnected) {
                try {
                    val mqttMessage = LampiSetConfigMqttMessage(
                        message.state.color,
                        message.state.brightness,
                        message.state.on,
                        client.player?.name?.string ?: "mc-unknown"
                    )

                    MQTT.publish(
                        "devices/${config.my_device_id}/lamp/set_lock",
                        MqttMessage((client.player?.name?.string ?: "mc-unknown").toByteArray())
                    )

                    MQTT.publish(
                        "devices/${config.my_device_id}/lamp/set_config",
                        MqttMessage(Json.encodeToString(mqttMessage).toByteArray())
                    )
                } catch (e: MqttException) {
                    println("Failed to publish MQTT config update: ${e.message}")
                    e.printStackTrace()
                } catch (e: Exception) {
                    println("Unexpected error while publishing MQTT config update: ${e.message}")
                    e.printStackTrace()
                }
            } else {
                println("MQTT not connected, cannot publish config update")
            }
        })

        MQTT.subscribe("devices/${config.my_device_id}/lamp/changed") { topic, message ->
            try {
                if (Minecraft.getInstance().player?.blockPosition() == null) return@subscribe

                val lampiMessage = Json.decodeFromString<LampiSetConfigMqttMessage>(message.toString())

                val update = C2SLampiStateUpdate(
                    lampiMessage.color,
                    lampiMessage.brightness,
                    lampiMessage.on
                )

                LAMPI_CHANNEL.clientHandle().send(update)
            } catch (e: Exception) {
                println("Failed to handle MQTT Lampi update: ${e.message}")
                e.printStackTrace()
            }
        }


        val lampiTintSource = object : BlockTintSource {
            override fun color(state: BlockState): Int {
                return -0x2547 // Color code in hex format
            }

            override fun colorInWorld(state: BlockState, level: BlockAndTintGetter, pos: BlockPos): Int {
                val be = level.getBlockEntity(pos) as? LampiBlockEntity ?: return -0x2547

                if (!be.isOn) return 0x333333

                return JColor.HSBtoRGB(be.hue.toFloat(), be.saturation.toFloat(), be.brightness.toFloat())
            }
        }

        BlockColorRegistry.register(
            listOf(BlockTintSources.constant(1), lampiTintSource),
            LampicraftBlocks.LAMPI_CONTROL_BLOCK
        )

//		Render
//
//		BuiltinItemRendererRegistry.INSTANCE.register(
//			LampicraftBlocks.LAMPI_CONTROL_BLOCK,
//			{ stack, mode, matrices, vertexConsumers, light, overlay ->
//				// This is where you call your existing BlockEntityRenderer logic
//				// Usually, you create a dummy instance of your BlockEntity to render
//				val dummy: YourBlockEntity = YourBlockEntity(BlockPos.ORIGIN, ModBlocks.YOUR_BLOCK.getDefaultState())
//				MinecraftClient.getInstance().getBlockEntityRenderDispatcher()
//					.renderEntity(dummy, matrices, vertexConsumers, light, overlay)
//			})
    }
}