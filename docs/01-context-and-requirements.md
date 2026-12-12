# 1. Project context and requirements

## Context

People who watch a lot of movies and TV lose track of what they meant to watch, which episode they
were on, and what they actually enjoyed. Streaming apps track only their own catalogue, so a
watchlist split across Netflix, Max, Apple TV and the cinema ends up in notes apps and memory.

**CineShelf** is a personal, offline library for one user on one computer. It records every movie
and series the user plans to watch, is watching, has finished or has given up on. It also answers the
everyday question "what should I watch tonight?"

It is deliberately a **monolith**: one process, one deployable jar, one local data file. There is
one user, no network dependency and nothing to scale, so splitting it into services would add
complexity without any benefit (see [03-architecture.md](03-architecture.md)).

## Functional requirements

| ID | Requirement | Use case |
|---|---|---|
| FR1 | Add a movie (name, year, genres, runtime) or a series (name, year, genres, episode count, minutes per episode). Invalid input is rejected with a clear message. | UC1 |
| FR2 | Log progress: watching a movie completes it; logging episodes of a series moves it to WATCHING and completes it after the last episode. | UC2 |
| FR3 | Change status by hand: start, drop or resume, following fixed rules (e.g. a dropped title must be resumed before more progress). | UC3 |
| FR4 | Rate a title 1–10, only after starting it. | UC4 |
| FR5 | List the library, or filter by genre, status or text in the name. | UC5 |
| FR6 | Recommend up to three titles using one of three modes: *continue* (closest to finishing), *favorites* (genres the user rated 8+), *quick* (fits the minutes available). | UC6 |
| FR7 | Show statistics: count per status, average rating, total minutes watched. | UC7 |
| FR8 | Export the library as CSV or as a Markdown table. | UC8 |
| FR9 | Undo the most recent change, repeatedly, newest first. | UC9 |
| FR10 | Save automatically after every change and reload on start. | all |

## Non-functional requirements

| ID | Requirement | How it is met |
|---|---|---|
| NFR1 | **Single deployable**: runs with `java -jar cineshelf.jar`, Java 21, no server or database | Maven Shade builds one fat jar; data is a JSON file |
| NFR2 | **Durability**: no change is lost if the app is closed | `AutoSaveListener` writes after every successful change |
| NFR3 | **Extensibility**: new recommendation modes, export formats and title types are added without editing existing logic | Strategy, Template Method, Factory, Observer |
| NFR4 | **Testability**: business rules testable without files or console | Repository interface with an in-memory version; facade independent of the UI |
| NFR5 | **Backward compatibility**: library files written by v1 still load | `TitleRecord` keeps the v1 JSON shape (tested) |
| NFR6 | **Usability**: every error tells the user what to do next ("Severance is dropped. Resume it first") | Messages come from the State objects and builder |
