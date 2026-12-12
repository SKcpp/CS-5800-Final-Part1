# 6. Refactoring summary

## v1 structure (before)

![class v1](uml/class-v1.svg)

PlantUML source: [`docs/uml/class-v1.puml`](uml/class-v1.puml)

## Before / after / benefit

| # | Before (v1) | After (v2) | Design / maintainability benefit |
|---|---|---|---|
| 1 | **God class.** `LibraryService` (308 lines) did storage, status rules, recommendations, statistics, exports, undo and file I/O. | `LibraryFacade` (one method per use case) delegates to small, focused classes for the domain, commands, events, recommendations, export and storage. | Single responsibility: each class has one reason to change. The biggest class is now the 150-line console. Reading "how is undo done?" means opening `CommandHistory` and `TitleChangeCommand`, not scrolling a 300-line file. |
| 2 | **Type codes.** `Title` had `String type` and fields that only applied to series; `"SERIES".equals(...)` appeared 9 times. | Abstract `Title` with `Movie` and `Series` subclasses. Differences (`logProgress`, `minutesWatched`, `sittingsLeft`) are polymorphic. Created via **Builder** and **Factory**. | Adding a new kind of title touches one factory `case` and one subclass. Invalid combinations (a movie with episodes) cannot be built. |
| 3 | **Status rules scattered.** Ten `if (status == …)` checks across four methods. | **State** classes: each status knows its legal transitions; illegal ones are refused by default. | All rules are in four small files that match the state diagram. A new status, such as ON_HOLD, is a new class, not edits in four places. |
| 4 | **Undo by copying everything.** Before each change, the whole library was deep-copied onto a stack, with a separate stack of description strings. | **Command** objects (`execute` / `undo` / `description`) with a per-title snapshot. `CommandHistory` records only successful commands. | Memory per undo step is one small snapshot instead of the whole library. The description travels with the change, so the two stacks cannot fall out of step. |
| 5 | **Manual saving.** `save()` was called by hand in five places. | `EventBus` (**Observer**) publishes an event after each change; `AutoSaveListener` saves. `MilestoneListener` was added without touching any business method. | Persistence can't be forgotten; new reactions to changes are plug-ins. |
| 6 | **Recommendation switch.** A 40-line `switch (mode)` inside the god class. | One **Strategy** class per mode, registered in a map. | Each algorithm is tested alone; a new mode is a new class plus one line of wiring. |
| 7 | **Duplicated export loops.** `exportCsv` and `exportMarkdown` repeated the file handling and loop. | `ReportExporter` **Template Method** with `CsvExporter` and `MarkdownExporter`. | File handling is written once; a new format only writes header and row. |
| 8 | **Storage inside business code.** Jackson and the file path lived in `LibraryService`, so tests could not avoid the disk. | `TitleRepository` interface with in-memory and JSON implementations; `TitleRecord` is the file format. | Unit tests run without files. Storage can change (e.g. to SQLite) without touching rules. Old v1 files still load (tested). |
| 9 | **Console switch.** `ConsoleApp.run()` was one switch with all prompts inline. | A `Map<String, Runnable>` of small handler methods plus a `TitleFormatter`. | Each menu option is a short method; adding an option is one line and one method. |
| 10 | **Hard-wired dependencies.** `new LibraryService(path)` created everything internally. | Constructor injection; `CineShelfApplication` is the single composition root. | Any collaborator can be swapped in tests (e.g. `LibraryFacadeTest` uses a fake event listener). |



More classes is the expected trade-off: each one is small and named after one idea, which is what
makes the code easier to change and explain.
