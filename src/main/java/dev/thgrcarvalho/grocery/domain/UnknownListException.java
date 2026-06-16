package dev.thgrcarvalho.grocery.domain;

public final class UnknownListException extends GroceryListException {

    private final GroceryListId id;

    public UnknownListException(GroceryListId id) {
        super("no grocery list found with id " + id);
        this.id = id;
    }

    public GroceryListId id() {
        return id;
    }
}
