package dev.thgrcarvalho.grocery.domain;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Objects;

public final class GroceryList {

    private final GroceryListId id;
    private final List<Item> items = new ArrayList<>();
    private final Deque<Command> undoStack = new ArrayDeque<>();
    private final Deque<Command> redoStack = new ArrayDeque<>();

    public GroceryList(GroceryListId id) {
        this.id = Objects.requireNonNull(id, "id");
    }

    public GroceryListId id() {
        return id;
    }

    public void add(String name) {
        apply(new AddItem(ItemName.of(name)));
    }

    public void remove(String name) {
        apply(new RemoveItem(ItemName.of(name)));
    }

    public void markDone(String name) {
        apply(new MarkDone(ItemName.of(name)));
    }

    public void undo() {
        if (undoStack.isEmpty()) {
            throw new NothingToUndoException();
        }
        Command command = undoStack.peek();
        command.undo(this);
        undoStack.pop();
        redoStack.push(command);
    }

    public void redo() {
        if (redoStack.isEmpty()) {
            throw new NothingToRedoException();
        }
        Command command = redoStack.peek();
        command.execute(this);
        redoStack.pop();
        undoStack.push(command);
    }

    public List<Item> listAll() {
        return List.copyOf(items);
    }

    private void apply(Command command) {
        command.execute(this);
        undoStack.push(command);
        redoStack.clear();
    }

    void appendItem(Item item) {
        if (containsName(item.name())) {
            throw new DuplicateItemException(item.name());
        }
        items.add(item);
    }

    void insertItem(int index, Item item) {
        if (containsName(item.name())) {
            throw new DuplicateItemException(item.name());
        }
        items.add(index, item);
    }

    Item removeAt(int index) {
        return items.remove(index);
    }

    int indexOf(ItemName name) {
        Objects.requireNonNull(name, "name");
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).name().equals(name)) {
                return i;
            }
        }
        throw new UnknownItemException(name);
    }

    boolean doneState(ItemName name) {
        return items.get(indexOf(name)).done();
    }

    void setDone(ItemName name, boolean done) {
        int index = indexOf(name);
        items.set(index, new Item(items.get(index).name(), done));
    }

    private boolean containsName(ItemName name) {
        for (Item item : items) {
            if (item.name().equals(name)) {
                return true;
            }
        }
        return false;
    }
}
