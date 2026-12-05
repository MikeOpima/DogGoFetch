package org.example.doggofetch.tables;

import org.example.doggofetch.TestDatabase;
import org.example.doggofetch.pojo.Category;
import org.example.doggofetch.pojo.Product;
import org.example.doggofetch.pojo.Supplier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SupplierTableTest {
    private final SupplierTable suppliers = SupplierTable.getInstance();

    @BeforeEach
    void setUp() throws Exception {
        TestDatabase.fresh();
        suppliers.createSupplier(new Supplier(0, "Fasteners Co.", "456 Bolt Ave", "Cleveland", "OH",
                "44114", "+1-216-555-1002", "sales@fastenersco.com"));
    }

    @Test
    void cityAndProvinceAreNotSwapped() {
        Supplier s = suppliers.getAllSuppliers().get(0);
        assertEquals("Cleveland", s.getCity());
        assertEquals("OH", s.getProvince());
        assertTrue(s.getId() > 0);
    }

    @Test
    void listingTwiceDoesNotDuplicate() {
        suppliers.getAllSuppliers();
        assertEquals(1, suppliers.getAllSuppliers().size());
        assertEquals(1, suppliers.getSuppliers().size());
    }

    @Test
    void updateIsSaved() {
        Supplier s = suppliers.getAllSuppliers().get(0);
        s.setPhone("+1-216-555-9999");
        suppliers.updateSupplier(s);
        assertEquals("+1-216-555-9999", suppliers.getSupplier(s.getId()).getPhone());
    }

    @Test
    void supplierWithProductsCannotBeDeleted() {
        int supplierId = suppliers.getAllSuppliers().get(0).getId();
        CategoryTable.getInstance().createCategory(new Category(0, "Fasteners - Hardware"));
        int categoryId = CategoryTable.getInstance().getAllCategory().get(0).getId();
        ProductTable.getInstance().createProduct(new Product(0, "Nails (Box)", 1003, 120, "Aisle 1", supplierId, categoryId));

        assertEquals(1, suppliers.getSupplierProductCount(supplierId));
        assertFalse(suppliers.deleteSupplier(supplierId), "foreign key should block the delete");
        assertNotNull(suppliers.getSupplier(supplierId));
    }

    @Test
    void supplierWithoutProductsCanBeDeleted() {
        int supplierId = suppliers.getAllSuppliers().get(0).getId();
        assertTrue(suppliers.deleteSupplier(supplierId));
        assertTrue(suppliers.getAllSuppliers().isEmpty());
    }
}
