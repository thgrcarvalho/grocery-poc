package dev.thgrcarvalho.grocery.domain;

import java.util.Objects;

public record GroceryListId(String value) {

    public GroceryListId {
        Objects.requireNonNull(value, "value");
        value = value.strip();
        if (value.isEmpty()) {
            throw new IllegalArgumentException("list id must not be blank");
        }
    }

    public static GroceryListId of(String value) {
        return new GroceryListId(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
