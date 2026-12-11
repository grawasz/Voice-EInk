# Voice E-Ink

[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](LICENSE.md)

**An audiobook player for e-ink readers, forked from [Voice](https://github.com/PaulWoitaschek/Voice) by Paul Woitaschek.**

Voice is a clean audiobook player for Android. It plays your own audiobook files and has the details that music players miss: chapter navigation, sleep timer, bookmarks, playback speed, silence skipping and auto-rewind after pauses.

This fork changes the interface for e-ink screens, which redraw slowly, show every redraw and render gray tones as noise. It is built for the Viwoods AiPaper Reader. Playback, the library and the file formats are the same as in Voice.

<p align="center">
  <img alt="Library" width="30%" src="docs/eink/library.png" />
  <img alt="Player" width="30%" src="docs/eink/player.png" />
  <img alt="Sleep timer sheet" width="30%" src="docs/eink/sleep-timer.png" />
</p>

## What is different from Voice

- **Fewer redraws:** the position and the times update every 30 seconds instead of four times a second. Play, pause, seeking and chapter changes still show at once.
- **No motion:** animations, screen transitions, the moving cover between the library and the player, and touch ripples are off.
- **Black and white:** one fixed high-contrast theme replaces the dynamic colors and the dark theme. Gray remains only in progress tracks, in selected list items and behind missing covers.
- **Bigger touch targets:** the player has a flat seek bar with a tall thumb, outlined skip buttons with a visible "−20" and "+20", and a bottom row of large icons.
- **Plain shapes:** circles and outlines replace the decorative shapes, shadows and tinted surfaces.
- **No dimming:** sheets, dialogs and menus have an outline. The screen behind them stays as it is.

The appearance settings are removed, because there is only one theme.

## Install

Download the APK from the [latest release](https://github.com/grawasz/Voice-EInk/releases/latest), copy it to the reader and install it from the file manager.

Version 1.0.0 was a debug build signed with another key. Uninstall it before you install a later version.

To build the app from source:

```sh
./gradlew :app:assembleFossDebug
```

The APK is written to `app/build/outputs/apk/foss/debug/`.

The application id is `de.ph1b.audiobook.eink` and the name is "Voice E-Ink", so it installs next to the original Voice.

This branch builds against Android SDK 36 with build-tools 37.0.0, where Voice uses SDK 37.2. With this setup, add `-x :app:checkFossDebugAarMetadata` to the build command. A few unit tests that load classes from platform 37 fail.

## Status

The first version was tested on a Viwoods AiPaper Reader. Later changes to sheets, dialogs and the secondary screens were checked on an emulator only.

The Play flavor, Android Auto and the home screen widget are untested in this fork.

## Staying up to date

The `main` branch mirrors Voice. The e-ink changes are on the `eink` branch, which is the default.

## Issues

Report problems with the e-ink interface in this repository. Problems with playback, the library or file scanning most likely come from Voice. Check the [Voice FAQ](https://voice.woitaschek.de/faq/) and the [Voice issue tracker](https://github.com/PaulWoitaschek/Voice/issues) first, and reproduce the problem in the original app before reporting it there.

To find your way around the code, start with [Development](docs/development.md) and [Architecture](docs/architecture.md).

## Credits

Voice is made by Paul Woitaschek. If you like the player, [support his work](https://ko-fi.com/paul_voice).

## License

Voice E-Ink is licensed under [GNU GPLv3](LICENSE.md), the same as Voice.
