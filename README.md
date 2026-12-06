# ሂስኑል ሙስሊም — Hisnul Muslim in Amharic

[![Build APK](https://github.com/ademesmael313-max/hisnul-muslim/actions/workflows/build-apk.yml/badge.svg)](https://github.com/ademesmael313-max/hisnul-muslim/actions/workflows/build-apk.yml)

A complete, offline Android app of **Hisnul Muslim (Fortress of the Muslim)** with an
**Amharic translation of all 267 supplications** across **132 chapters**, built with Kotlin
and Jetpack Compose. Open the folder in Android Studio, press ▶, and you get an APK.

<p align="center">
  <img src="docs/icon-512.png" width="140" alt="App icon" />
</p>

> **በአማርኛ፦** ይህ መተግበሪያ የሂስኑል ሙስሊምን 132 ምዕራፎችና 267 ዱዓዎች በአማርኛ ትርጉም አንድ ላይ ያሰባስባል። ሙሉ በሙሉ ከመስመር ውጪ ይሠራል፤ ፍለጋ፣ ተወዳጆች፣ የፊደል መጠን ማስተካከያ፣ የዚክር ቆጣሪና የተስቢሕ ቆጣሪ አሉት። ፕሮጀክቱን በAndroid Studio ከፍተው በቀጥታ APK ማውጣት ይችላሉ።

---

## ኤፒኬ ማውረድ / Download the APK

Every push builds the app on GitHub. Grab the ready-to-install file from the
**[Releases page](https://github.com/ademesmael313-max/hisnul-muslim/releases)** — or download the
`hisnul-muslim-amharic-debug.apk` artifact from the latest
[Actions run](https://github.com/ademesmael313-max/hisnul-muslim/actions/workflows/build-apk.yml)
(**Artifacts → hisnul-muslim-amharic-apk**).

On the phone: open the downloaded file → allow "install unknown apps" for your browser → install.
Android 7.0 (API 24) or newer is required. The app works fully offline.

---

## What is inside

| | |
|---|---|
| **Content** | 132 chapters · 267 duas · Arabic text + Amharic meaning |
| **Categories** | 14 themed groups (morning/evening, prayer, travel, Ḥajj, illness, food, gratitude, protection, social etiquette…), browsable one screen per category |
| **Search** | Amharic, Arabic (diacritic-insensitive: works without harakāt) and chapter titles |
| **Reading** | Adjustable Arabic & Amharic font sizes, show/hide Arabic or translation |
| **Dhikr tools** | Per-dua tap counter (respects the "repeat 3×/33×/100×" counts) and a standalone tasbīḥ counter |
| **Personal** | Bookmarks, light/dark/system theme, copy & share any dua |
| **Dua of the day** | One dua per day, deterministic (changes at midnight) |
| **Privacy** | No internet permission, no analytics, no ads — everything is bundled and stored on device |
| **Robust** | If the bundled book cannot be read, a friendly Amharic error screen with a retry button is shown instead of a crash |

Screens: **Home** (search, dua of the day, category grid, chapter list) · **Chapter** ·
**Favourites** · **Settings** · **About** · **Tasbīḥ counter**.

### Verified on every push
* `testDebugUnitTest` — JVM unit tests for the JSON parser, the diacritic-insensitive search and
  a guard that the shipped asset really contains 130+ chapters with an Amharic text for every dua.
* `assembleDebug` + `assembleRelease` (R8 + resource shrinking) + `bundleRelease` (AAB) succeed.
* Android lint runs with `abortOnError = true` — no lint errors.
* `app/src/androidTest/.../AppSmokeTest.kt` launches the app on an Android 11 emulator and
  checks that the book renders, search returns results, a chapter opens, bookmarking works and
  the tasbīḥ screen opens (5 instrumented tests, run by `.github/workflows/ui-smoke-test.yml`).
  Run them yourself with `./gradlew connectedDebugAndroidTest`.

---

## Requirements

| Tool | Version |
|---|---|
| Android Studio | Ladybug (2024.2.1) or newer — older versions work too, just update the Gradle JDK |
| JDK | 17 (the one bundled with Android Studio is fine) |
| Android SDK | Platform 34 installed (`compileSdk = 34`) |
| Gradle | provided by the wrapper (8.7) — no manual install |
| Min Android | 7.0 (API 24) |

Kotlin 1.9.24 · AGP 8.5.2 · Compose BOM 2024.06.00 · Material 3.

---

## Build it

### Android Studio
1. **File → Open** and select this folder (the one containing `settings.gradle.kts`).
2. Let Gradle sync finish (first sync downloads dependencies).
3. Run **app** on an emulator or a USB device (`▶`).

### Command line
```bash
./gradlew testDebugUnitTest      # fast JVM tests (parser, search, bundled content)
./gradlew assembleDebug          # app/build/outputs/apk/debug/app-debug.apk
./gradlew installDebug           # build + install on a connected device
./gradlew connectedDebugAndroidTest   # UI smoke tests, needs a device/emulator
./gradlew bundleRelease          # .aab for Play Store (sign it first, see below)
```

The debug APK uses `applicationId com.hisnulmuslim.amharic.debug`, so it can live
next to a release install.

---

## Project layout

```
.
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── assets/data/hisnul_muslim_am.json    ← the whole book (Arabic + Amharic)
│       ├── java/com/hisnulmuslim/amharic/
│       │   ├── MainActivity.kt
│       │   ├── BookViewModel.kt
│       │   ├── data/          Models, JSON repository, DataStore settings
│       │   └── ui/
│       │       ├── HisnulApp.kt        navigation graph
│       │       ├── components/         DuaCard, CategoryCard, … 
│       │       ├── screens/            Home, Chapter, Favorites, Settings, About, Tasbih
│       │       └── theme/              colours, Ethiopic typography, Material 3 theme
│       └── res/
│           ├── font/noto_{sans,serif}_ethiopic_*.ttf, noto_naskh_arabic_*.ttf
│           ├── mipmap-*/ic_launcher*.png
│           └── values/{strings,colors,themes}.xml   ← all UI text is Amharic
├── tools/                      content pipeline (Python, not part of the APK)
│   ├── source/en.json          English/Arabic dataset the asset is generated from
│   ├── translations/           chapter titles + Amharic text of every dua
│   ├── import_translation.py   align an external Amharic file to the book
│   ├── categories.json         the 14 categories and their chapter mapping
│   ├── build_asset.py          merges Arabic source + translations → asset JSON
│   └── validate_asset.py       CI gate: structure, gaps, placeholders
├── app/src/test/               JVM unit tests (JSON parser, search, bundled asset)
├── app/src/androidTest/        Compose UI smoke tests (launch, search, chapter, bookmark)
└── .github/workflows/
    ├── build-apk.yml           builds + lints the APK, publishes it (releases on tags)
    └── ui-smoke-test.yml       runs the instrumented tests on an emulator
```

---

## Where the text comes from

* **Arabic** — the open *Fortress of the Muslim* dataset (hisnmuslim.com export),
  chapter structure, narration notes and repeat counts included.
* **Amharic** — written for this project (`tools/translations/part*.json`), one entry per
  dua, meaning-focused rather than word-for-word. Chapter titles, category names and the
  whole UI are Amharic too.
* **Fonts** — Noto Sans Ethiopic for the UI and Noto Serif Ethiopic for headings, both bundled
  with their real 400/500/600/700 cuts so Amharic keeps its weight hierarchy on every phone;
  the Arabic text is set in Noto Naskh Arabic. All three are SIL Open Font License 1.1 (see
  `docs/LICENSE-NotoSansEthiopic.txt`, `docs/LICENSE-NotoSerifEthiopic.txt`,
  `docs/LICENSE-NotoNaskhArabic.txt`).

> **Please have a scholar review the Amharic.** Translations of religious texts should be
> checked before publishing; the Arabic text is the authoritative source. See
> [`docs/CONTENT.md`](docs/CONTENT.md) for how to correct a single dua in two minutes.

### Editing or adding a dua

1. Edit `tools/translations/part*.json` (keys are the dua ids).
2. Rebuild the asset — the English/Arabic source ships in `tools/source/en.json`:
   ```bash
   python3 tools/build_asset.py                     # regenerates the asset
   python3 tools/validate_asset.py                  # must print "Asset OK"
   ```
3. Rebuild the app. Nothing else to touch — the asset is read at runtime.

### Bringing in an Amharic translation from a file

Have a trusted Amharic source (Word, PDF, CSV, JSON, TXT)? The importer aligns it to the
book by Arabic text and only replaces what it can match confidently:

```bash
python3 tools/import_translation.py path/to/source.docx           # dry run + report
python3 tools/import_translation.py path/to/source.docx --apply   # accept the matches
```

The source does not have to contain Arabic: a line such as `12. የአዛን ዚክሮች` starts chapter 12
and the Amharic paragraphs after it are aligned to that chapter's duas in order — so a printed
book can simply be typed chapter by chapter.
Pronunciation readings (Amharic script) live in `tools/translations/transliteration.json` and
appear under the Arabic when present.
`tools/import-report.md` lists every match and everything left untouched. See
[`docs/CONTENT.md`](docs/CONTENT.md#importing-a-translation-from-a-file) for the details and
the licensing note.

You can also edit `app/src/main/assets/data/hisnul_muslim_am.json` directly if you only
need a quick text fix; just keep it valid JSON.

---

## Customising

| What | Where |
|---|---|
| Colours (emerald/gold palette) | `ui/theme/Color.kt` |
| Font sizes and typing | `ui/theme/Type.kt` |
| Any Amharic UI label | `res/values/strings.xml` |
| App name / package | `res/values/strings.xml`, `applicationId` in `app/build.gradle.kts` |
| Categories | `tools/categories.json`, then rebuild the asset |
| Launcher icon | replace `res/mipmap-*/ic_launcher*.png` and `docs/icon-512.png` |

---

## Signing a release

Create a keystore once:

```bash
keytool -genkey -v -keystore hisnul.jks -keyalg RSA -keysize 2048 \
        -validity 10000 -alias hisnul
```

Then add a `keystore.properties` **outside version control**:

```properties
storeFile=../hisnul.jks
storePassword=…
keyAlias=hisnul
keyPassword=…
```

`app/build.gradle.kts` already reads that file. As soon as it exists, release builds are signed
with your key; while it does not exist, release builds fall back to the debug key so that the APK
you download from CI is still installable. Keep the keystore and the properties file out of Git
(both are already in `.gitignore`).

Release builds have R8 + resource shrinking enabled, so the APK stays small (~3 MB).

---

## Building the APK on GitHub

`.github/workflows/build-apk.yml` runs on every push/PR (and manually via
**Actions → Build APK → Run workflow**). It validates the content asset, runs Android lint, builds
the debug and release APKs and uploads them as artifacts. Pushing a tag
(`git tag v1.0.0 && git push origin v1.0.0`) additionally attaches both APKs to a GitHub
**Release**, which gives you a permanent download link you can open on a phone.

---

## Licence

* App code: MIT — see [`LICENSE`](LICENSE).
* Arabic dua text and chapter structure: from the widely distributed *Hisnul Muslim*
  dataset; keep the book attribution (Saʿīd ibn ʿAlī ibn Wahf al-Qaḥṭānī) in the app's
  About screen, which is already the case.
* Amharic translation and UI: © the project authors, released under the same MIT terms —
  review before commercial reuse.
* Noto Sans Ethiopic, Noto Serif Ethiopic and Noto Naskh Arabic: SIL OFL 1.1
  (`docs/LICENSE-NotoSansEthiopic.txt`, `docs/LICENSE-NotoSerifEthiopic.txt`,
  `docs/LICENSE-NotoNaskhArabic.txt`).

See [`docs/CHANGELOG.md`](docs/CHANGELOG.md) for what changed between versions.
