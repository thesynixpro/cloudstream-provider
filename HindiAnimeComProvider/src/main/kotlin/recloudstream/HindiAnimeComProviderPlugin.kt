package recloudstream

import com.lagradost.cloudstream3.plugins.BasePlugin
import com.lagradost.cloudstream3.plugins.CloudstreamPlugin

@CloudstreamPlugin
class HindiAnimeComProviderPlugin : BasePlugin() {
    override fun load() {
        registerMainAPI(HindiAnimeComProvider())
    }
}
