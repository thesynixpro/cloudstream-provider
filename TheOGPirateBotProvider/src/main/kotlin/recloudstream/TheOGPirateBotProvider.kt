package recloudstream

import com.lagradost.cloudstream3.*
import com.lagradost.cloudstream3.utils.loadExtractor
import com.lagradost.cloudstream3.utils.StringUtils.encodeUri
import org.jsoup.nodes.Element

class TheOGPirateBotProvider : MainAPI() {
    override var mainUrl = "https://theogpiratebot.online"
    override var name = "TheOGPirateBot"
    override var lang = "hi"
    override val hasMainPage = true
    override val hasQuickSearch = true
    override val supportedTypes = setOf(TvType.Anime, TvType.TvSeries, TvType.Movie)

    private fun absolute(url: String): String = when {
        url.startsWith("//") -> "https:$url"
        url.startsWith("http") -> url
        else -> mainUrl.trimEnd('/') + "/" + url.trimStart('/')
    }

    private fun Element.cardTitle(): String =
        selectFirst(".title, .name, h2, h3, h4")?.text()?.trim()
            ?.takeIf { it.isNotBlank() }
            ?: attr("title").takeIf { it.isNotBlank() }
            ?: text().trim().takeIf { it.isNotBlank() }
            ?: "Unknown"

    private fun Element.cardImage(): String? {
        val image = selectFirst("img") ?: return null
        return listOf("data-src", "data-lazy-src", "data-original", "src")
            .firstNotNullOfOrNull { key -> image.attr(key).takeIf { it.isNotBlank() } }
            ?.let { absolute(it) }
    }

    private fun parseCards(doc: org.jsoup.nodes.Document): List<SearchResponse> {
        val candidates = doc.select("article, .anime-card, .flw-item, .item, .post, .film_list-wrap .flw-item, .ani-item")
        val elements = if (candidates.isNotEmpty()) candidates else doc.select("a[href]")
        val seen = mutableSetOf<String>()
        return elements.mapNotNull { card ->
            val anchor = if (card.tagName() == "a") card else card.selectFirst("a[href]")
                ?: return@mapNotNull null
            val href = anchor.absUrl("href").ifBlank { absolute(anchor.attr("href")) }
            if (href.isBlank() || href == mainUrl || href.contains("#")) return@mapNotNull null
            if (!href.startsWith(mainUrl) && !href.startsWith("https://")) return@mapNotNull null
            if (href.contains("/genre/") || href.contains("/category/") || href.contains("/tag/") || href.contains("/page/")) return@mapNotNull null
            if (!seen.add(href)) return@mapNotNull null
            val title = anchor.cardTitle().ifBlank { card.cardTitle() }
            if (title.length < 2 || title.length > 180) return@mapNotNull null
            newTvSeriesSearchResponse(title, href, TvType.Anime) {
                posterUrl = card.cardImage() ?: anchor.cardImage()
            }
        }
    }

    override suspend fun getMainPage(page: Int, request: MainPageRequest): HomePageResponse {
        return try {
            val url = if (page <= 1) mainUrl else "$mainUrl/page/$page/"
            val doc = app.get(url, headers = mapOf("Referer" to mainUrl)).document
            val results = parseCards(doc)
            newHomePageResponse(
                listOf(HomePageList("TheOGPirateBot", results, isHorizontalImages = true)),
                results.isNotEmpty()
            )
        } catch (_: Exception) {
            newHomePageResponse(emptyList(), false)
        }
    }

    override suspend fun search(query: String, page: Int): SearchResponseList? {
        return try {
            val url = "$mainUrl/?s=${query.encodeUri()}&page=$page"
            val doc = app.get(url, headers = mapOf("Referer" to mainUrl)).document
            parseCards(doc).let { newSearchResponseList(it, it.isNotEmpty()) }
        } catch (_: Exception) { null }
    }

    override suspend fun load(url: String): LoadResponse? {
        return try {
            val doc = app.get(url, headers = mapOf("Referer" to mainUrl)).document
            val title = doc.selectFirst("h1")?.text()?.trim()
                ?: doc.selectFirst("meta[property=og:title]")?.attr("content")
                ?: doc.title().substringBefore(" - ").trim()
            if (title.isBlank()) return null
            val poster = doc.selectFirst("meta[property=og:image]")?.attr("content")
                ?.takeIf { it.isNotBlank() }?.let { absolute(it) }
                ?: doc.selectFirst(".poster img, .anime-poster img, .film-poster img")?.let { image ->
                    listOf("data-src", "src").firstNotNullOfOrNull { image.attr(it).takeIf(String::isNotBlank) }?.let { absolute(it) }
                }
            val plot = doc.selectFirst("meta[name=description]")?.attr("content")
                ?: doc.selectFirst(".description, .synopsis, .entry-content, .film-description")?.text()
            val episodeLinks = doc.select("a[href]").mapNotNull { anchor ->
                val href = anchor.absUrl("href").ifBlank { absolute(anchor.attr("href")) }
                val label = anchor.text().trim().ifBlank { anchor.attr("title").trim() }
                val looksLikeEpisode = label.matches(Regex("(?i).*(episode|ep\\.?|watch|season|s[0-9]+e[0-9]+).*")) ||
                    href.contains("/watch/") || href.contains("/episode/") || href.contains("/player/")
                if (!looksLikeEpisode || href.isBlank() || href == url) null else href to label.ifBlank { "Episode" }
            }.distinctBy { it.first }
            val episodes = episodeLinks.mapIndexed { index, pair ->
                newEpisode(pair.first) {
                    name = pair.second.take(120)
                    episode = Regex("(?i)(?:episode|ep\\.?|/)([0-9]{1,4})").find(pair.second)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: index + 1
                }
            }.ifEmpty { listOf(newEpisode(url) { name = title; episode = 1 }) }
            newTvSeriesLoadResponse(title, url, TvType.Anime, episodes) {
                posterUrl = poster
                backgroundPosterUrl = poster
                this.plot = plot
            }
        } catch (_: Exception) { null }
    }

    override suspend fun loadLinks(
        data: String,
        isCasting: Boolean,
        subtitleCallback: (SubtitleFile) -> Unit,
        callback: (com.lagradost.cloudstream3.utils.ExtractorLink) -> Unit
    ): Boolean {
        return try {
            val pageUrl = if (data.startsWith("http")) data else absolute(data)
            val doc = app.get(pageUrl, headers = mapOf("Referer" to mainUrl)).document
            val sources = linkedSetOf<String>()
            sources.add(pageUrl)
            doc.select("iframe[src], video[src], video source[src], source[src]").forEach { element ->
                val src = element.absUrl("src").ifBlank { element.attr("src").let(::absolute) }
                if (src.startsWith("http")) sources.add(src)
            }
            var found = false
            sources.forEach { source ->
                if (loadExtractor(source, pageUrl, subtitleCallback, callback)) found = true
            }
            found
        } catch (_: Exception) { false }
    }
}
