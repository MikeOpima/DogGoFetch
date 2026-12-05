package org.example.doggofetch;

import org.example.doggofetch.pojo.Category;
import org.example.doggofetch.pojo.Product;
import org.example.doggofetch.pojo.Supplier;
import org.example.doggofetch.pojo.User;
import org.example.doggofetch.tables.CategoryTable;
import org.example.doggofetch.tables.ProductTable;
import org.example.doggofetch.tables.SupplierTable;
import org.example.doggofetch.tables.UserTable;

import java.util.HashMap;
import java.util.Map;

/**
 * ConfigAddSampleData Class
 * Loads sample data into a new, empty database.
 * @author katkoe 8apr26
 * Nov 2026 - only seeds when the database is empty (C10)
 * Dec 2026 - every sample product now has a matching supplier and category (they were all on
 * one placeholder supplier with mismatched categories). Databases seeded with the old data are
 * corrected once, the next time the app starts.
 */
public final class ConfigAddSampleData {

    private ConfigAddSampleData() {}

    private static final String[] CATEGORIES = {
            "Fasteners - Hardware", "Equipment - Heavy", "Equipment - Light", "Electronics",
            "Electronics - Fragile", "Tools", "Packaging Materials", "Structure Metal"
    };

    /** name, address, city, province/state, postal/ZIP, phone, email */
    private static final String[][] SUPPLIERS = {
            {"Border City Supply", "123 Main St", "Windsor", "ON", "N9A 1A1", "+1-519-555-0100", "sales@bordercitysupply.ca"},
            {"Global Tools Inc.", "123 Industrial Way", "Detroit", "MI", "48201", "+1-313-555-1001", "contact@globaltools.com"},
            {"Fasteners Co.", "456 Bolt Ave", "Cleveland", "OH", "44114", "+1-216-555-1002", "sales@fastenersco.com"},
            {"Industrial Supply Ltd.", "789 Factory Rd", "Chicago", "IL", "60607", "+1-312-555-1003", "info@industrialsupply.com"},
            {"Warehouse Goods Inc.", "321 Distribution St", "Toledo", "OH", "43604", "+1-419-555-1004", "support@warehousegoods.com"},
            {"TechSource Ltd.", "654 Silicon Blvd", "San Jose", "CA", "95113", "+1-408-555-1005", "help@techsource.com"},
            {"Packaging Experts", "987 Box Lane", "Indianapolis", "IN", "46204", "+1-317-555-1006", "orders@packagingexperts.com"},
            {"Logistics Supply Co.", "147 Transport Dr", "Columbus", "OH", "43215", "+1-614-555-1007", "logistics@suppliesco.com"},
            {"Bulk Materials Inc.", "258 Steel Yard", "Pittsburgh", "PA", "15222", "+1-412-555-1008", "bulk@materialsinc.com"},
            {"Hardware Hub", "369 Tool St", "Grand Rapids", "MI", "49503", "+1-616-555-1009", "sales@hardwarehub.com"},
            {"Precision Parts Ltd.", "159 Measure Ave", "Dayton", "OH", "45402", "+1-937-555-1010", "info@precisionparts.com"},
    };

    /** name, sku, qty, location, supplier name, category name - each product matched to who makes/sells it */
    private static final Object[][] PRODUCTS = {
            {"Screwdriver Set", 1002, 5, "Aisle 2 - Shelf A", "Global Tools Inc.", "Tools"},
            {"Nails (Box)", 1003, 120, "Aisle 1 - Shelf B", "Fasteners Co.", "Fasteners - Hardware"},
            {"Drill Machine", 1004, 20, "Aisle 2 - Shelf C", "Hardware Hub", "Equipment - Light"},
            {"Laptop", 1005, 15, "Aisle 3 - Shelf B", "TechSource Ltd.", "Electronics - Fragile"},
            {"Cardboard Boxes", 1006, 90, "Aisle 4 - Shelf A", "Packaging Experts", "Packaging Materials"},
            {"Forklift Battery", 1007, 10, "Aisle 4 - Shelf D", "Logistics Supply Co.", "Equipment - Heavy"},
            {"Steel Beams", 1008, 300, "Aisle 5 - Shelf A", "Bulk Materials Inc.", "Structure Metal"},
            {"Wrench Set", 1009, 45, "Aisle 5 - Shelf C", "Global Tools Inc.", "Tools"},
            {"Measuring Tape", 1010, 25, "Aisle 6 - Shelf B", "Precision Parts Ltd.", "Tools"},
    };

    /** The placeholder supplier the first version of the sample data used for every product. */
    private static final String LEGACY_SUPPLIER = "Global Something";
    private static final String LEGACY_POSTAL = "465468685";

    /**
     * Seeds categories, suppliers, products and the default admin if the Category table is empty.
     * On an existing database it instead corrects the old sample data once (see alignLegacySampleData).
     * @return true when sample data was added (i.e. this was a brand-new database)
     */
    public static boolean seedIfEmpty() {
        CategoryTable categoryTable = CategoryTable.getInstance();
        if (categoryTable.countCategories() > 0) {
            alignLegacySampleData();
            return false;
        }

        for (String name : CATEGORIES) {
            categoryTable.createCategory(new Category(0, name));
        }
        SupplierTable suppliers = SupplierTable.getInstance();
        for (String[] s : SUPPLIERS) {
            suppliers.createSupplier(new Supplier(0, s[0], s[1], s[2], s[3], s[4], s[5], s[6]));
        }

        Map<String, Integer> supplierIds = supplierIds();
        Map<String, Integer> categoryIds = categoryIds();
        ProductTable products = ProductTable.getInstance();
        for (Object[] p : PRODUCTS) {
            products.createProduct(new Product(0, (String) p[0], (Integer) p[1], (Integer) p[2], (String) p[3],
                    supplierIds.get((String) p[4]), categoryIds.get((String) p[5])));
        }

        // default admin (password is hashed by UserTable.createUser)
        UserTable.getInstance().createUser(new User(0, "admin1", "User1", "User1LastName", "can123", "Admin"));
        return true;
    }

    /**
     * Databases created before Dec 2026 have every sample product on the placeholder supplier
     * "Global Something", mismatched categories, and dummy postal codes. Fix those rows once.
     * Only rows that still look exactly like the original sample data are touched, so anything
     * a user has added or edited is left alone. Safe to call on every start-up.
     */
    public static void alignLegacySampleData() {
        Map<String, Integer> supplierIds = supplierIds();
        Integer legacyId = supplierIds.get(LEGACY_SUPPLIER);
        if (legacyId == null) {
            return; // already fixed, or never had the old sample data
        }
        SupplierTable supplierTable = SupplierTable.getInstance();
        ProductTable productTable = ProductTable.getInstance();
        Map<String, Integer> categoryIds = categoryIds();

        // 1. the placeholder supplier becomes a real local supplier
        String[] local = SUPPLIERS[0];
        supplierTable.updateSupplier(new Supplier(legacyId, local[0], local[1], local[2], local[3], local[4], local[5], local[6]));

        // 2. dummy postal codes on the other sample suppliers
        Map<String, String[]> sampleByName = new HashMap<>();
        for (String[] s : SUPPLIERS) sampleByName.put(s[0], s);
        for (Supplier s : supplierTable.getAllSuppliers()) {
            String[] sample = sampleByName.get(s.getName());
            if (sample != null && LEGACY_POSTAL.equals(s.getPostalcode())) {
                s.setPostalcode(sample[4]);
                supplierTable.updateSupplier(s);
            }
        }

        // 3. sample products still on the placeholder supplier get their matching supplier + category
        for (Product product : productTable.getAllProducts()) {
            if (product.getSupplier() != legacyId) continue;
            for (Object[] p : PRODUCTS) {
                if (p[0].equals(product.getName()) && (Integer) p[1] == product.getSku()) {
                    Integer supplierId = supplierIds.get((String) p[4]);
                    Integer categoryId = categoryIds.get((String) p[5]);
                    if (supplierId != null && categoryId != null) {
                        product.setSupplier(supplierId);
                        product.setCategory(categoryId);
                        productTable.updateProduct(product);
                    }
                }
            }
        }
        System.out.println("Updated the old sample data: products now have matching suppliers and categories.");
    }

    private static Map<String, Integer> supplierIds() {
        Map<String, Integer> ids = new HashMap<>();
        for (Supplier s : SupplierTable.getInstance().getAllSuppliers()) ids.putIfAbsent(s.getName(), s.getId());
        return ids;
    }

    private static Map<String, Integer> categoryIds() {
        Map<String, Integer> ids = new HashMap<>();
        for (Category c : CategoryTable.getInstance().getAllCategory()) ids.putIfAbsent(c.getName(), c.getId());
        return ids;
    }
}
