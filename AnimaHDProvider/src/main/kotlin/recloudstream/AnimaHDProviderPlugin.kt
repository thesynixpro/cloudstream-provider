package recloudstream

import com.lagradost.cloudstream3.plugins.BasePlugin
import com.lagradost.cloudstream3.plugins.CloudstreamPlugin

@CloudstreamPlugin
class AnimaHDProviderPlugin : BasePlugin() {
    override fun load() {
        registerMainAPI(AnimaHDProvider())
    }
}
