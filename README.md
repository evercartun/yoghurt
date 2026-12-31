# Yoghurt

*A little treat for your ears.*

Yoghurt is a music player for Android that plays the audio files already on your phone. It is built natively with Kotlin and Jetpack Compose. It needs no account and does not request internet access.

<p align="center">
  <img src="docs/screenshots/icon.png" alt="Yoghurt App Icon" width="160">
</p>
<table>
  <tr>
    <td align="center"><img src="docs/screenshots/listen.jpg" width="200" alt="Listen screen"><br><b>Listen</b></td>
    <td align="center"><img src="docs/screenshots/search.jpg" width="200" alt="Search screen"><br><b>Search</b></td>
    <td align="center"><img src="docs/screenshots/library.jpg" width="200" alt="Library screen"><br><b>Library</b></td>
    <td align="center"><img src="docs/screenshots/settings.jpg" width="200" alt="Settings screen"><br><b>Settings</b></td>
  </tr>
</table>

## Features

**Listening**
- Daily mix: up to 30 songs from your library, reshuffled each day.
- Background playback with system media controls.
- Mini player on the main screens, and a full player with a seek bar, shuffle and repeat.
- Queue view with drag-to-reorder (when shuffle is off).

**Library**
- Browse by albums, artists, songs and playlists.
- Sort songs by title, artist or newest.
- Create, rename and delete playlists, and mark favourites.
- Recently played and most played history.

**Search**
- Search songs, albums, artists and playlists, with your recent searches saved.
- Mood tiles (Mellow, After hours, Soft focus, Soulful) that open playlists of the same name.

**Settings**
- Light, dark or system theme.
- Remember shuffle and repeat.
- Hide clips under 30 seconds.
- Opens your phone's equalizer, lists music folders and rescans the library.

## Specs

| Item | Value |
|---|---|
| Version | 0.1.0 |
| Minimum Android | 8.0 (API 26) |
| Target and compile SDK | API 35 |
| Devices | Phones |
| Package ID | `com.yoghurt.player` |
| Language | Kotlin 2.0.21 |
| UI | Jetpack Compose (BOM 2024.12.01), Material 3 |
| Navigation | Navigation Compose 2.8.5 |
| Playback | Media3 ExoPlayer and MediaSession 1.5.1 |
| Database | Room 2.6.1 |
| Settings storage | DataStore 1.1.1 |
| Build | Gradle 8.9, Android Gradle Plugin 8.7.3, JDK 17 |

### Permissions

| Permission | Why |
|---|---|
| `READ_MEDIA_AUDIO` | Find your music (Android 13 and newer) |
| `READ_EXTERNAL_STORAGE` | Find your music (Android 12 and older) |
| `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_MEDIA_PLAYBACK` | Keep playing in the background |

## Architecture

One Gradle module, with layers split by package:

- `presentation`: screens, components, navigation and theme.
- `domain`: models and library logic.
- `data`: music scanning, database and settings.
- `playback`: the player service and the controller the UI talks to.

More in [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

## Build and install

You need JDK 17 or 21 and the Android SDK.

```bash
git clone https://github.com/evercartun/yoghurt.git
cd yoghurt
./gradlew test assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Setup without Android Studio and signed release builds are covered in [docs/DEVELOPMENT.md](docs/DEVELOPMENT.md).

## Credits

Icons from [Lucide](https://lucide.dev). Fonts: Fraunces and Inter (SIL Open Font License). Licence texts are in [`licenses/`](licenses/).
