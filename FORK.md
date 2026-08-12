# Ello fork of `video_player_android`

Upstream: [`flutter/packages`](https://github.com/flutter/packages), directory
`packages/video_player/video_player_android`.
Base: tag **`video_player_android-v2.12.0`**.
Branch: `ello/main`.

## What this fork adds

One plugin-level option that lets an app ask ExoPlayer to describe its output as
**voice communication** rather than **media**.

Upstream hardcodes the audio attributes and has done so in every published
version:

```java
// VideoPlayer.java, upstream
exoPlayer.setAudioAttributes(
    new AudioAttributes.Builder().setContentType(C.AUDIO_CONTENT_TYPE_MOVIE).build(),
    !isMixMode);
```

`setUsage` is never called, so Media3 defaults to `USAGE_MEDIA` and playback goes
out on `STREAM_MUSIC`. In an app that holds a voice call — Ello's tutor sessions
run on LiveKit, which puts the device in `MODE_IN_COMMUNICATION` — the volume
rocker controls `STREAM_VOICE_CALL`, so the media stream becomes unreachable from
inside the app and video can play inaudibly. Do Not Disturb can also refuse a
programmatic media-volume raise outright.

The fork adds `setUseCommunicationAudioAttributes(bool)` to `AndroidVideoPlayerApi`,
alongside the existing `setMixWithOthers`. When enabled, players are built with
`CONTENT_TYPE_SPEECH` + `USAGE_VOICE_COMMUNICATION` instead.

**Default is off, and the off path is byte-identical to upstream.** Audio focus
handling is untouched — it still follows `mixWithOthers`.

### Semantics worth knowing

Options are snapshotted per player via `new VideoPlayerOptions(sharedOptions)` at
creation, so this setting applies to players created **after** the call. Existing
players keep the attributes they were built with. Call it once at startup rather
than expecting a live switch.

## Files that diverge from upstream

| File | Change |
|---|---|
| `pigeons/messages.dart` | new `setUseCommunicationAudioAttributes` on `AndroidVideoPlayerApi` |
| `lib/src/messages.g.dart` | regenerated |
| `android/src/main/kotlin/.../Messages.kt` | regenerated |
| `lib/src/android_video_player.dart` | public Dart method (not a `VideoPlayerPlatform` override) |
| `.../VideoPlayerOptions.java` | new field, **and the copy-constructor line** |
| `.../VideoPlayerPlugin.java` | setter writing `sharedOptions` |
| `.../VideoPlayer.java` | `setAudioAttributes` branches on the option |
| `.../VideoPlayerTest.java` | attribute assertions, including the unchanged default |
| `.../VideoPlayerPluginTest.java` | the copy constructor carries the field |
| `test/android_video_player_test.dart` | the pigeon call fires |
| `analysis_options.yaml` | not upstream's package file — see below |
| `.gitignore`, this file | fork housekeeping |

`analysis_options.yaml` is copied from the **root** of `flutter/packages`, because
the package has none of its own and relies on the monorepo root when it lives
there. Two deprecated lint rules (`avoid_null_checks_in_equality_operators`,
`use_if_null_to_convert_nulls_to_bools`) are removed so `dart analyze` exits
clean on Dart 3.12.

## Why a standalone repo, not a fork of `flutter/packages`

Deliberate: the monorepo is large and we consume exactly one package from it.
The cost is that rebasing onto a new upstream version is **manual** — there is no
`git pull` path — and an upstream PR would need a separate `flutter/packages`
fork.

## Rebasing onto a newer upstream

```bash
git clone --depth 1 --filter=blob:none --sparse \
  --branch video_player_android-v<NEW> https://github.com/flutter/packages.git upstream-src
cd upstream-src && git sparse-checkout set packages/video_player/video_player_android
```

Copy the tree over a branch off the **pristine import commit**, commit that as the
new base, then replay the Ello patch on top. Keeping the first commit pristine is
what makes the Ello diff reviewable as a patch — preserve that.

After any change to `pigeons/messages.dart`:

```bash
dart run pigeon --input pigeons/messages.dart   # regenerates Dart + Kotlin
dart run build_runner build                     # regenerates test mocks
```

## Tests

```bash
flutter test          # Dart
cd example && flutter build apk --debug   # generates example/android/gradlew
cd example/android && ./gradlew :video_player_android:testDebugUnitTest
```

The Gradle wrapper is not checked in upstream; the Flutter tool generates it on
the first example build.

## Retire this fork when

`video_player_android` exposes any supported way to set the ExoPlayer audio
attributes (usage / content type). Nothing upstream tracks this today — the
closest issue, [flutter/flutter#106405](https://github.com/flutter/flutter/issues/106405),
is the iOS analogue and is open and unimplemented. At that point, delete the
patch and move to the published package.
