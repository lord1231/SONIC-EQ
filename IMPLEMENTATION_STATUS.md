# SONIC EQ — Implementation Status

Last reviewed: 2026-12-01

## Product status
The repository currently builds an Android audio test harness, not the finished SONIC EQ product. The launcher activity is `AudioTestActivity`. A successful CI build proves APK compilation only; it does not prove that all DSP effects work or that third-party apps are processed.

## Verified foundation
- Android audio file selection and playback path exists.
- The activity can select a factory preset and update the DSP settings object.
- Extra-bass adjustment and a DSP bypass A/B switch exist.
- Output-device selection and route-acceptance reporting exist.
- A diagnostic probe for Android global audio-effect availability exists.
- The user reported playback on Xiaomi 2209116AG / Android 13.
- The supplied device report showed PLAYING, 0 underruns, average DSP load 3.7%, max 68.5%, estimated latency 80.2 ms.
- The same report showed bypass=true. Therefore it does not verify audible DSP effect operation.
- No evidence yet verifies processing of Spotify, YouTube, TikTok, Instagram, or other third-party app audio.

## Product completion backlog

### P0 — Establish the real Android app shell
- Replace the test-only launcher screen with a production-style SONIC EQ navigation shell.
- Keep the existing audio playback and DSP pipeline intact.
- Use a dark graphite UI with restrained cyan/blue accents.
- Add Home, Equalizer, Effects, Presets, and Settings destinations.
- Ensure all visible controls have working actions; do not ship decorative/inert controls.

### P1 — Playback and home screen
- Integrate track title, artist/file metadata, album art fallback, play/pause/stop, seek, elapsed/total time, volume, output route, and current profile.
- Add playback state and error handling.
- Add a spectrum analyzer only when it is connected to actual audio data; otherwise label it as unavailable.

### P2 — Graphic equalizer
- Implement 10 independently adjustable bands and a live response curve.
- Connect each band to the actual DSP signal path.
- Add preamp, reset/flat, and safe gain handling to avoid clipping.
- Persist settings across app restarts.
- Do not claim a working EQ until DSP source/API and audible A/B tests confirm it.

### P3 — Effects
- Implement and verify Bass Boost, stereo widening/3D, surround (only if supported by the engine), compressor, limiter, balance, and loudness.
- Each switch/slider must change actual DSP processing.
- Clearly show unsupported effects rather than simulating them.

### P4 — Presets
- Provide Flat, Rock, Pop, Jazz, Classical, Vocal, Bass, Cinema, and Custom where supported by the engine.
- Save, rename, load, and delete user presets.
- Persist the active preset and settings.

### P5 — System-wide audio investigation
- Test Android global AudioEffect/session-0 support on the target Xiaomi device.
- Verify third-party audio independently with controlled A/B recordings/measurements.
- Explain Android/OEM/DRM restrictions accurately.
- If system-wide processing is unavailable, do not claim it works; document the limitation and provide the supported in-app playback path.

### P6 — Quality and release
- Build APK in CI.
- Run automated tests and static checks.
- Test app launch, playback, route changes, DSP bypass A/B, EQ bands, effects, preset persistence, and lifecycle.
- Test on the user's Xiaomi device.
- Produce a release APK only after the above checks pass.

## Acceptance rule
A feature is complete only when its code is present, CI builds, and its behavior is verified at the appropriate level. UI presence alone is not completion.
