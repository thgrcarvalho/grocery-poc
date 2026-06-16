package dev.thgrcarvalho.grocery.application;

import dev.thgrcarvalho.grocery.domain.GroceryList;
import dev.thgrcarvalho.grocery.domain.GroceryListId;
import dev.thgrcarvalho.grocery.domain.GroceryListRepository;
import dev.thgrcarvalho.grocery.domain.Item;
import dev.thgrcarvalho.grocery.domain.ListAlreadyExistsException;
import dev.thgrcarvalho.grocery.domain.UnknownListException;

import java.util.List;
import java.util.Objects;

public final class GroceryService {

    private final GroceryListRepository lists;

    public GroceryService(GroceryListRepository lists) {
        this.lists = Objects.requireNonNull(lists, "lists");
    }

    public GroceryList create(GroceryListId id) {
        Objects.requireNonNull(id, "id");
        if (lists.findById(id).isPresent()) {
            throw new ListAlreadyExistsException(id);
        }
        GroceryList list = new GroceryList(id);
        lists.save(list);
        return list;
    }

    public void add(GroceryListId id, String item) {
        GroceryList list = require(id);
        list.add(item);
        lists.save(list);
    }

    public void remove(GroceryListId id, String item) {
        GroceryList list = require(id);
        list.remove(item);
        lists.save(list);
    }

    public void markDone(GroceryListId id, String item) {
        GroceryList list = require(id);
        list.markDone(item);
        lists.save(list);
    }

    public void undo(GroceryListId id) {
        GroceryList list = require(id);
        list.undo();
        lists.save(list);
    }

    public void redo(GroceryListId id) {
        GroceryList list = require(id);
        list.redo();
        lists.save(list);
    }

    public List<Item> listAll(GroceryListId id) {
        return require(id).listAll();
    }

    public GroceryList find(GroceryListId id) {
        return require(id);
    }

    private GroceryList require(GroceryListId id) {
        Objects.requireNonNull(id, "id");
        return lists.findById(id)
            .orElseThrow(() -> new UnknownListException(id));
    }
}
