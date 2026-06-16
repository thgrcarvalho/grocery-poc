package dev.thgrcarvalho.grocery.domain;

public final class ListAlreadyExistsException extends GroceryListException {

    private final GroceryListId id;

    public ListAlreadyExistsException(GroceryListId id) {
        super("a grocery list already exists with id " + id);
        this.id = id;
    }

    public GroceryListId id() {
        return id;
    }
}
