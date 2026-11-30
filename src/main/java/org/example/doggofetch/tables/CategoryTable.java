package org.example.doggofetch.tables;

import org.example.doggofetch.dao.CategoryDAO;
import org.example.doggofetch.database.Database;
import org.example.doggofetch.pojo.Category;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import static org.example.doggofetch.database.DBConst.*;

/**
 * Category Table Class
 * CRUD and getAll
 * Mike March 2026
 * Hania - updated getAllCategory() method
 * Nov 2026 - all queries parameterized (C3/C4)
 */
public class CategoryTable implements CategoryDAO {
    private static CategoryTable instance;

    public static CategoryTable getInstance() {
        if (instance == null) {
            instance = new CategoryTable();
        }
        return instance;
    }

    private Connection conn() {
        return Database.getInstance().getConnection();
    }

    private static Category map(ResultSet rs) throws SQLException {
        return new Category(rs.getInt(CATEGORY_COLUMN_ID), rs.getString(CATEGORY_COLUMN_NAME));
    }

    public ArrayList<Category> getAllCategory() {
        ArrayList<Category> categories = new ArrayList<>();
        String sql = "SELECT * FROM " + TABLE_CATEGORY + " ORDER BY " + CATEGORY_COLUMN_NAME;
        try (PreparedStatement ps = conn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                categories.add(map(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return categories;
    }

    public Category getCategory(int id) {
        String sql = "SELECT * FROM " + TABLE_CATEGORY + " WHERE " + CATEGORY_COLUMN_ID + " = ?";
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

    public void createCategory(Category category) {
        String sql = "INSERT INTO " + TABLE_CATEGORY + " (" + CATEGORY_COLUMN_NAME + ") VALUES (?)";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, category.getName());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateCategory(Category category) {
        String sql = "UPDATE " + TABLE_CATEGORY + " SET " + CATEGORY_COLUMN_NAME + " = ? WHERE "
                + CATEGORY_COLUMN_ID + " = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, category.getName());
            ps.setInt(2, category.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteCategory(int id) {
        String sql = "DELETE FROM " + TABLE_CATEGORY + " WHERE " + CATEGORY_COLUMN_ID + " = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /** Used to seed sample data only once. */
    public int countCategories() {
        try (PreparedStatement ps = conn().prepareStatement("SELECT COUNT(*) FROM " + TABLE_CATEGORY);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }
}
