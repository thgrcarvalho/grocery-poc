package dev.thgrcarvalho.grocery.domain;

public final class NothingToRedoException extends GroceryListException {

    public NothingToRedoException() {
        super("there is no action to redo");
    }
}
