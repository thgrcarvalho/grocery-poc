package dev.thgrcarvalho.grocery.domain;

import java.util.Objects;

final class RemoveItem implements Command {

    private final ItemName name;
    private Item removed;
    private int index;

    RemoveItem(ItemName name) {
        this.name = Objects.requireNonNull(name, "name");
    }

    @Override
    public void execute(GroceryList list) {
        this.index = list.indexOf(name);
        this.removed = list.removeAt(index);
    }

    @Override
    public void undo(GroceryList list) {
        list.insertItem(index, removed);
    }
}
