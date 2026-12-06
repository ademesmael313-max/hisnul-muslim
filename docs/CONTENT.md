# Content notes, provenance and how to correct a translation

## What ships

`app/src/main/assets/data/hisnul_muslim_am.json` — one JSON document, read once at
startup:

```json
{
  "schemaVersion": 1,
  "categories": [{ "id": "daily", "title": "የዕለት ተዕለት ዚክር", "icon": "WbSunny" }],
  "chapters": [
    {
      "id": 27,
      "title": "የጠዋትና የማታ ዚክር",
      "categoryId": "daily",
      "order": 1,
      "duas": [
        { "id": 75, "arabic": "…", "amharic": "…", "repeat": 1 }
      ]
    }
  ]
}
```

Coverage: **132 chapters, 267 duas, 14 categories.** Dua id `267` is a narration about
etiquette and therefore has no Arabic text in the source; the app hides the Arabic block
for entries like that automatically.

## Provenance

| Part | Source |
|---|---|
| Arabic text, chapter order, repeat counts | *Fortress of the Muslim* English/Arabic JSON export (hisnmuslim.com dataset) |
| Chapter titles, category names, UI | Written for this project |
| Amharic meaning of each dua | Written for this project, in `tools/translations/part*.json` |

The Amharic text is a **meaning-based translation**, not a literal one: parenthetical
clarifications, transliterated formulas (e.g. ሰይይዱል ኢስቲግፋር) and short explanatory notes
are kept in brackets so the reader can recognise the original. Where the source contains a
long virtue/commentary note, the note is summarised instead of copied.

## Correcting a translation (fast path)

1. Open `tools/translations/part*.json` and find the dua id (ids are the numbers shown in
   the JSON, 1–267).
2. Rewrite the string. Keep it valid JSON — Amharic quotation marks `« »` are safer than
   escaped double quotes.
3. Regenerate and check:
   ```bash
   python3 tools/build_asset.py          # uses tools/source/en.json
   python3 tools/validate_asset.py
   ```
4. Commit both the translation file and the regenerated asset.

If you only have the APK source and not the original dataset, edit
`app/src/main/assets/data/hisnul_muslim_am.json` directly and run
`python3 tools/validate_asset.py`.

## Importing a translation from a file

`tools/import_translation.py` takes an Amharic source you have the right to use and aligns
it to the book by **Arabic text**, so it does not matter if the chapter numbering or the
order differs.

```bash
# dry run: writes tools/import-report.md with matches, scores and leftovers
python3 tools/import_translation.py path/to/source.docx

# accept the matches (writes tools/translations/imported.json)
python3 tools/import_translation.py path/to/source.docx --apply
python3 tools/build_asset.py && python3 tools/validate_asset.py
```

Accepted formats:

| Format | How entries are found |
|---|---|
| `.json` | objects with `arabic`/`amharic` keys, or a `{"duaId": "text"}` map |
| `.csv` / `.tsv` | `arabic` and `amharic` columns (header optional) |
| `.docx` | Arabic paragraph followed by its Ethiopic paragraph |
| `.pdf` | same, per extracted line (`pip install pypdf`) |
| `.txt` / `.md` | same as above |

**Chapter markers.** A line like `12. የአዛን ዚክሮች` (or `## 12`) switches the importer to
chapter 12: the Amharic paragraphs that follow are aligned, in order, to that chapter's duas.
This means a typist can type **only the Amharic**, chapter by chapter, straight out of a
printed book and ignore the Arabic entirely (`import-self-test` covers this path). Blank lines
separate duas; a blank line never breaks an "Arabic paragraph then Amharic paragraph" pair.

Matching is conservative: chapter markers first, then exact Arabic match, then a similarity
match that must beat the runner-up by a margin, then a long-prefix match. Anything doubtful is left in the
"unmatched" list of the report instead of overwriting a translation. `imported.json` is
applied **last** by `build_asset.py`, so imported wording wins over `part*.json`; delete the
file to fall back to the previous wording. `python3 tools/selftest_import.py` exercises the
importer and runs in CI.

> Only import text you own or are licensed to use. Copying the translation out of somebody
> else's published app (for example by extracting its APK) is a copyright problem.

### Pronunciation (አነባበብ)

Some printed editions put an Amharic-script reading of the Arabic under the translation. Those
go in `tools/translations/transliteration.json`, keyed by dua id, and are merged into the asset
as an optional `transliteration` field:

```json
{ "75": "አልሏሁ ላኢላህ ኢልላ ሁወል ሐይዩል ቀይዩም፣ …" }
```

* Only duas listed there get the field, so it can be filled in chapter by chapter.
* The text must be Ethiopic script — `tools/validate_asset.py` fails the build otherwise.
* Readers can hide it in *Configurations → ንባብ → የአነባበብ ጽሑፍ አሳይ*; it is searched along with
  the translation and copied/shared between the Arabic and the Amharic.

Current coverage: **185 of 267** duas have a pronunciation. The wording of the printed edition has
been imported in four batches — chapter 1 of the book, the ሶላት and virtue chapters, the ዚክር
chapters, and now the chapters from *ከሰላት ቡሃላ* up to *ዕዳ* (135 duas in 89 chapters); the chapters in
the table below are done, the rest still carry our own translation —
[`printed-coverage.md`](printed-coverage.md) lists the 45 duas that are still ours. Chapters
completed so far:

| Chapters | Duas | What |
| --- | --- | --- |
| 1 (*የጠዋትና የማታ ዚክር*) | 23 of 24 | translation + pronunciation |
| 9, 12, 13, 14 (*ውዱእ, መስጊድ, አዛን መልሶ መስጠት*) | 6 of 6 | translation + pronunciation |
| 15–24, 32, 33 (*ሶላት* — ኢስቲፍታሕ, ሩኩዕ, ሱጁድ, ተሸሁድ, ሰላዋት, ቁኑት) | 40 of 48 | translation + pronunciation (37 of the 40 have both) |
| 107, 130 (*ሰላዋትን ማበረታታት, የተስቢሕ ልዕልና*) | 17 of 17 | translation (hadith wording), pronunciation for the 5 that print one |
| 128 (*ከሰይጣን መጠበቅ*) | 1 of 1 | translation + pronunciation |
| batch 4 — chapters 2–7, 10, 11, 25, 26, 28–31, 34–41, 43–52, 61–68, 70, 71, 73–79, 81–85, 87–99, 103, 105, 106, 108, 110–123, 126, 127, 129, 131 | 135 of 139 | translation, pronunciation where the book prints one |

### Working from a scanned book

A PDF made of page images has no text layer — `python3 tools/import_translation.py book.pdf`
will report `no Amharic text found`. Options, in order of preference:

1. Get a text-based file (Word export, or a PDF where text can be selected).
2. Type the Amharic chapter by chapter, copying the chapter heading from the book's ማውጫ:
   ```text
   1. ከእንቅልፍ ሲነሳ የሚልቸው ዚክሮች
   «…» የመጀመሪያው ዱዓ ትርጉም …

   «…» ሁለተኛው ዱዓ ትርጉም …
   ```
   The importer pairs the paragraphs with the duas of chapter 1 in order.
3. Run OCR with an Amharic model (e.g. Tesseract `amh`), then feed the output to the importer.
   Check a few pages by eye first: Ethiopic OCR on low-resolution scans makes syllable errors.

## Rebuilding the asset from scratch

The English/Arabic dataset ships in `tools/source/en.json` (one JSON object with an
`English` array; each chapter has `ID`, `TITLE`, `TEXT[]`, and each dua has `ID`,
`ARABIC_TEXT`, `TRANSLATED_TEXT`, `REPEAT`). To use a newer export, pass its path:

```bash
python3 tools/build_asset.py /path/to/en.json
```

The script refuses to run if a chapter in `tools/categories.json` is unknown, if a
translation is missing, or if two translation files define the same dua id — so a partial
edit cannot silently ship a gap.

## Review checklist before publishing

- [ ] Arabic text has not been altered (compare with the source dataset / a printed copy).
- [ ] Repeat counts (3×, 7×, 33×, 100× …) still match the Arabic note.
- [ ] Amharic reviewed by a qualified scholar, especially theological terms
      (ሺርክ, ተውባ, ዱዓ, ሰላት, አል-ሙቀድድም, አስ-ሰመድ …).
- [ ] Chapter titles read naturally in Amharic.
- [ ] `python3 tools/validate_asset.py` prints `Asset OK`.
