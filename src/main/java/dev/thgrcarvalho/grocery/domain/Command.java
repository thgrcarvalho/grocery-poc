package dev.thgrcarvalho.grocery.domain;

sealed interface Command permits AddItem, RemoveItem, MarkDone {

    void execute(GroceryList list);

    void undo(GroceryList list);
}
