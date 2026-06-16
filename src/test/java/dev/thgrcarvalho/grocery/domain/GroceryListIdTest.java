package dev.thgrcarvalho.grocery.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GroceryListIdTest {

    @Test
    void rejectsBlank() {
        assertThrows(IllegalArgumentException.class, () -> GroceryListId.of("  "));
    }

    @Test
    void rejectsNull() {
        assertThrows(NullPointerException.class, () -> GroceryListId.of(null));
    }

    @Test
    void stripsSurroundingWhitespace() {
        assertEquals("shopping", GroceryListId.of("  shopping  ").value());
    }

    @Test
    void toStringIsTheValue() {
        assertEquals("shopping", GroceryListId.of("shopping").toString());
    }
}
