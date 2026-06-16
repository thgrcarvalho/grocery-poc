package dev.thgrcarvalho.grocery.domain;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommandTest {

    @Test
    void addItemIsReversible() {
        GroceryList list = newList();
        Command command = new AddItem(ItemName.of("Milk"));

        command.execute(list);
        assertEquals(List.of("Milk"), names(list));

        command.undo(list);
        assertTrue(names(list).isEmpty());
    }

    @Test
    void removeItemRestoresPositionOnUndo() {
        GroceryList list = newList();
        list.add("Milk");
        list.add("Eggs");
        list.add("Bread");
        Command command = new RemoveItem(ItemName.of("Eggs"));

        command.execute(list);
        assertEquals(List.of("Milk", "Bread"), names(list));

        command.undo(list);
        assertEquals(List.of("Milk", "Eggs", "Bread"), names(list));
    }

    @Test
    void markDoneRestoresPreviousStateOnUndo() {
        GroceryList list = newList();
        list.add("Milk");
        Command command = new MarkDone(ItemName.of("Milk"));

        command.execute(list);
        assertTrue(done(list, "Milk"));

        command.undo(list);
        assertFalse(done(list, "Milk"));
    }

    private static GroceryList newList() {
        return new GroceryList(GroceryListId.of("shopping"));
    }

    private static List<String> names(GroceryList list) {
        return list.listAll().stream().map(item -> item.name().value()).toList();
    }

    private static boolean done(GroceryList list, String name) {
        return list.listAll().stream()
            .filter(item -> item.name().equals(ItemName.of(name)))
            .findFirst().orElseThrow().done();
    }
}
