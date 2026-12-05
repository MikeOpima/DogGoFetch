package org.example.doggofetch;

import org.example.doggofetch.pojo.Category;
import org.example.doggofetch.pojo.Product;
import org.example.doggofetch.pojo.Supplier;
import org.example.doggofetch.tables.CategoryTable;
import org.example.doggofetch.tables.ProductTable;
import org.example.doggofetch.tables.SupplierTable;
import org.example.doggofetch.tables.UserTable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SampleDataTest {

    @BeforeEach
    void setUp() throws Exception {
        TestDatabase.fresh();
    }

    private static Map<Integer, String> supplierNames() {
        Map<Integer, String> m = new HashMap<>();
        for (Supplier s : SupplierTable.getInstance().getAllSuppliers()) m.put(s.getId(), s.getName());
        return m;
    }

    private static Map<Integer, String> categoryNames() {
        Map<Integer, String> m = new HashMap<>();
        for (Category c : CategoryTable.getInstance().getAllCategory()) m.put(c.getId(), c.getName());
        return m;
    }

    private static Product byName(String name) {
        return ProductTable.getInstance().getAllProducts().stream()
                .filter(p -> p.getName().equals(name)).findFirst().orElseThrow();
    }

    @Test
    void seedsAnEmptyDatabaseOnce() {
        assertTrue(ConfigAddSampleData.seedIfEmpty());
        assertEquals(8, CategoryTable.getInstance().getAllCategory().size());
        assertEquals(11, SupplierTable.getInstance().getAllSuppliers().size());
        assertEquals(9, ProductTable.getInstance().getAllProducts().size());
        assertNotNull(UserTable.getInstance().authenticate("admin1", "can123"));

        assertFalse(ConfigAddSampleData.seedIfEmpty(), "second run must not add duplicates");
        assertEquals(9, ProductTable.getInstance().getAllProducts().size());
    }

    @Test
    void sampleProductsHaveMatchingSuppliersAndCategories() {
        ConfigAddSampleData.seedIfEmpty();
        Map<Integer, String> suppliers = supplierNames(), categories = categoryNames();
        Product laptop = byName("Laptop");
        assertEquals("TechSource Ltd.", suppliers.get(laptop.getSupplier()));
        assertEquals("Electronics - Fragile", categories.get(laptop.getCategory()));
        Product nails = byName("Nails (Box)");
        assertEquals("Fasteners Co.", suppliers.get(nails.getSupplier()));
        assertEquals("Fasteners - Hardware", categories.get(nails.getCategory()));
    }

    @Test
    void oldSampleDataIsCorrectedButUserChangesAreKept() {
        // recreate the pre-Dec-2026 sample data: everything on "Global Something", wrong categories
        CategoryTable cats = CategoryTable.getInstance();
        for (String c : new String[]{"Fasteners - Hardware", "Equipment - Heavy", "Equipment - Light", "Electronics",
                "Electronics - Fragile", "Tools", "Packaging Materials", "Structure Metal"}) {
            cats.createCategory(new Category(0, c));
        }
        SupplierTable sups = SupplierTable.getInstance();
        sups.createSupplier(new Supplier(0, "Global Something", "123 main", "Windsor", "ON", "465468685", "65465465", "slkd@lskdjls.com"));
        sups.createSupplier(new Supplier(0, "TechSource Ltd.", "654 Silicon Blvd", "San Jose", "CA", "465468685", "+1-408-555-1005", "help@techsource.com"));
        Map<String, Integer> sid = new HashMap<>();
        for (Supplier s : sups.getAllSuppliers()) sid.put(s.getName(), s.getId());
        Map<String, Integer> cid = new HashMap<>();
        for (Category c : cats.getAllCategory()) cid.put(c.getName(), c.getId());

        ProductTable products = ProductTable.getInstance();
        products.createProduct(new Product(0, "Laptop", 1005, 15, "Aisle 3 - Shelf B", sid.get("Global Something"), cid.get("Equipment - Light")));
        // something the user added themselves on the old supplier - must be left alone
        products.createProduct(new Product(0, "Custom Pallet", 5000, 2, "Dock", sid.get("Global Something"), cid.get("Tools")));

        assertFalse(ConfigAddSampleData.seedIfEmpty(), "existing database is not re-seeded");

        Map<Integer, String> suppliers = supplierNames(), categories = categoryNames();
        assertFalse(suppliers.containsValue("Global Something"));
        assertTrue(suppliers.containsValue("Border City Supply"));

        Product laptop = byName("Laptop");
        assertEquals("TechSource Ltd.", suppliers.get(laptop.getSupplier()));
        assertEquals("Electronics - Fragile", categories.get(laptop.getCategory()));

        Product custom = byName("Custom Pallet");
        assertEquals("Border City Supply", suppliers.get(custom.getSupplier()), "stays on the renamed supplier");
        assertEquals("Tools", categories.get(custom.getCategory()));

        for (Supplier s : sups.getAllSuppliers()) assertNotEquals("465468685", s.getPostalcode());
    }
}
