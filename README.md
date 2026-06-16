# grocery-poc

OOAD exercise: a **grocery TODO list** with full **undo/redo**. You add items, remove them, mark them done, and list them — and every one of those actions can be undone and redone, because each is modelled as a reversible **Command**.

Pure Java 21 + JUnit 5. No external dependencies.

## Caller API

```java
GroceryList list = new GroceryList();

list.add("Milk");
list.add("Eggs");
list.markDone("Milk");
list.listAll();        // items now: Milk (done), Eggs

list.undo();           // undo mark-done → Milk no longer done
list.undo();           // undo add Eggs  → just Milk
list.redo();           // redo add Eggs  → Milk, Eggs again
```

Adding a duplicate, or removing / marking an item that isn't on the list, is rejected before it touches the history.

## Design

### A single domain layer — on purpose

Unlike the other PoCs in this set, `grocery-poc` has **no application or infrastructure layer**. The challenge has no persistence, IO, or cross-aggregate orchestration to model — it is a pure behavioural exercise (the Command pattern + an undo/redo history). So a single self-contained domain aggregate is the honest shape; a service or repository here would be ceremony, not design.

```
dev.thgrcarvalho.grocery.domain
├── GroceryList                  (the aggregate: items + undo/redo history; public API)
├── Item                         (value object: name + done flag)
├── ItemName                     (value object: non-blank, case-insensitive)
├── Command                      (package-private sealed: AddItem, RemoveItem, MarkDone)
└── GroceryListException         (sealed: DuplicateItem / UnknownItem / NothingToUndo / NothingToRedo)
```

### Every change is a reversible Command

`add`, `remove`, and `markDone` don't mutate the list directly — each becomes a `Command` with `execute()` and `undo()`. `GroceryList` runs the command, pushes it onto the **undo stack**, and clears the **redo stack**. `undo()` pops the last command and reverses it (moving it to the redo stack); `redo()` re-executes it. That is the Command pattern doing exactly what it exists for: turning an action into an object you can replay or reverse.

Each command captures whatever it needs to reverse itself — a small dose of the Memento idea:

- `AddItem` — undo removes the item it added.
- `RemoveItem` — on execute it remembers the removed item **and its position**, so undo re-inserts it exactly where it was.
- `MarkDone` — on execute it remembers the item's **previous** done state, so undo restores it (not just "unmark").

### Validate before you record

A rejected action (`add` of a duplicate, `remove`/`markDone` of an unknown item) throws *before* the command is pushed onto the history. The undo stack therefore never holds a command that didn't actually happen — the same all-or-nothing discipline the other PoCs use, applied to the history itself.

### Case-insensitive items

`ItemName` trims and compares case-insensitively, so `"Milk"` and `"milk"` are the same item — adding the second is a duplicate, and `markDone("MILK")` finds the item added as `"Milk"`.

### Errors as API

The four domain failures share a **sealed** `GroceryListException` base and carry typed accessors (`name()`): `DuplicateItemException`, `UnknownItemException`, `NothingToUndoException`, `NothingToRedoException`. A caller can catch the category or switch it exhaustively. (A blank item name is rejected earlier, at `ItemName` construction, with `IllegalArgumentException` — an argument error, kept separate from these domain-state failures.)

## Deferred (intentionally out of scope)

Quantities and categories, an explicit "unmark / reopen" operation (undo already reverts a mark), persistence and multiple named lists, a bounded history size, and branching (non-linear) undo histories — the history here is a single linear timeline, where a new action discards the redo stack.

## Build & test

```bash
./gradlew test
```

Requires JDK 21.

## Source

OOAD Challenges Round 2 — item 1, from [diegopacheco.github.io/tech-resources/java-resources.html](https://diegopacheco.github.io/tech-resources/java-resources.html).
