package dev.thgrcarvalho.grocery.domain;

import java.util.Objects;

public record Item(ItemName name, boolean done) {

    public Item {
        Objects.requireNonNull(name, "name");
    }
}
