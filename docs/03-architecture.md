# 3. Architecture

## Style: layered monolith

CineShelf is a single Java process packaged as one jar. Inside it, code is split into layers.
Each layer only calls the layer below it, and the inner layers do not know about the outer ones.

![architecture](uml/architecture.svg)

PlantUML source: [`docs/uml/architecture.puml`](uml/architecture.puml)

All classes are in Java's default package (no `package` statements), so the layers below are a
design rule the classes follow rather than folders. The README lists which class is in which layer.

| Layer | Responsibility | Knows about |
|---|---|---|
| Console | `ConsoleApp`, `TitleFormatter`: read keyboard input and print results. No business rules. | application, domain (read-only) |
| Application | One method per use case (`LibraryFacade`); wires the object graph (`CineShelfApplication`). | everything below |
| Commands | Changes that can be undone (`Command`, `CommandHistory`, …). | domain, storage |
| Events | Publish/subscribe for "something changed": auto-save and milestones. | domain, storage |
| Recommendations | Ranking algorithms for "what should I watch?". | domain |
| Export | Report formats. | domain |
| Domain | Titles, the status rules (State) and how titles are built. **No I/O.** | nothing outside the domain |
| Storage | Where titles are kept (memory, JSON file). | domain |

## Key design decisions

1. **The facade is the only entry point to the core.** The console never touches repositories or
   commands, so a different front end needs only the facade's nine methods.
2. **Every change is a Command.** Undo needed a consistent "before" and "after"; making each
   change an object gave that for free.
3. **Persistence is a side effect of an event, not a step in business code.** Business methods do
   not call `save()`; the `AutoSaveListener` reacts to events. Forgetting to save is no longer possible.
4. **Status rules live in State classes.** Every "can I do this now?" rule is in one small class per
   status, instead of `if (status == …)` checks spread across the service.
5. **Constructor injection, wired in one place.** `CineShelfApplication.create` is the only code that
   names concrete classes. Tests build the facade with an in-memory repository and fake listeners.
6. **File format separated from the domain** (`TitleRecord`) so domain refactoring does not break
   saved data. v1 files load in v2.

## Request to response: how one action travels through the code

See [07-request-flow.md](07-request-flow.md) for a step-by-step walkthrough with a sequence diagram.
