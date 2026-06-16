package dev.thgrcarvalho.grocery.domain;

public abstract sealed class GroceryListException extends RuntimeException
        permits DuplicateItemException, UnknownItemException, NothingToUndoException, NothingToRedoException,
                UnknownListException, ListAlreadyExistsException {

    protected GroceryListException(String message) {
        super(message);
    }
}
