package org.example.doggofetch.tables;

import org.example.doggofetch.dao.ProductDAO;
import org.example.doggofetch.database.Database;
import org.example.doggofetch.pojo.Product;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import static org.example.doggofetch.database.DBConst.*;

/**
 * Product Table Class
 * katkoe 29mar26 - CRUD and display Product methods
 * Nov 2026 - parameterized queries (C3/C4), list initialised and getProduct returns its row (C5)
 */
public class ProductTable implements ProductDAO {
    private static ProductTable instance;

    public static ProductTable getInstance() {
        if (instance == null) {
            instance = new ProductTable();
        }
        return instance;
    }

    private Connection conn() {
        return Database.getInstance().getConnection();
    }

    private static Product map(ResultSet rs) throws SQLException {
        return new Product(
                rs.getInt(PRODUCT_COLUMN_ID),
                rs.getString(PRODUCT_COLUMN_NAME),
                rs.getInt(PRODUCT_COLUMN_SKU),
                rs.getInt(PRODUCT_COLUMN_QUANTITY),
                rs.getString(PRODUCT_COLUMN_LOCATION),
                rs.getInt(PRODUCT_COLUMN_SUPPLIER),
                rs.getInt(PRODUCT_COLUMN_CATEGORY));
    }

    @Override
    public ArrayList<Product> getAllProducts() {
        ArrayList<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM " + TABLE_PRODUCT + " ORDER BY " + PRODUCT_COLUMN_NAME;
        try (PreparedStatement ps = conn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                products.add(map(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return products;
    }

    @Override
    public Product getProduct(int id) {
        String sql = "SELECT * FROM " + TABLE_PRODUCT + " WHERE " + PRODUCT_COLUMN_ID + " = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public boolean createProduct(Product product) {
        String sql = "INSERT INTO " + TABLE_PRODUCT + " (" +
                PRODUCT_COLUMN_NAME + ", " + PRODUCT_COLUMN_SKU + ", " + PRODUCT_COLUMN_QUANTITY + ", " +
                PRODUCT_COLUMN_LOCATION + ", " + PRODUCT_COLUMN_SUPPLIER + ", " + PRODUCT_COLUMN_CATEGORY +
                ") VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, product.getName());
            ps.setInt(2, product.getSku());
            ps.setInt(3, product.getQuantity());
            ps.setString(4, product.getLocation());
            ps.setInt(5, product.getSupplier());
            ps.setInt(6, product.getCategory());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false; // e.g. the SKU is already used
        }
    }

    @Override
    public boolean updateProduct(Product product) {
        String sql = "UPDATE " + TABLE_PRODUCT + " SET " +
                PRODUCT_COLUMN_NAME + " = ?, " +
                PRODUCT_COLUMN_SKU + " = ?, " +
                PRODUCT_COLUMN_QUANTITY + " = ?, " +
                PRODUCT_COLUMN_LOCATION + " = ?, " +
                PRODUCT_COLUMN_SUPPLIER + " = ?, " +
                PRODUCT_COLUMN_CATEGORY + " = ? " +
                "WHERE " + PRODUCT_COLUMN_ID + " = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, product.getName());
            ps.setInt(2, product.getSku());
            ps.setInt(3, product.getQuantity());
            ps.setString(4, product.getLocation());
            ps.setInt(5, product.getSupplier());
            ps.setInt(6, product.getCategory());
            ps.setInt(7, product.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean deleteProduct(int id) {
        String sql = "DELETE FROM " + TABLE_PRODUCT + " WHERE " + PRODUCT_COLUMN_ID + " = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false; // e.g. still referenced by another table
        }
    }

    /** The product with this SKU, or null if no product uses it. */
    @Override
    public Product findBySku(int sku) {
        String sql = "SELECT * FROM " + TABLE_PRODUCT + " WHERE " + PRODUCT_COLUMN_SKU + " = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, sku);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /** Number of products in a category (used by the stock charts). */
    @Override
    public int getProductCount(int categoryId) {
        String sql = "SELECT COUNT(*) FROM " + TABLE_PRODUCT + " WHERE " + PRODUCT_COLUMN_CATEGORY + " = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return -1;
        }
    }
}
