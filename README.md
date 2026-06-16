# grocery-poc

OOAD exercise: a **grocery TODO list** with full **undo/redo**. You keep named lists, and on each one you add items, remove them, mark them done, and list them — and every one of those actions can be undone and redone, because each is modelled as a reversible **Command**.

Pure Java 21 + JUnit 5. No external dependencies.

## Caller API

```java
GroceryService groceries = new GroceryService(new InMemoryGroceryListRepository());
GroceryListId shopping = GroceryListId.of("shopping");

groceries.create(shopping);
groceries.add(shopping, "Milk");
groceries.add(shopping, "Eggs");
groceries.markDone(shopping, "Milk");
groceries.listAll(shopping);        // items now: Milk (done), Eggs

groceries.undo(shopping);           // undo mark-done → Milk no longer done
groceries.redo(shopping);           // redo mark-done → Milk done again
```

Adding a duplicate, or removing / marking an item that isn't on the list, is rejected before it touches the history. Creating a list whose id already exists is rejected too.

## Design

DDD-lite hexagonal layering. Dependencies point inward: `infrastructure → application → domain`, and `domain` depends on nothing.

```
dev.thgrcarvalho.grocery
├── domain/                          ← types, contracts, validation
│   ├── GroceryList                  (AGGREGATE root: id + items + undo/redo history)
│   ├── GroceryListId / ItemName / Item   (value objects)
│   ├── Command                      (package-private sealed: AddItem, RemoveItem, MarkDone)
│   ├── GroceryListRepository        (port)
│   └── GroceryListException         (sealed: DuplicateItem / UnknownItem / NothingToUndo /
│                                             NothingToRedo / UnknownList / ListAlreadyExists)
├── application/
│   └── GroceryService               (use cases: create a list, run operations, load → mutate → save)
└── infrastructure/
    └── InMemoryGroceryListRepository (Map-backed adapter)
```

### The aggregate owns the undo/redo

`GroceryList` is the **aggregate root**: it has an identity (`GroceryListId`) and owns both its items and its undo/redo history. The only way to change it is through its own methods, and the history can never be put into an inconsistent state from outside.

### Every change is a reversible Command

`add`, `remove`, and `markDone` don't mutate the list directly — each becomes a `Command` with `execute()` and `undo()`. `GroceryList` runs the command, pushes it onto the **undo stack**, and clears the **redo stack**. `undo()` pops the last command and reverses it (moving it to the redo stack); `redo()` re-executes it. That is the Command pattern doing exactly what it exists for: turning an action into an object you can replay or reverse.

Each command captures whatever it needs to reverse itself — a small dose of the Memento idea:

- `AddItem` — undo removes the item it added.
- `RemoveItem` — on execute it remembers the removed item **and its position**, so undo re-inserts it exactly where it was.
- `MarkDone` — on execute it remembers the item's **previous** done state, so undo restores it (not just "unmark").

### Validate before you record

A rejected action (`add` of a duplicate, `remove`/`markDone` of an unknown item) throws *before* the command is pushed onto the history, so the undo stack never holds a command that didn't happen. `undo()`/`redo()` use the same peek-then-commit ordering, so a failing reverse/replay would leave both stacks intact.

### The service orchestrates named lists

`GroceryService` is the use-case layer. It **creates** lists — insert-only, so re-using a `GroceryListId` is rejected with `ListAlreadyExistsException` rather than silently overwriting an existing list's contents — and for every operation it follows **load → mutate → save**: find the list (or `UnknownListException`), run the operation through the aggregate, and save it back. The `GroceryListRepository` **port** keeps storage out of the domain; `InMemoryGroceryListRepository` is the adapter, so swapping in a real store touches nothing else.

### Case-insensitive items

`ItemName` trims and compares case-insensitively, so `"Milk"` and `"milk"` are the same item — adding the second is a duplicate, and `markDone("MILK")` finds the item added as `"Milk"` (and leaves its original casing intact).

### Errors as API

The six domain failures share a **sealed** `GroceryListException` base and carry typed accessors (`name()` / `id()`): `DuplicateItemException`, `UnknownItemException`, `NothingToUndoException`, `NothingToRedoException`, `UnknownListException`, `ListAlreadyExistsException`. A caller can catch the category or switch it exhaustively. (A blank id or item name is rejected earlier, at value-object construction, with `IllegalArgumentException` — an argument error, kept separate from these domain-state failures.)

## Deferred (intentionally out of scope)

Quantities and categories, an explicit "unmark / reopen" operation (undo already reverts a mark), a persistent repository adapter (the shipped one is in-memory), a bounded history size, and branching (non-linear) undo histories — the history here is a single linear timeline per list, where a new action discards the redo stack.

## Build & test

```bash
./gradlew test
```

Requires JDK 21.

## Source

OOAD Challenges Round 2 — item 1, from [diegopacheco.github.io/tech-resources/java-resources.html](https://diegopacheco.github.io/tech-resources/java-resources.html).
