# Architecture
One Gradle module, layers split by package: presentation -> domain <- data.
playback/ owns ExoPlayer and MediaSession; the UI talks to it only through a controller.
Dependencies are wired by hand in YoghurtApplication.

Assumptions: minSdk 26, targetSdk 35, phones only.
Versions are a known-compatible set, not the newest. Upgrade after the first green build.
