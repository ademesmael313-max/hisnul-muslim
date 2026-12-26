# Learning module — proposal

Status: **awaiting approval**. Nothing in this document is built yet.

The goal is a step-by-step learning track inside this app: ordered journeys, ordered lessons,
a quiz after each lesson, saved progress, and offline-first behaviour that can grow a sync layer
later without a redesign. Code, design and content are original to this project; no text, media,
layout or branding from any other app is used.

Decisions already taken (from the questions answered on the branch):

| Decision | Choice |
| --- | --- |
| Where it lives | A separate Android library module, `:learning`. `:app` stays as it is until we wire it. |
| Accounts and sync | No backend yet. Progress is stored locally in a schema that is ready for sync. |
| Languages | Amharic content first; every content column has an English twin from day one. |
| First slice | Learning path + lesson reader. Quizzes follow as their own feature. |

---

## 1. Module boundary

```
:app  ──────────────▶ :learning
(Hisnul Muslim)        (new)
```

* `:learning` depends on **nothing** from `:app`. The arrow never points back, so the module can be
  used by another app later without untangling imports.
* `:app` gains one dependency and (in the wiring step) one route and one home entry point.
* The module does not own the theme. The host passes a `Typography` and a colour scheme in
  (`LearningTheme(typography = …, colors = …)`), defaulting to Material defaults so the module
  previews and tests standalone. That keeps Noto Sans Ethiopic 400/500/600/700 where it already
  lives (`app/src/main/res/font`) and avoids copying ~1.2 MB of fonts into a second module.
* No new platform dependencies in `:app` beyond the module itself.

Why a library module rather than a feature package inside `:app`: you asked for the two apps to stay
separable, and it forces the boundary to stay honest — the module cannot quietly reach into
`BookViewModel`, `SettingsStore` or the dua asset, because those are not on its classpath.

## 2. Database schema (Room, version 1)

Two groups of tables. **Content** is authored by you and read-only to the app. **Progress** is
user-owned and carries the columns that make sync possible later.

### Content

```sql
CREATE TABLE journey (
  id           TEXT    PRIMARY KEY,     -- authored, stable, e.g. "j01"
  order_index  INTEGER NOT NULL,        -- 0-based, contiguous
  title_am     TEXT    NOT NULL,
  title_en     TEXT,
  summary_am   TEXT,
  summary_en   TEXT,
  icon         TEXT,                    -- Material icon name, optional
  content_version INTEGER NOT NULL      -- bumped when this row's text changes
);
CREATE UNIQUE INDEX index_journey_order ON journey(order_index);

CREATE TABLE lesson (
  id           TEXT    PRIMARY KEY,     -- authored, e.g. "j01-l03"
  journey_id   TEXT    NOT NULL REFERENCES journey(id) ON DELETE CASCADE,
  order_index  INTEGER NOT NULL,        -- 0-based within the journey
  title_am     TEXT    NOT NULL,
  title_en     TEXT,
  body_am      TEXT    NOT NULL,        -- JSON block list, see §3
  body_en      TEXT,
  est_minutes  INTEGER NOT NULL DEFAULT 3,
  is_placeholder INTEGER NOT NULL DEFAULT 1,
  content_version INTEGER NOT NULL
);
CREATE UNIQUE INDEX index_lesson_journey_order ON lesson(journey_id, order_index);
CREATE INDEX        index_lesson_journey       ON lesson(journey_id);

CREATE TABLE meta (
  key   TEXT PRIMARY KEY,               -- "content_version", "seeded_at", …
  value TEXT NOT NULL
);
```

Quiz tables (`quiz_question`, `quiz_option`, `quiz_attempt`) land with the quiz feature, additive
migration only. They are described at the end so the shape is not a surprise.

### Progress

```sql
CREATE TABLE lesson_progress (
  user_id      TEXT    NOT NULL,        -- "local" today, a real id once accounts exist
  lesson_id    TEXT    NOT NULL,
  state        TEXT    NOT NULL,        -- LOCKED | AVAILABLE | STARTED | COMPLETED
  scroll_ratio REAL    NOT NULL DEFAULT 0,   -- resume where you stopped, like the reader
  completed_at INTEGER,                 -- epoch millis, null until COMPLETED
  updated_at   INTEGER NOT NULL,        -- epoch millis, device clock
  device_id    TEXT    NOT NULL,        -- which install wrote this row
  device_seq   INTEGER NOT NULL,        -- monotonic per device, tie-breaker
  synced_at    INTEGER,                 -- null = still pending upload
  deleted      INTEGER NOT NULL DEFAULT 0,
  PRIMARY KEY (user_id, lesson_id)
);
CREATE INDEX index_progress_pending ON lesson_progress(user_id, synced_at);

CREATE TABLE outbox (
  seq         INTEGER PRIMARY KEY AUTOINCREMENT,
  user_id     TEXT    NOT NULL,
  entity      TEXT    NOT NULL,         -- "lesson_progress"
  entity_id   TEXT    NOT NULL,
  op          TEXT    NOT NULL,         -- "upsert" | "delete"
  payload     TEXT    NOT NULL,         -- JSON snapshot of the row
  created_at  INTEGER NOT NULL,
  attempts    INTEGER NOT NULL DEFAULT 0,
  last_error  TEXT
);
```

Rules that come with this shape:

* **Every user-owned table carries `user_id`.** Today it is the constant `"local"`; an account
  simply replaces the value. Nothing else in the schema changes, and "read and change only your own
  progress" becomes a `WHERE user_id = :session` that is already in every query.
* **`deleted` is a soft delete** so a deletion can travel to the server and back without the row
  reappearing from a pull.
* **`synced_at IS NULL` is the upload queue's read path**; the `outbox` records *that* something
  changed, in the same transaction as the change, so a crash cannot lose the intent.
* **`device_id` + `device_seq`** give a total order per device, which is what you need when two
  devices touch the same lesson while offline.

### Progress rules (domain, not schema)

`state` only ever moves forward: `LOCKED → AVAILABLE → STARTED → COMPLETED`. A merge never
downgrades a completed lesson, which makes the conflict rule for this table trivial and safe:

> merge(`COMPLETED`, anything) = `COMPLETED`; otherwise the row with the later `updated_at` wins,
> ties broken by the higher `device_seq`.

Unlock is a pure function, so it is testable without a database:

```
locked(lesson) = lesson.order_index > 0 && previous_lesson.state != COMPLETED
```

A journey is available when its first lesson is unlocked. `UnlockRules` will be a pure Kotlin object
with a table-driven test, including the awkward cases: an empty journey, a gap in `order_index`, a
lesson completed out of order by a future sync, and a re-seed that renumbers lessons.

## 3. Lesson body format

A lesson body is an ordered list of typed blocks, stored as JSON in `body_am`, not Markdown:

```json
[{"type":"heading","text":"…"},
 {"type":"paragraph","text":"…"},
 {"type":"list","items":["…","…"]},
 {"type":"arabic","text":"…","note":"…"},
 {"type":"quote","text":"…","source":"…"}]
```

Reasons: no Markdown dependency, no parser to harden, and Ethiopic typography stays under our
control (block spacing, line height, no letter-spacing — which breaks Ethiopic shaping). The renderer
is a `when` over the block type, ~120 lines, and an unknown type renders as a paragraph rather than
crashing if you add one before the app updates.

Placeholder content ships with `is_placeholder = 1` and is **visible as such in the UI**: every
placeholder lesson and journey carries a small "ቦታ ያዥ / placeholder" chip. It cannot be mistaken for
reviewed material, in a screenshot or on a phone. No religious content is authored by this
project — see §7.

## 4. Content pipeline

One asset file, `learning/src/main/assets/learning/lessons.json`, with the same shape as the tables:

```json
{"contentVersion": 1,
 "journeys": [{"id":"j01","order":0,"titleAm":"…","lessons":[…]}]}
```

`ContentSeeder` runs once per content version, inside a single transaction:

1. validate — unique ids, contiguous `order`, at least one lesson per journey, every block has a
   known `type`, no empty text (a test asserts this on the real asset);
2. write content tables, bump `meta.content_version`;
3. leave `lesson_progress` untouched, and report orphans whose `lesson_id` no longer exists
   (they are kept, not deleted, until the user's progress can be reconciled).

This is the same shape the app already uses for `duas.json`: an asset parsed at startup, no network.
Because content lives in the database from day one, Phase 2's "download lessons" only changes where
the seeder's input comes from — the read path, the schema and the UI stay put.

## 5. Sync approach (designed now, built later)

```kotlin
interface SyncEngine {
    suspend fun push(pending: List<OutboxEntry>): PushResult
    suspend fun pull(since: Long?): PullResult
    suspend fun deleteAccount(userId: String)
}

class LocalOnlySyncEngine : SyncEngine   // returns NotConfigured, marks nothing as synced
```

* Writes go through `ProgressRepository` only. It writes the progress row **and** its outbox entry in
  one transaction, then asks the `SyncEngine` to flush if one is available. Today that is
  `LocalOnlySyncEngine`, so rows simply stay `synced_at = NULL`.
* A `SyncWorker` (WorkManager) draining the outbox is Phase 2 work. It is not needed to be correct
  today, and adding it later touches no screen.
* When a backend arrives: `push` upserts by `(user_id, entity_id)` guarded by `updated_at`, `pull`
  applies the merge rule in §2, and `deleteAccount` removes every row for that user plus the outbox.
  Ownership (`user_id` on every row) maps 1:1 onto a Row Level Security policy later, and the
  moderator-only story approval in Phase 3 becomes a server-side role check on the same identity —
  never a client-side flag.
* Account deletion is real from day one: `ProgressRepository.deleteAccount(userId)` deletes progress
  and outbox rows in one transaction and is covered by a test, so requirement 8 is not left to the
  phase that adds accounts.

## 6. Folder structure

```
learning/
  build.gradle.kts                        Android library, Room + KSP, Robolectric tests
  src/main/AndroidManifest.xml
  src/main/assets/learning/lessons.json   placeholder content, clearly marked
  src/main/java/com/hisnulmuslim/learning/
    LearningEntry.kt                      public API: the host calls this; nothing else is public
    LearningContainer.kt                  wiring: database, repository, seeder, sync engine
    data/
      db/LearningDatabase.kt              RoomDatabase, version 1, migrations
      db/Entities.kt                      JourneyEntity, LessonEntity, ProgressEntity, OutboxEntity
      db/JourneyDao.kt  LessonDao.kt  ProgressDao.kt  OutboxDao.kt
      content/ContentSeeder.kt            asset → database, validated, transactional
      content/LessonBlocks.kt             block model + JSON decoding
      model/Journey.kt  Lesson.kt  LessonState.kt  PathUiState.kt
      ProgressRepository.kt               the only write path; row + outbox in one transaction
      Session.kt                          current user id ("local" until accounts exist)
    domain/
      UnlockRules.kt                      pure: which lesson may be opened next
    sync/
      SyncEngine.kt  LocalOnlySyncEngine.kt
    ui/
      LearningTheme.kt                    typography/colours passed in by the host
      path/PathScreen.kt  PathViewModel.kt  JourneySection.kt  LessonRow.kt
      lesson/LessonScreen.kt  LessonBlocksView.kt  PlaceholderChip.kt
  src/test/java/com/hisnulmuslim/learning/
      UnlockRulesTest.kt  ContentSeederTest.kt  ProgressRepositoryTest.kt  LessonBlocksTest.kt
  src/test/screenshots/                   module baselines, same method as :app
```

Naming follows the app: `XxxScreen`, `XxxViewModel`, `XxxUiState`, no DI framework (a
`LearningContainer` constructed once and passed down, the way `BookViewModel` is today).

## 7. Content: what I will and will not write

* I will write **placeholder scaffolding only**: journey and lesson titles that say they are
  placeholders (`የመማሪያ ርዕስ (ቦታ ያዥ)`), body text that says the real text is coming
  (`ይህ ጽሑፍ በተገምጋሚ ይተካል።`), and structure that exercises the UI.
* I will not author duas, translations, explanations, quiz questions or religious statements. Those
  arrive from you, reviewed, and the seeder validates their shape but never their meaning.
* Every placeholder is flagged in the data (`is_placeholder`) and in the UI (a chip), so a build
  cannot silently ship scaffolding as if it were content.
* The existing 267 duas / 132 chapters asset is untouched by this module.

## 8. Build order

Phase 1, one feature per stop, each pushed to this branch and verified by CI (`Build APK` runs the
unit tests and `verifyRoborazziDebug`). Nothing is merged without your go-ahead.

| Step | What you get | What you can test |
| --- | --- | --- |
| **A. Skeleton + schema** | `:learning` compiles, Room database, entities, DAOs, seeder, `UnlockRules`, `ProgressRepository`, unit tests, placeholder asset. No UI yet. | `./gradlew :learning:testDebugUnitTest` — or judge the test names and the schema in the PR. |
| **B. Path + lesson reader** | `PathScreen` (journeys, lessons, locked/unlocked, progress), `LessonScreen` (block renderer, resume position, placeholder chip), `PathViewModel`, module screenshot baselines. | Previews and baselines in the PR; the module has no entry point in the app yet. |
| **C. Wire into Hisnul Muslim** | `:app` depends on `:learning`, `Routes.LEARN`, a home entry point, host typography/colours, app-level baselines. | On device: open the track, read a lesson, kill the app, come back to the same lesson. |
| **D. Quiz** | Question/option/attempt tables, quiz screen, explanations after each answer, unlock advances only on a pass. | Per the same rhythm. |

Phase 2 (offline downloads from a server, daily checklist and streaks) and Phase 3 are designed for
in §2/§5 but not started.

## 9. Testing and CI

* Unit: unlock rules (table-driven), block decoding (unknown type, empty text), seeder validation
  (duplicate ids, order gaps), repository transactions (row + outbox always written together),
  account deletion.
* Room tests run on an in-memory database under Robolectric, so they work in this sandbox and in CI.
* Screenshots: the module gets its own Roborazzi setup with the same "record in CI, commit the PNGs,
  verify afterwards" method already used for `:app`, so path and reader regressions show up as a
  pixel diff rather than a bug report.
* No JDK in this sandbox: I never run `./gradlew` here. Every gradle claim is verified by pushing
  and reading the CI result.

## 10. Risks and fallbacks

| Risk | Fallback |
| --- | --- |
| First KSP + Room build in CI fails on a version pair | Pin `room 2.6.1` + `ksp 1.9.24-1.0.20` (matching Kotlin 1.9.24). If KSP misbehaves, drop to hand-written `SQLiteOpenHelper` DAOs — same schema, no codegen, ~a day of the step-A budget. |
| Roborazzi in a second module needs plugin wiring | Apply the plugin per module; if it fights, ship step B with previews and add baselines in step C when the app hosts the screens. |
| Ethiopic fonts live in `:app` | The host passes `Typography`. If you prefer the module to be visually independent, we copy the four Noto Sans Ethiopic cuts into `learning/src/main/res/font` (+~1.2 MB). |
| Two Compose modules slow the build | The module compiles once; incremental builds stay separate. If it becomes a problem, the module can be built only in the CI job that needs it. |
| Scope creep from Phase 2/3 requirements | Phase 1 items are listed explicitly; anything else waits. Reminders need `work-runtime`, stories need accounts and moderation — both are Phase 2/3. |

## 11. Open questions before step A

1. **Placeholder scale**: 3 journeys × 3 lessons (9 stubs, quick to review), or the full 15-journey
   shape with 3 lessons each (45 stubs, so the path screen is tested at the real scale and we see
   how it scrolls)?
2. **Path visual**: plain numbered list (cheapest on low-end phones, fastest to build), or a
   per-journey accent colour and icon like our category cards (prettier, more code, more baselines)?
3. **Reader surface**: the app's frosted glass cards, or a flatter reading surface for the lesson
   body (fewer layers under the text, better on a 1 GB phone)?

Answer those three and I start with step A.
