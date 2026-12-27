# Changelog

All notable changes to **ሂስኑል ሙስሊም / Hisnul Muslim (Amharic)**.

## 1.2.0 — unreleased

### Changed
* **New typography and motion**: the app now ships real 400/500/600/700 cuts of Noto Sans
  Ethiopic (a single file was registered at four weights, so Amharic had no bold), a serif
  Ethiopic face for headings and Noto Naskh Arabic for the dua text. Screen headers are
  transparent with a serif title, cards spring under the finger, lists fade in, screens slide
  in on navigation, bookmarks pop when toggled and the tasbih counter gained a progress ring.
* **Frosted-glass UI**: cards, the search field, header buttons, the reader's paging bar and the
  tasbih disc are now translucent panes with a gradient hairline border and a sheen along the top
  edge, laid over soft emerald and gold orbs painted behind each screen. The header frosts in as
  you scroll, the heroes get a single light sweep when they appear, and favouriting a dua sends a
  ring out from the bookmark. Everything is one-shot, so nothing animates forever.
* **Accessible glass rim**: the card hairline is now an emerald-to-bronze rim in the light theme
  and a cream-to-mint rim in the dark one, so it clears WCAG AA non-text contrast (3:1) against
  the pane instead of fading into it. The heroes keep their decorative white rim, and a new JVM
  test composites the glass film over each theme and guards card text at 4.5:1 and the rim at 3:1.
* **Reader display toggles**: the dua reader now carries three chips of its own — አነባበብ,
  ትርጉም and ምንጭ — so the transliteration, the translation and a source caption can be turned on and
  off without leaving the page (they seed from the reading settings and stay local to the visit).
  Sections open and close with `AnimatedVisibility` (fade + expand on the way in, quicker fade +
  shrink on the way out) while the card itself resizes on a damped spring, the chips cross-fade
  their colour and stand their icon up as they switch, and the reader re-pins the line you were
  reading so a toggle above the fold cannot throw you to another dua.
* **Editorial redesign**: the app now reads like a printed book rather than a stack of glass cards.
  New semantic theme: warm paper `#FAF8F5` with white cards and `#141413` ink in light, deep
  charcoal `#0E0F0E` in dark, one emerald accent and one brass marker, and structure from **1 dp
  hairlines at 10–12% ink** and tonal fills instead of gradients, blurs and drop shadows. Type is a
  single editorial scale — Noto Serif Ethiopic for titles and numbers, Noto Sans Ethiopic for the
  interface, Noto Naskh Arabic for the text with a 1.95× line height and line boxes trimmed on
  neither side, so harakat never collide or clip.
* **Home is an index**: a compact search pill that raises the search sheet, a "Continue Reading"
  panel with the chapter number, its title, a two-stop progress hairline and a resume affordance,
  a row of category filter pills, categories as monoline icons with tabular numbers, and the dua of
  the day reduced to a single line instead of a second hero.
* **Reader**: a brass reading-progress hairline under the header, 22 dp margins, a docked action
  strip (chapter navigation, display settings, share) as one floating hairline pane, and the
  display settings now live in their own sheet with live font-size sliders and a live preview.
* **Motion**: entrance animations, the sheen sweep and the coloured backdrop orbs are gone; what
  remains is damped springs and 140–240 ms `FastOutSlowIn` fades, and `LocalReducedMotion`
  (animator duration scale 0, or a preview) turns the entrance animation off entirely.

* **The adhkar chapter as a session**: "የጠዋትና የማታ ዚክር" now has its own screen — the whole chapter
  as one list you work through, one tap per repetition, capped at the count the book prints
  (3×, 7×, 10×, 100×). A finished dua turns into a check and its bar fills; long-pressing a bar
  clears that dua, and the header carries the session's progress with a way to start the day over.
  Ticks are stamped with the day they were made, so the session opens clean each morning without a
  background job, and the home screen shows a quiet row with the same progress.
* **Search and favourites as sheets over the reader**: the reader header now carries search and
  favourites, and both come up as a modal sheet instead of a new screen, so the page you were
  reading stays composed behind them and keeps its place. The sheet is a custom host rather than
  `ModalBottomSheet`: one `0f→1f` progress drives the scrim (`0.42` at full), the page behind
  (scale `1f→0.97f`, corners `0→20dp`) and the pane's own offset, so a half-finished drag leaves
  everything halfway. Top corners are `28dp`, the handle is a 36×4 pill, and dragging or flicking
  it down dismisses — as does tapping the scrim or the back gesture. The search field takes focus
  on open and lifts with the keyboard (`imePadding`), and matches reorder on a damped spring
  (`Modifier.animateItem`), so narrowing a query slides the survivors up and fades the rest out
  instead of swapping the list. The favourites list is now shared between the sheet and the full
  screen, so un-favouriting animates in both.
* **Tasbih dial is a real instrument**: the counter's ring is now drawn by hand (`Canvas` +
  `drawArc` with a rounded cap) and animated by a damped spring (`0.72` / `StiffnessMedium`), so it
  gains weight on every count instead of snapping, and unwinds smoothly when the counter is reset.
  A tap dips the glass to `0.94`, fires a light haptic and rolls the digit up (140 ms slide + fade,
  direction-aware, so a reset rolls it back down). Reaching the target fires a stronger haptic and a
  single calm gold ring that widens and fades over 450 ms.
* **Chapter cards morph into the reader**: opening a chapter is now a shared-element transition
  (`SharedTransitionLayout`). The card's surface, its chapter title and its numbered medallion
  travel into the reader header on a damped spring (`Spring.DampingRatioNoBouncy` +
  `Spring.StiffnessMediumLow`), and the system back gesture flies them back into the exact card
  they came from. Nothing inside the card is re-laid out mid-flight — the bounds are scaled, not
  the type — so the Arabic never reflows. The page transitions underneath were reduced to a
  cross-dissolve so they do not drag the card off its path. This bumped the Compose BOM to
  `2024.09.00` (Compose 1.7, Material3 1.3.0), which is where `SharedTransitionLayout` landed,
  and re-recorded the screenshot baselines with that renderer.


### Added
* **Modern home screen**: a gradient dua-of-the-day hero with the book's totals, a colour-coded
  category grid, chapters grouped under their category heading, and rounded, softly bordered
  dua cards with tonal copy/share buttons.
* **Category browsing**: every category now has its own screen (icon, description, chapter list),
  reached by tapping its card. The 30-chapter "social" group was split into **ማህበራዊ ስነ-ምግባር**,
  **ምስጋናና ደስታ** and **ጥበቃና ምልክቶች**, and the body-pain dua (chapter 124) moved to **ሕመምና ሞት**,
  giving 14 categories instead of 12.
* **አነባበብ (pronunciation) for duas**: a dua may now carry an Amharic-script reading of the
  Arabic, shown between the Arabic and the translation, with its own on/off switch in
  *Configurations → ንባብ*. It is also searchable and included when a dua is copied or shared.
* `tools/translations/transliteration.json` feeds those readings into the asset; a dua without
  one is simply unchanged, so the field can be filled in gradually.
* `tools/validate_asset.py` rejects transliterations that are not in Ethiopic script; the unit
  tests cover the parser, search and share-text ordering.
* **Chapter 1 (የጠዋትና የማታ ዚክር) now carries the printed text**: 23 of its 24 duas have the
  Amharic translation and the አነባበብ from the printed DAR AL-KHAIR edition, including the
  reference notes the book prints (ቲርሙዝይ, አቡዳውድ, ቡኻሪ…). Dua 82 is still our own translation.
* **The ሶላት chapters now carry the printed text too** — ውዱእ, ወደ መስጊድ መግባትና መውጣት, አዛንና
  መልሶ መስጠት, ኢስቲፍታሕ, ሩኩዕ, ከሩኩዕ መነሳት, ሱጁድ, በሁለቱ ሱጁዶች መካከል, ተሸሁድ, ሰላዋት, ከሰላም
  በፊት የሚደረግ ዱዓ, የዊትር ቁኑትና ከዊትር በኋላ — 40 duas in 12 chapters, with translation and
  አነባበብ. The ሰላዋት/ተስቢሕ virtue chapters (107, 130 — 17 duas) and the refuge dua of chapter
  128 came in the same batch, worded as the book prints them. 64 duas got new wording and 49 got
  a new pronunciation, so after that batch **72 of 267** duas showed a pronunciation and **87**
  carried the wording of the printed edition.
* `tools/validate_asset.py` also rejects pasted line-break backslashes and emoji in text.
* **Batch 4 of the printed text — 135 duas in 89 chapters**, from *ከሰላት ቡሃላ* (the wording of the
  Prophet's ﷺ dhikr) through *ህመም, የአየር ሁኔታ, ፆም, ምግብ, መጓጓዣ, እንስሳ, ሀጅና ዑምራ* to *ዕዳ*. The
  app now shows **185 of 267** pronunciations. Verbatim wording was kept, so a few known typos
  travel with it (see the PR).

### Fixed
* **System bar icons follow the app theme**: picking the dark or light theme in *Configurations*
  now also sets the status and navigation bar icon appearance. Before, `enableEdgeToEdge()` only
  followed the phone's system night mode, so the icons vanished whenever the in-app theme and the
  system theme disagreed.

### Changed
* Amharic copy fixes: the privacy heading read **ብስቲና** (now **ግላዊነት**), the favourites hint
  pointed at a heart although the icon is a bookmark, "በክብው ላይ" is now "በክቡ ላይ", and
  "ከመስመር ውጪ", "ህመም" and "ስነምግባር" were corrected to "ከመስመር ውጭ", "ሕመም" and "ስነ-ምግባር".
  The empty, search, load-error and missing-chapter messages now share one polite, consistent
  wording and a single icon-led message layout.
* The Amharic of the duas supplied so far was replaced by the wording of the printed edition,
  so the app matches the book the readers hold. Text was kept verbatim — typos included — and
  the suspicious spots are listed in the PR.

## 1.1.0 — 2026-11-12

Polish and hardening release.

### Added
* **Favourites are grouped by chapter** with a dua count per group and a total in the app bar.
* **Confirmation dialogs** before the two destructive actions (reset all dhikr counters, clear
  favourites) so nothing is lost by accident.
* **Crash-proof start-up**: the book is parsed off the main thread; if the bundled asset is ever
  missing or corrupt the app shows an Amharic error screen with a *retry* button instead of
  closing.
* **Unit tests** (`app/src/test`) for the JSON parser, the diacritic-insensitive Arabic search,
  and the shipped asset (chapter/dua counts, unique ids, no empty translations).
* **Play Store bundle** (`bundleRelease`, `.aab`) is built by CI next to the APKs.
* Tablet/foldable layout: content is capped at 720 dp and centred instead of stretching.
* Section headers are exposed to TalkBack as headings.

### Changed
* Arabic text is now justified and laid out right-to-left explicitly, which fixes punctuation
  and parenthesis placement on long passages.
* Dua counts use one shared string resource everywhere (chapter bar, chapter rows, search
  results, favourites).
* `BookViewModel` exposes `BookUiState` (loading / ready / failed) instead of a non-null book.

### Fixed
* A missing chapter route no longer renders a hard-coded string; it uses a proper resource.
* Recovering from a failed load no longer needs an app restart.

## 1.0.0 — 2026-11-12

First release.

* 132 chapters · 267 duas · 12 categories, fully offline, Arabic + Amharic.
* Home with search (Amharic, Arabic without harakāt, chapter titles), dua of the day, category
  grid; chapter reader with adjustable font sizes and per-dua dhikr counters; favourites;
  light/dark/system theme; tasbīḥ counter; About screen.
* Noto Sans Ethiopic bundled; generated adaptive launcher icon; no permissions at all.
* CI builds and lints the app, runs 5 instrumented Compose tests on an Android 11 emulator and
  publishes the APKs to GitHub Releases.
