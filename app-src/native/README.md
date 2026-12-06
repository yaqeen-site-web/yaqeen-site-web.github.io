# Yaqeen native Android app (2.0)

A native Android app for the Yaqeen wholesale catalogue. No WebView, no HTML, no
network access at all: the catalogue and the product photos ship inside the APK.

- `src/com/yaqeen/trade/` — Java sources (framework only, no AndroidX, no Gradle)
- `res/` — theme, launcher icons, hand-drawn vector icons
- `assets/catalog.json` — 27 products in 7 sections, Arabic + English
- `assets/img/` — the product photos, resized for phones
- `tools/make_catalog.py` — regenerates `assets/` from the website's `js/config.v2.js`
- `build.sh` — builds the debug-signed test APK with the SDK tools (aapt2, javac, d8, zipalign, apksigner)

## Build

    ./build.sh [versionCode] [versionName]     # default 4 2.0

Needs `$HOME/work/sdk` (build-tools 36.0.0, platform android-36) and `$HOME/work/jdk` (JDK 17).
Output: `$HOME/work/build/app-debug.apk`.

The APK is signed with the local debug key. A release build for Google Play needs a
real upload keystore and Play App Signing, which is a separate, later step.

## Structure

- `MainActivity` — window insets (status bar, gesture bar, cutout) applied to the app
  shell, the app bar, the four-tab bottom navigation and screen switching.
- `HomeScreen` — brand hero, section chips, two-column product grid.
- `CategoriesScreen`, `CatListScreen` — the seven sections and their products.
- `ProductScreen` — full-screen photo with pinch zoom, facts, quantity stepper.
- `CartScreen` — order lines, order form, WhatsApp hand-off to 201273474911.
- `ContactScreen` — about, WhatsApp, language switch, developer credit.
- `Img` — off-main-thread downsampled decoding with an LRU cache.
