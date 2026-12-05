package org.example.doggofetch.tables;

import org.example.doggofetch.TestDatabase;
import org.example.doggofetch.pojo.Category;
import org.example.doggofetch.pojo.Product;
import org.example.doggofetch.pojo.Supplier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProductTableTest {
    private final ProductTable products = ProductTable.getInstance();
    private int supplierId;
    private int categoryId;

    @BeforeEach
    void setUp() throws Exception {
        TestDatabase.fresh();
        CategoryTable.getInstance().createCategory(new Category(0, "Tools"));
        SupplierTable.getInstance().createSupplier(
                new Supplier(0, "Global Tools Inc.", "1 Way", "Detroit", "MI", "48201", "555", "a@b.com"));
        categoryId = CategoryTable.getInstance().getAllCategory().get(0).getId();
        supplierId = SupplierTable.getInstance().getAllSuppliers().get(0).getId();
    }

    private Product wrench(int sku) {
        return new Product(0, "Wrench Set", sku, 45, "Aisle 5 - Shelf C", supplierId, categoryId);
    }

    @Test
    void createdProductGetsARealId() {
        assertTrue(products.createProduct(wrench(1009)));
        Product saved = products.getAllProducts().get(0);
        assertTrue(saved.getId() > 0, "id should come from the database, not stay 0");
        assertEquals(supplierId, saved.getSupplier());
        assertEquals(categoryId, saved.getCategory());
    }

    @Test
    void editProductIsSaved() {
        products.createProduct(wrench(1009));
        Product p = products.getAllProducts().get(0);
        p.setQuantity(7);
        p.setLocation("Aisle 9");
        assertTrue(products.updateProduct(p), "update should change exactly one row");
        Product reloaded = products.getProduct(p.getId());
        assertEquals(7, reloaded.getQuantity());
        assertEquals("Aisle 9", reloaded.getLocation());
    }

    @Test
    void removeProductDeletesIt() {
        products.createProduct(wrench(1009));
        int id = products.getAllProducts().get(0).getId();
        assertTrue(products.deleteProduct(id));
        assertNull(products.getProduct(id));
        assertTrue(products.getAllProducts().isEmpty());
    }

    @Test
    void duplicateSkuIsRefused() {
        assertTrue(products.createProduct(wrench(1009)));
        assertFalse(products.createProduct(wrench(1009)), "database should reject a second product with SKU 1009");
        assertEquals(1, products.getAllProducts().size());
    }

    @Test
    void findBySku() {
        products.createProduct(wrench(1009));
        assertEquals("Wrench Set", products.findBySku(1009).getName());
        assertNull(products.findBySku(4242));
    }

    @Test
    void countsProductsPerCategory() {
        products.createProduct(wrench(1009));
        products.createProduct(new Product(0, "Hammer", 1011, 3, "Aisle 5", supplierId, categoryId));
        assertEquals(2, products.getProductCount(categoryId));
        assertEquals(0, products.getProductCount(categoryId + 100));
    }

    @Test
    void quotesInNamesAreStoredSafely() {
        Product tricky = new Product(0, "O'Brien's \"Best\" Nails'); DROP TABLE Product;--", 2001, 1,
                "Aisle 1", supplierId, categoryId);
        assertTrue(products.createProduct(tricky));
        assertEquals(tricky.getName(), products.findBySku(2001).getName());
        assertEquals(1, products.getAllProducts().size(), "the Product table must still exist");
    }
}
