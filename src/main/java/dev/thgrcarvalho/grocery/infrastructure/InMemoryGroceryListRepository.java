package dev.thgrcarvalho.grocery.infrastructure;

import dev.thgrcarvalho.grocery.domain.GroceryList;
import dev.thgrcarvalho.grocery.domain.GroceryListId;
import dev.thgrcarvalho.grocery.domain.GroceryListRepository;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class InMemoryGroceryListRepository implements GroceryListRepository {

    private final Map<GroceryListId, GroceryList> lists = new ConcurrentHashMap<>();

    @Override
    public void save(GroceryList list) {
        Objects.requireNonNull(list, "list");
        lists.put(list.id(), list);
    }

    @Override
    public Optional<GroceryList> findById(GroceryListId id) {
        Objects.requireNonNull(id, "id");
        return Optional.ofNullable(lists.get(id));
    }
}
