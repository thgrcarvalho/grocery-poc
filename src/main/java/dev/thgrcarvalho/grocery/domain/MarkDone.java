package dev.thgrcarvalho.grocery.domain;

import java.util.Objects;

final class MarkDone implements Command {

    private final ItemName name;
    private boolean previousDone;

    MarkDone(ItemName name) {
        this.name = Objects.requireNonNull(name, "name");
    }

    @Override
    public void execute(GroceryList list) {
        this.previousDone = list.doneState(name);
        list.setDone(name, true);
    }

    @Override
    public void undo(GroceryList list) {
        list.setDone(name, previousDone);
    }
}
