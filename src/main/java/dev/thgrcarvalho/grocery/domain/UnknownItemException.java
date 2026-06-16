package dev.thgrcarvalho.grocery.domain;

public final class UnknownItemException extends GroceryListException {

    private final ItemName name;

    public UnknownItemException(ItemName name) {
        super("no such item on the list: " + name);
        this.name = name;
    }

    public ItemName name() {
        return name;
    }
}
