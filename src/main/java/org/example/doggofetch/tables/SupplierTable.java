package org.example.doggofetch.tables;

import org.example.doggofetch.dao.SupplierDAO;
import org.example.doggofetch.database.Database;
import org.example.doggofetch.pojo.Supplier;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import static org.example.doggofetch.database.DBConst.*;

/**
 * Supplier Table CRUD
 * kat 9april26 - create / delete
 * Nov 2026 - parameterized queries (C3/C4); getAllSuppliers no longer accumulates
 * duplicates; city/province no longer swapped
 */
public class SupplierTable implements SupplierDAO {
    private static SupplierTable instance;

    public static SupplierTable getInstance() {
        if (instance == null) {
            instance = new SupplierTable();
        }
        return instance;
    }

    private Connection conn() {
        return Database.getInstance().getConnection();
    }

    private static Supplier map(ResultSet rs) throws SQLException {
        return new Supplier(
                rs.getInt(SUPPLIER_COLUMN_ID),
                rs.getString(SUPPLIER_COLUMN_NAME),
                rs.getString(SUPPLIER_COLUMN_ADDRESS),
                rs.getString(SUPPLIER_COLUMN_CITY),
                rs.getString(SUPPLIER_COLUMN_PROVINCE),
                rs.getString(SUPPLIER_COLUMN_POSTALCODE),
                rs.getString(SUPPLIER_COLUMN_PHONE),
                rs.getString(SUPPLIER_COLUMN_EMAIL));
    }

    @Override
    public ArrayList<Supplier> getAllSuppliers() {
        ArrayList<Supplier> suppliers = new ArrayList<>();
        String sql = "SELECT * FROM " + TABLE_SUPPLIER + " ORDER BY " + SUPPLIER_COLUMN_NAME;
        try (PreparedStatement ps = conn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                suppliers.add(map(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return suppliers;
    }

    /** Kept for SupplierTab; same as getAllSuppliers(). */
    public ArrayList<Supplier> getSuppliers() {
        return getAllSuppliers();
    }

    @Override
    public Supplier getSupplier(int id) {
        String sql = "SELECT * FROM " + TABLE_SUPPLIER + " WHERE " + SUPPLIER_COLUMN_ID + " = ?";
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
    public void createSupplier(Supplier s) {
        String sql = "INSERT INTO " + TABLE_SUPPLIER + " (" +
                SUPPLIER_COLUMN_NAME + ", " + SUPPLIER_COLUMN_ADDRESS + ", " + SUPPLIER_COLUMN_CITY + ", " +
                SUPPLIER_COLUMN_PROVINCE + ", " + SUPPLIER_COLUMN_POSTALCODE + ", " +
                SUPPLIER_COLUMN_PHONE + ", " + SUPPLIER_COLUMN_EMAIL +
                ") VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            bindFields(ps, s);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void updateSupplier(Supplier s) {
        String sql = "UPDATE " + TABLE_SUPPLIER + " SET " +
                SUPPLIER_COLUMN_NAME + " = ?, " +
                SUPPLIER_COLUMN_ADDRESS + " = ?, " +
                SUPPLIER_COLUMN_CITY + " = ?, " +
                SUPPLIER_COLUMN_PROVINCE + " = ?, " +
                SUPPLIER_COLUMN_POSTALCODE + " = ?, " +
                SUPPLIER_COLUMN_PHONE + " = ?, " +
                SUPPLIER_COLUMN_EMAIL + " = ? " +
                "WHERE " + SUPPLIER_COLUMN_ID + " = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            bindFields(ps, s);
            ps.setInt(8, s.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void bindFields(PreparedStatement ps, Supplier s) throws SQLException {
        ps.setString(1, s.getName());
        ps.setString(2, s.getAddress());
        ps.setString(3, s.getCity());
        ps.setString(4, s.getProvince());
        ps.setString(5, s.getPostalcode());
        ps.setString(6, s.getPhone());
        ps.setString(7, s.getEmail());
    }

    @Override
    public boolean deleteSupplier(int id) {
        String sql = "DELETE FROM " + TABLE_SUPPLIER + " WHERE " + SUPPLIER_COLUMN_ID + " = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false; // e.g. still referenced by another table
        }
    }

    /** Number of products supplied by this supplier. */
    public int getSupplierProductCount(int supplierId) {
        String sql = "SELECT COUNT(*) FROM " + TABLE_PRODUCT + " WHERE " + PRODUCT_COLUMN_SUPPLIER + " = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, supplierId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return -1;
        }
    }
}
