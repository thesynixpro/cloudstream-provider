package recloudstream

import com.lagradost.cloudstream3.plugins.BasePlugin
import com.lagradost.cloudstream3.plugins.CloudstreamPlugin

@CloudstreamPlugin
class HentaiCinemaProviderPlugin : BasePlugin() {
    override fun load() {
        registerMainAPI(HentaiCinemaProvider())
    }
}
