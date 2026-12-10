# StreamAlert

<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1.png" width="300" alt="StreamAlert home screen">

Single-purpose Android app: add movies, get an alert when one becomes available to stream, rent, or buy.

No account. No ads. No tracking. No recommendations, reviews, or social feed. Watchlist stays on your phone.

## Setup

StreamAlert uses TMDB for movie search and watch-provider data. You need your own free TMDB API key:

1. Create an account at https://www.themoviedb.org
2. Go to Settings -> API and create an API key
3. In StreamAlert, open Settings and paste the **API Key (v3 auth)**
4. Tap Save key

Your key is stored only on your phone.

## Build

Requires JDK 17 and Android SDK 35.

```bash
./gradlew assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`

## License

Apache License 2.0. See LICENSE.

This product uses the TMDB API but is not endorsed or certified by TMDB.
