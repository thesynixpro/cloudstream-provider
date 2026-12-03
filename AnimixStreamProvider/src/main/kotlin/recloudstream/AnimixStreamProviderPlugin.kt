package recloudstream

import com.lagradost.cloudstream3.plugins.BasePlugin
import com.lagradost.cloudstream3.plugins.CloudstreamPlugin

@CloudstreamPlugin
class AnimixStreamProviderPlugin : BasePlugin() {
    override fun load() {
        registerMainAPI(AnimixStreamProvider())
    }
}
