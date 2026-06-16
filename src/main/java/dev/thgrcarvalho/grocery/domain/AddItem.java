package dev.thgrcarvalho.grocery.domain;

import java.util.Objects;

final class AddItem implements Command {

    private final ItemName name;

    AddItem(ItemName name) {
        this.name = Objects.requireNonNull(name, "name");
    }

    @Override
    public void execute(GroceryList list) {
        list.appendItem(new Item(name, false));
    }

    @Override
    public void undo(GroceryList list) {
        list.removeAt(list.indexOf(name));
    }
}
