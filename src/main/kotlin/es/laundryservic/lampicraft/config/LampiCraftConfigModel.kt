package es.laundryservic.lampicraft.config

import io.wispforest.owo.config.annotation.Config
import io.wispforest.owo.config.annotation.Modmenu

@Modmenu(modId = "lampicraft")
@Config(name = "lampicraft", wrapperName = "LampiCraftConfig")
class LampiCraftConfigModel {
    @JvmField
    var enable: Boolean = true

    @JvmField
    var my_device_id: String = "b827eb8c5d37"

    @JvmField
    var username: String? = "admin"

    @JvmField
    var password: String? = "iot12345"

    @JvmField
    var mqtt_url: String = "tcp://lampi.laundryservic.es:50001"
}