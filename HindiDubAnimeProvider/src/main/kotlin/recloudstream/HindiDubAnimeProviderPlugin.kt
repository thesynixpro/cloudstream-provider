package recloudstream

import com.lagradost.cloudstream3.plugins.BasePlugin
import com.lagradost.cloudstream3.plugins.CloudstreamPlugin

@CloudstreamPlugin
class HindiDubAnimeProviderPlugin : BasePlugin() {
    override fun load() {
        registerMainAPI(HindiDubAnimeProvider())
    }
}
