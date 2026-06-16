package dev.thgrcarvalho.grocery.domain;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GroceryListTest {

    @Test
    void newListIsEmpty() {
        assertTrue(newList().listAll().isEmpty());
    }

    @Test
    void addAppendsAnUndoneItem() {
        GroceryList list = newList();
        list.add("Milk");

        assertEquals(List.of("Milk"), names(list));
        assertFalse(done(list, "Milk"));
    }

    @Test
    void addPreservesInsertionOrder() {
        GroceryList list = newList();
        list.add("Milk");
        list.add("Eggs");
        list.add("Bread");

        assertEquals(List.of("Milk", "Eggs", "Bread"), names(list));
    }

    @Test
    void addRejectsDuplicate() {
        GroceryList list = newList();
        list.add("Milk");

        DuplicateItemException ex = assertThrows(DuplicateItemException.class, () -> list.add("Milk"));
        assertEquals(ItemName.of("Milk"), ex.name());
    }

    @Test
    void addTreatsItemNamesCaseInsensitively() {
        GroceryList list = newList();
        list.add("Milk");
        assertThrows(DuplicateItemException.class, () -> list.add("milk"));
    }

    @Test
    void removeDeletesTheItem() {
        GroceryList list = newList();
        list.add("Milk");
        list.add("Eggs");
        list.remove("Milk");

        assertEquals(List.of("Eggs"), names(list));
    }

    @Test
    void removeRejectsUnknownItem() {
        GroceryList list = newList();
        UnknownItemException ex = assertThrows(UnknownItemException.class, () -> list.remove("Milk"));
        assertEquals(ItemName.of("Milk"), ex.name());
    }

    @Test
    void markDoneMarksTheItem() {
        GroceryList list = newList();
        list.add("Milk");
        list.markDone("Milk");

        assertTrue(done(list, "Milk"));
    }

    @Test
    void markDoneRejectsUnknownItem() {
        GroceryList list = newList();
        assertThrows(UnknownItemException.class, () -> list.markDone("Milk"));
    }

    @Test
    void operationsAreCaseInsensitive() {
        GroceryList list = newList();
        list.add("Milk");
        list.markDone("MILK");
        assertTrue(done(list, "milk"));
        list.remove("mIlK");
        assertTrue(names(list).isEmpty());
    }

    @Test
    void listAllReturnsAnImmutableSnapshot() {
        GroceryList list = newList();
        list.add("Milk");
        List<Item> snapshot = list.listAll();
        assertThrows(UnsupportedOperationException.class, () -> snapshot.add(new Item(ItemName.of("Eggs"), false)));
    }

    @Test
    void undoOfAddRemovesTheItem() {
        GroceryList list = newList();
        list.add("Milk");
        list.undo();
        assertTrue(names(list).isEmpty());
    }

    @Test
    void undoOfRemoveRestoresItemAtSamePositionAndState() {
        GroceryList list = newList();
        list.add("Milk");
        list.add("Eggs");
        list.add("Bread");
        list.markDone("Eggs");
        list.remove("Eggs");

        list.undo();

        assertEquals(List.of("Milk", "Eggs", "Bread"), names(list));
        assertTrue(done(list, "Eggs"));
    }

    @Test
    void undoOfMarkDoneRestoresPreviousState() {
        GroceryList list = newList();
        list.add("Milk");
        list.markDone("Milk");
        list.undo();
        assertFalse(done(list, "Milk"));
    }

    @Test
    void redoReappliesAnUndoneAction() {
        GroceryList list = newList();
        list.add("Milk");
        list.undo();
        list.redo();
        assertEquals(List.of("Milk"), names(list));
    }

    @Test
    void aNewActionClearsTheRedoStack() {
        GroceryList list = newList();
        list.add("Milk");
        list.undo();
        list.add("Eggs");
        assertEquals(List.of("Eggs"), names(list));
        assertThrows(NothingToRedoException.class, list::redo);
    }

    @Test
    void undoOnEmptyHistoryThrows() {
        assertThrows(NothingToUndoException.class, newList()::undo);
    }

    @Test
    void redoWithNothingUndoneThrows() {
        assertThrows(NothingToRedoException.class, newList()::redo);
    }

    @Test
    void fullUndoThenFullRedoRestoresEveryStep() {
        GroceryList list = newList();
        list.add("Milk");
        list.add("Eggs");
        list.markDone("Milk");

        list.undo();
        list.undo();
        list.undo();
        assertTrue(names(list).isEmpty());

        list.redo();
        list.redo();
        list.redo();
        assertEquals(List.of("Milk", "Eggs"), names(list));
        assertTrue(done(list, "Milk"));
        assertFalse(done(list, "Eggs"));
    }

    @Test
    void repeatedMarkDoneUndoesOneStepAtATime() {
        GroceryList list = newList();
        list.add("Milk");
        list.markDone("Milk");
        list.markDone("Milk");

        list.undo();
        assertTrue(done(list, "Milk"));

        list.undo();
        assertFalse(done(list, "Milk"));
    }

    @Test
    void markDonePreservesTheStoredItemCasing() {
        GroceryList list = newList();
        list.add("Milk");
        list.markDone("MILK");

        assertEquals(List.of("Milk"), names(list));
        assertTrue(done(list, "Milk"));
    }

    @Test
    void redoOfRemoveReappliesAndRemainsUndoable() {
        GroceryList list = newList();
        list.add("Milk");
        list.add("Eggs");
        list.add("Bread");
        list.markDone("Eggs");
        list.remove("Eggs");

        list.undo();
        list.redo();
        assertEquals(List.of("Milk", "Bread"), names(list));

        list.undo();
        assertEquals(List.of("Milk", "Eggs", "Bread"), names(list));
        assertTrue(done(list, "Eggs"));
    }

    @Test
    void removingThenReAddingThenUndoingReversesTheReAddFirst() {
        GroceryList list = newList();
        list.add("Milk");
        list.markDone("Milk");
        list.remove("Milk");
        list.add("Milk");

        list.undo();
        assertTrue(names(list).isEmpty());

        list.undo();
        assertEquals(List.of("Milk"), names(list));
        assertTrue(done(list, "Milk"));
    }

    @Test
    void aRejectedActionLeavesTheHistoryUntouched() {
        GroceryList list = newList();
        list.add("Milk");
        assertThrows(DuplicateItemException.class, () -> list.add("Milk"));

        list.undo();
        assertTrue(names(list).isEmpty());
        assertThrows(NothingToUndoException.class, list::undo);
    }

    @Test
    void removeParticipatesInAFullUndoThenRedoTimeline() {
        GroceryList list = newList();
        list.add("Milk");
        list.add("Eggs");
        list.add("Bread");
        list.remove("Eggs");
        list.markDone("Bread");

        list.undo();
        list.undo();
        list.undo();
        list.undo();
        list.undo();
        assertTrue(names(list).isEmpty());

        list.redo();
        list.redo();
        list.redo();
        list.redo();
        list.redo();
        assertEquals(List.of("Milk", "Bread"), names(list));
        assertTrue(done(list, "Bread"));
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
