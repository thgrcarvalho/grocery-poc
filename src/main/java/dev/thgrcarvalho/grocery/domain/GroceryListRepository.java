package dev.thgrcarvalho.grocery.domain;

import java.util.Optional;

public interface GroceryListRepository {

    void save(GroceryList list);

    Optional<GroceryList> findById(GroceryListId id);
}
