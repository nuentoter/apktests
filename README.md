# Octopus — Living Ink

An Android virtual pet set in five illustrated underwater locations. Care for
your octopus, swim between the surface and seabed, discover rare creatures and
absorb Xenoliths to evolve your pet. The existing octopus save keys are retained.

## 1.0.0 art overhaul

- Five original illustrated underwater scrolls, cropped directly from a game atlas.
- Smooth time-based camera and movement; animated ink-ribbon arms and mantle,
  gene-driven markings, extra eyes and arm count, expressive pupils and blinks.
- Shoals, surf, currents, swaying kelp, shells, crystals and toys drawn in real time.
- Parchment frame with persistent stats and separate, shared drawing/hit-test
  rectangles for every button, plus a themed native dialog and launcher icon.
- Native Canvas, no GPU shader requirement, no external runtime dependency.
- Game save schema and application ID unchanged.

## Build & test

GitHub Actions builds and publishes an installable debug APK on pushes to the
octopus branch. [Actions](https://github.com/nuentoter/apktests/actions)
and [APK](https://github.com/nuentoter/apktests/releases/download/octopus-preview/Octopus.apk).

Device acceptance: install, feed/clean/sleep/care, launch both toys, open journal
and backup, travel through all five scenes, tap/drag to the surface and back,
collect a shell, find/evolve a Xenolith, kill/relaunch and check restored traits.
Verify frame rate on actual low-end and high-DPI phones; the package is a debug
preview until device acceptance and stable release signing are completed.
