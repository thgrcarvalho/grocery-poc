package dev.thgrcarvalho.grocery.application;

import dev.thgrcarvalho.grocery.domain.GroceryListId;
import dev.thgrcarvalho.grocery.domain.Item;
import dev.thgrcarvalho.grocery.domain.ListAlreadyExistsException;
import dev.thgrcarvalho.grocery.domain.UnknownListException;
import dev.thgrcarvalho.grocery.infrastructure.InMemoryGroceryListRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GroceryServiceTest {

    private static final GroceryListId SHOPPING = GroceryListId.of("shopping");
    private static final GroceryListId PARTY = GroceryListId.of("party");

    private InMemoryGroceryListRepository repository;
    private GroceryService service;

    @BeforeEach
    void setUp() {
        repository = new InMemoryGroceryListRepository();
        service = new GroceryService(repository);
    }

    @Test
    void createsAnEmptyList() {
        service.create(SHOPPING);
        assertTrue(service.listAll(SHOPPING).isEmpty());
        assertTrue(repository.findById(SHOPPING).isPresent());
    }

    @Test
    void rejectsCreatingAListThatAlreadyExists() {
        service.create(SHOPPING);
        ListAlreadyExistsException ex = assertThrows(ListAlreadyExistsException.class, () -> service.create(SHOPPING));
        assertEquals(SHOPPING, ex.id());
    }

    @Test
    void addsItemsAndPersistsThroughTheRepository() {
        service.create(SHOPPING);
        service.add(SHOPPING, "Milk");
        service.add(SHOPPING, "Eggs");

        assertEquals(List.of("Milk", "Eggs"), names(service.listAll(SHOPPING)));
    }

    @Test
    void runsUndoAndRedoThroughTheService() {
        service.create(SHOPPING);
        service.add(SHOPPING, "Milk");
        service.add(SHOPPING, "Eggs");
        service.markDone(SHOPPING, "Milk");

        service.undo(SHOPPING);
        assertFalse(done(service.listAll(SHOPPING)));

        service.redo(SHOPPING);
        assertTrue(done(service.listAll(SHOPPING)));
    }

    @Test
    void removesItemsThroughTheService() {
        service.create(SHOPPING);
        service.add(SHOPPING, "Milk");
        service.add(SHOPPING, "Eggs");
        service.remove(SHOPPING, "Milk");

        assertEquals(List.of("Eggs"), names(service.listAll(SHOPPING)));
    }

    @Test
    void operatingOnAnUnknownListThrows() {
        UnknownListException ex = assertThrows(UnknownListException.class, () -> service.add(GroceryListId.of("ghost"), "Milk"));
        assertEquals(GroceryListId.of("ghost"), ex.id());
    }

    @Test
    void listsAreIndependent() {
        service.create(SHOPPING);
        service.create(PARTY);
        service.add(SHOPPING, "Milk");

        assertEquals(List.of("Milk"), names(service.listAll(SHOPPING)));
        assertTrue(service.listAll(PARTY).isEmpty());
    }

    private static List<String> names(List<Item> items) {
        return items.stream().map(item -> item.name().value()).toList();
    }

    private static boolean done(List<Item> items) {
        return items.stream()
            .filter(item -> item.name().value().equals("Milk"))
            .findFirst().orElseThrow().done();
    }
}
