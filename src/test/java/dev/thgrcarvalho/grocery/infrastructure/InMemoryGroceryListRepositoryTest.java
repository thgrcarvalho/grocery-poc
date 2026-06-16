package dev.thgrcarvalho.grocery.infrastructure;

import dev.thgrcarvalho.grocery.domain.GroceryList;
import dev.thgrcarvalho.grocery.domain.GroceryListId;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryGroceryListRepositoryTest {

    private static final GroceryListId SHOPPING = GroceryListId.of("shopping");

    @Test
    void savedListIsFoundById() {
        InMemoryGroceryListRepository repository = new InMemoryGroceryListRepository();
        GroceryList list = new GroceryList(SHOPPING);
        list.add("Milk");
        repository.save(list);

        GroceryList found = repository.findById(SHOPPING).orElseThrow();
        assertEquals(SHOPPING, found.id());
        assertEquals(1, found.listAll().size());
    }

    @Test
    void findByIdIsEmptyForUnknownId() {
        InMemoryGroceryListRepository repository = new InMemoryGroceryListRepository();
        assertTrue(repository.findById(GroceryListId.of("nope")).isEmpty());
    }

    @Test
    void saveOverwritesTheListWithTheSameId() {
        InMemoryGroceryListRepository repository = new InMemoryGroceryListRepository();
        GroceryList list = new GroceryList(SHOPPING);
        repository.save(list);
        list.add("Milk");
        repository.save(list);

        assertEquals(1, repository.findById(SHOPPING).orElseThrow().listAll().size());
    }
}
