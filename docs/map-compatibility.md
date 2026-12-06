# Android map compatibility

Checked 2026-12-06. Use OSMDroid 6.1.20 for this coursework implementation. Its
archived repository remains a maintenance limitation to mention in the outlook.
The required map behavior worked on the current demonstration environment.
[Repository](https://github.com/osmdroid/osmdroid) · [Release](https://github.com/osmdroid/osmdroid/releases/tag/osmdroid-parent-6.1.20)

The check used an isolated copy of the Android project with a separate application
ID, de.hwg.sep.cityreports.mapprobe. The product source still contains its original
connection-test screen. The probe instantiated a MapView with OSM tiles, package
User-Agent, app-private cache, attribution, lifecycle callbacks, a tap listener,
marker, and saved selected coordinates.

| Environment | Value |
|---|---|
| Library | org.osmdroid:osmdroid-android:6.1.20 |
| Build | AGP 9.4.1, Gradle 9.6.0, JDK 25, Java source compatibility 11 |
| App SDK | minSdk 24, compile/target 37 |
| Device | Medium_Phone_API_37.0, emulator 37.2.12, arm64 |
| Tile source | OSM MAPNIK via HTTPS, normal interactive use |

| Check | Observed result |
|---|---|
| Dependency resolution and debug build | assembleDebug succeeded, 33 tasks executed |
| Install and launch | Succeeded under the separate probe package |
| Rendering | Screenshot showed real Ludwigshafen map tiles, marker, zoom controls, and attribution |
| Tap selection | Selected 49.478958, 8.445182 |
| Pan and select | Longitude changed to 8.455868, confirming projection responds to map movement |
| Background/resume | Selected coordinates retained |
| Rotation/recreation | Subsequent point 49.478958, 8.467433 survived rotation |

The compile check covers the declared minSdk configuration. Runtime behavior on
API 24 and a physical phone remains untested. GPS permissions/fallback, the full
report form, image handling, and network submission are separate T04/T05 tests.

Reproduce with a small MapView screen in the project's current toolchain. Build
with the Gradle wrapper, install on the API 37 emulator, tap a point, pan and tap
again, background/resume, then rotate and confirm the selected coordinates. Check
rendered tiles and attribution visually. The temporary probe was at
/private/tmp/sep-android-map-probe. The temporary screenshots were
/private/tmp/sep-map-selected.png and /private/tmp/sep-map-rotated.png.
Durable JPEG copies preserve the visible results: [selected point](evidence/2026-12-06-map-probe-selected.jpg)
and [rotation](evidence/2026-12-06-map-probe-rotated.jpg). These show the isolated
compatibility probe, not the finished application. The temporary probe app was
uninstalled and the test emulator stopped afterward.

For T04 use a ViewModel/SavedStateHandle for the real form state, forward map
lifecycle events, and use a high-contrast pin with a light outline per ui-guidelines.md. Retain the
foreground-only location approach and error cases from implementation-plan.md.
The archive status becomes a reason to reassess the library for a production
rollout or future Android update.
