package org.example.doggofetch.pojo;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Regression test: Product and Category used to declare a second private id that was never set,
 * so getId() returned 0 and Edit/Remove Product silently did nothing.
 */
class IdTest {

    @Test
    void productKeepsItsId() {
        Product p = new Product(7, "Laptop", 1005, 15, "Aisle 3", 6, 5);
        assertEquals(7, p.getId());
        p.setId(11);
        assertEquals(11, p.getId());
    }

    @Test
    void categoryKeepsItsId() {
        assertEquals(4, new Category(4, "Electronics").getId());
    }

    @Test
    void supplierKeepsItsId() {
        assertEquals(9, new Supplier(9, "Bulk", "a", "b", "ON", "x", "y", "z").getId());
    }

    @Test
    void userRoleDecidesAdmin() {
        assertTrue(new User(1, "admin1", "A", "B", "pw", "Admin").isAdmin());
        assertTrue(new User(2, "boss", "A", "B", "pw", "admin").isAdmin());
        assertFalse(new User(3, "kat", "K", "K", "pw", "Staff").isAdmin());
        assertFalse(new User(4, "x", "X", "X", "pw", null).isAdmin());
    }
}
