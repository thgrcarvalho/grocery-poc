package dev.thgrcarvalho.grocery.domain;

public final class NothingToUndoException extends GroceryListException {

    public NothingToUndoException() {
        super("there is no action to undo");
    }
}
