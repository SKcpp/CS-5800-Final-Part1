# 2. Use cases

## Use case diagram

![use cases](uml/use-cases.svg)

PlantUML source: [`docs/uml/use-cases.puml`](uml/use-cases.puml)

Each use case is checked by an acceptance test in
`src/test/java/CineShelfAcceptanceTest.java`. Each test's display
name starts with the use case ID.

## UC1 Add title
- **Actor:** Viewer
- **Main flow:** 1. Viewer picks *Add title*. 2. Enters type, name, year and genres. 3. For a series, enters the episode count and minutes per episode; for a movie, its runtime. 4. The system assigns the next id, stores the title as PLANNED and shows `Added [id] Name (year)`.
- **Alternate flows:** The type is not movie/series, the name is blank, the runtime is ≤ 0, a series has 0 episodes, or a number is not numeric → an error message is shown and nothing is stored.
- **Postcondition:** The title is saved to disk and can be undone.

## UC2 Log progress
- **Main flow:** 1. Viewer enters a title id. 2. For a series the system asks how many episodes were watched. 3. The system updates progress: a movie becomes COMPLETED; a series becomes WATCHING, or COMPLETED when the last episode is reached (extra episodes are capped at the total). 4. Shows `Name -> STATUS (watched/total)`.
- **Alternate flows:** Unknown id; the title is DROPPED ("Resume it first"); the title is COMPLETED; episodes ≤ 0.

## UC3 Change status
- **Main flow:** Viewer enters an id and an action (start / drop / resume); the system applies the transition and shows the new status.
- **Rules:** start: PLANNED → WATCHING. drop: PLANNED or WATCHING → DROPPED. resume: DROPPED → WATCHING. Anything else is refused with `Cannot <action> <name> while it is <STATUS>`.

## UC4 Rate title
- **Main flow:** Viewer enters an id and a rating of 1–10; the system stores it and shows `Rated Name n/10`.
- **Alternate flows:** The rating is out of range; the title is still PLANNED ("Start watching X before rating it").

## UC5 Search library
- **Main flow:** Viewer enters a filter (blank, `genre:x`, `status:x`, `text:x`); the system lists matching titles in id order.
- **Alternate flows:** No match → `(no titles)`; unknown filter prefix → error.

## UC6 Get recommendation
- **Main flow:** Viewer picks a mode. For *quick*, the system also asks for the minutes available. It shows up to three suggestions, best first.
  - *continue*: WATCHING titles, fewest remaining sittings first.
  - *favorites*: PLANNED titles sharing the most genres with titles rated 8+, newest first on ties.
  - *quick*: PLANNED or WATCHING titles whose movie or episode fits the minutes, longest first.
- **Alternate flows:** Unknown mode; minutes ≤ 0; nothing suitable → "No suggestions right now."

## UC7 View stats
- Shows the total and counts per status, the average rating (or n/a) and total minutes watched (completed movies plus watched episodes × episode length).

## UC8 Export report
- **Main flow:** Viewer picks csv or md and a file path; the system writes the report and shows `Exported n titles to path`.
- **Alternate flows:** Unknown format; the file cannot be written.

## UC9 Undo last change
- **Main flow:** The system reverts the most recent successful change (add, progress, status or rating) and shows `Undid: <description>`. It can be repeated.
- **Alternate flows:** No changes left → "Nothing to undo". Failed actions are never recorded, so they cannot be undone.
