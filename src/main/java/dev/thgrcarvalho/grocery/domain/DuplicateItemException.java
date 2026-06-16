package dev.thgrcarvalho.grocery.domain;

public final class DuplicateItemException extends GroceryListException {

    private final ItemName name;

    public DuplicateItemException(ItemName name) {
        super("item is already on the list: " + name);
        this.name = name;
    }

    public ItemName name() {
        return name;
    }
}
