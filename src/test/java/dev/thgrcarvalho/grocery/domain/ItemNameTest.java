package dev.thgrcarvalho.grocery.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ItemNameTest {

    @Test
    void rejectsBlank() {
        assertThrows(IllegalArgumentException.class, () -> ItemName.of("   "));
    }

    @Test
    void rejectsNull() {
        assertThrows(NullPointerException.class, () -> ItemName.of(null));
    }

    @Test
    void stripsSurroundingWhitespace() {
        assertEquals("Milk", ItemName.of("  Milk  ").value());
    }

    @Test
    void equalsAndHashCodeIgnoreCase() {
        assertEquals(ItemName.of("Milk"), ItemName.of("milk"));
        assertEquals(ItemName.of("Milk").hashCode(), ItemName.of("MILK").hashCode());
    }

    @Test
    void distinctNamesAreNotEqual() {
        assertNotEquals(ItemName.of("Milk"), ItemName.of("Eggs"));
    }

    @Test
    void toStringIsTheValue() {
        assertEquals("Olive Oil", ItemName.of("Olive Oil").toString());
    }
}
