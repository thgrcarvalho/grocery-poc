package dev.thgrcarvalho.grocery.domain;

import java.util.Locale;
import java.util.Objects;

public record ItemName(String value) {

    public ItemName {
        Objects.requireNonNull(value, "value");
        value = value.strip();
        if (value.isEmpty()) {
            throw new IllegalArgumentException("item name must not be blank");
        }
    }

    public static ItemName of(String value) {
        return new ItemName(value);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof ItemName name && value.equalsIgnoreCase(name.value);
    }

    @Override
    public int hashCode() {
        return value.toLowerCase(Locale.ROOT).hashCode();
    }

    @Override
    public String toString() {
        return value;
    }
}
