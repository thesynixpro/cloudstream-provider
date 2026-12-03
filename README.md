# Cloudstream extensions + Hindi anime providers

This repository is based on the uploaded ReCloudStream extensions template. Existing providers and the root Gradle setup are preserved. New provider modules are auto-discovered by `settings.gradle.kts`.

## Added provider modules

| Module | Website | Initial implementation |
|---|---|---|
| `HindiAnimeProvider` | https://www.hindianime.site | Generic HTML catalogue/search/detail/episode parser |
| `HentaiCinemaProvider` | https://anime.hentaicinema.com | Generic HTML catalogue/search/detail/episode parser |
| `HindiDubAnimeProvider` | https://hindidubanime.com/homepage/ | Generic HTML catalogue/search/detail/episode parser |
| `AnimixStreamProvider` | https://animixstream.com | Generic HTML parser; detail pages expose `/watch/{animeId}/{episode}` links and embedded player iframe |
| `HindiAnimeComProvider` | https://hindi-anime.com | Generic parser; site appears to render important catalogue/detail data client-side |
| `AnimaHDProvider` | https://animahd.com | Generic parser; indexed detail pages expose episode/player links |
| `TheOGPirateBotProvider` | https://theogpiratebot.online | Generic parser; full search/player UI requires JavaScript |

## Important status

All seven added modules are marked **Beta** (`status = 3`). The shared parser is a first-pass HTML implementation, not a claim that all seven websites are fully supported. Some websites use client-side JavaScript, changing page layouts, or third-party player flows. Those need site-specific API/JavaScript inspection and live playback testing before being marked stable.

The repository's Gradle wrapper is configured for Gradle 8.12. A local compile was attempted, but this environment could not resolve `services.gradle.org` (DNS/network unavailable), so compilation and `.cs3` generation remain unverified here. GitHub Actions can perform the build when pushed to a network-enabled runner.

## Build

```bash
chmod +x gradlew
./gradlew make
./gradlew makePluginsJson
```

## Notes

- The original five sample providers have not been removed.
- New modules are auto-included by the existing `settings.gradle.kts` folder scan.
- All provider code uses the Cloudstream APIs and helper conventions present in the template.
- Playback is delegated to Cloudstream's extractor registry where possible; providers that require custom API tokens, JS execution, or special player handling need follow-up work.
