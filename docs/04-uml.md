# 4. UML diagrams

All diagrams are PlantUML (`.puml` files in `docs/uml/`), shown here as rendered SVG images. They describe the **refactored (v2)** code; the v1
structure is shown in [06-refactoring.md](06-refactoring.md).

## 4.1 Domain model: Title hierarchy, Builder, Factory and State

![class domain](uml/class-domain.svg)

PlantUML source: [`docs/uml/class-domain.puml`](uml/class-domain.puml)

## 4.2 State machine for a title's watch status

![state watch status](uml/state-watch-status.svg)

PlantUML source: [`docs/uml/state-watch-status.puml`](uml/state-watch-status.puml)

## 4.3 Application layer: Facade, Command, Observer, Strategy, Template Method, plus the repository

![class application](uml/class-application.svg)

PlantUML source: [`docs/uml/class-application.puml`](uml/class-application.puml)

## 4.4 Sequence: log progress on a series (request to response)

![seq log progress](uml/seq-log-progress.svg)

PlantUML source: [`docs/uml/seq-log-progress.puml`](uml/seq-log-progress.puml)

## 4.5 Sequence: undo

![seq undo](uml/seq-undo.svg)

PlantUML source: [`docs/uml/seq-undo.puml`](uml/seq-undo.puml)
