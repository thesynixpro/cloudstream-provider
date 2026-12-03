# Provider research notes (2026-12-03)

These notes distinguish observed public page structure from assumptions in the first-pass generic scraper.

## Observed public structure

- **AnimaHD**: the public home page shows Hindi and multilingual catalogue rows. A detail page contains title, description, language labels and a long episode list. Episode anchors lead to `/player/` pages with `file_id`, `show_id`, and episode parameters. This is the best initial target for a site-specific extractor.
- **AnimixStream**: public detail pages use `/anime/{id}` and show episode links in the form `/watch/{id}/{episode}`. Watch pages expose an iframe player and server/language controls. The site currently displays a shutdown notice for 10 December 2026.
- **Hindi Anime (`hindi-anime.com`)**: the public homepage and detail page show catalogue cards, Hindi/Tamil/Telugu language labels, seasons and episode numbers. The public text view indicates that some details are loaded client-side; actual source extraction still needs a live browser/network inspection.
- **HindiDubAnime**: the currently indexed homepage is a Hindi-first catalogue/discovery landing page with search and language sections. It does not expose a complete catalogue in the text view, so generic scraping may return few or no results until the live data route is identified.
- **TheOGPirateBot**: its About page explicitly describes TMDB/AniList metadata plus third-party playback providers and says its full search/player interface needs JavaScript.
- **HindiAnime.site**: search indexing identifies it as a recently registered Hindi dubbed anime catalogue. Its live HTML and exact selectors were not inspectable in this environment.
- **HentaiCinema**: its live page structure could not be independently inspected in this environment.

## Consequence

The modules are deliberately Beta. In particular, `HindiAnimeComProvider`, `HindiDubAnimeProvider`, and `TheOGPirateBotProvider` need a site-specific JS/API pass; `AnimaHDProvider` and `AnimixStreamProvider` are the most promising first candidates for a working site-specific parser and extractor.
