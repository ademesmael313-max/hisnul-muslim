#!/usr/bin/env python3
"""Lists the UI screenshots captured on the CI emulator in the job summary.

ScreenshotTourTest names each file `<state>-<light|dark>-<scale>x.png`, so the
inventory can be grouped by theme and font scale without guessing. The job
fails when nothing was captured at all or when the night-mode pass produced no
files, which would otherwise only show up as a missing artifact entry.
"""
import collections
import glob
import os
import sys

OUTPUT_DIR = "app/build/outputs/ui-screenshot"
THEME_ORDER = {"light": 0, "dark": 1}


def parse(path):
    """Returns (state, theme, scale) for a tour PNG, or None for other names."""
    stem = os.path.basename(path)[:-4]
    state_theme, sep, scale = stem.rpartition("-")
    state, sep2, theme = state_theme.rpartition("-")
    if not sep or not sep2 or theme not in THEME_ORDER or not state:
        return None
    return state, theme, scale


def main():
    parsed = [p for p in (parse(f) for f in sorted(glob.glob(os.path.join(OUTPUT_DIR, "*.png")))) if p]
    groups = collections.defaultdict(list)
    for state, theme, scale in parsed:
        groups[(theme, scale)].append(state)

    if not parsed:
        print(f"::error::No screenshots were captured in {OUTPUT_DIR}")
        return 1

    run_url = "{}/{}/actions/runs/{}#artifacts".format(
        os.environ.get("GITHUB_SERVER_URL", "https://github.com"),
        os.environ.get("GITHUB_REPOSITORY", ""),
        os.environ.get("GITHUB_RUN_ID", ""),
    )

    lines = [
        "## UI screenshots",
        "",
        f"{len(parsed)} PNGs captured on the emulator and uploaded as the "
        f"[`ui-screenshots`]({run_url}) artifact.",
        "",
        "| Theme | Font scale | Count | Screens |",
        "| --- | --- | --- | --- |",
    ]

    def sort_key(item):
        (theme, scale) = item[0]
        try:
            scale_value = float(scale.rstrip("x"))
        except ValueError:
            scale_value = 0.0
        return (THEME_ORDER[theme], scale_value, scale)

    for (theme, scale), states in sorted(groups.items(), key=sort_key):
        cells = ", ".join(f"`{state}`" for state in sorted(states))
        lines.append(f"| {theme.capitalize()} | {scale} | {len(states)} | {cells} |")

    lines += [
        "",
        "Each file is named `<screen>-<theme>-<scale>x.png`; the dark rows come "
        "from the night-mode pass (`cmd uimode night yes`).",
    ]
    summary = "\n".join(lines) + "\n"

    step_summary = os.environ.get("GITHUB_STEP_SUMMARY")
    if step_summary:
        with open(step_summary, "a", encoding="utf-8") as handle:
            handle.write(summary)
    else:
        print(summary)

    dark = [p for p in parsed if p[1] == "dark"]
    if not dark:
        print(
            "::error::The night-mode pass produced no screenshots; expected "
            f"files like {OUTPUT_DIR}/home-dark-1.0x.png"
        )
        return 1

    print(f"{len(parsed)} screenshots, {len(dark)} of them dark")
    return 0


if __name__ == "__main__":
    sys.exit(main())
