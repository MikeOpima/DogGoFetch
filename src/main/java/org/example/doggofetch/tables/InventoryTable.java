package org.example.doggofetch.tables;

import org.example.doggofetch.dao.InventoryDAO;
import org.example.doggofetch.database.Database;
import org.example.doggofetch.pojo.Inventory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import static org.example.doggofetch.database.DBConst.*;

/**
 * InventoryTable
 * Nov 2026 - queried the CREATE statement instead of the table name (C8); parameterized
 */
public class InventoryTable implements InventoryDAO {
    private static InventoryTable instance;

    public static InventoryTable getInstance() {
        if (instance == null) {
            instance = new InventoryTable();
        }
        return instance;
    }

    private Connection conn() {
        return Database.getInstance().getConnection();
    }

    private static Inventory map(ResultSet rs) throws SQLException {
        return new Inventory(
                rs.getInt(INVENTORY_COLUMN_ID),
                rs.getInt(INVENTORY_COLUMN_QUANTITY),
                rs.getString(INVENTORY_COLUMN_NAME),
                rs.getString(INVENTORY_COLUMN_DESCRIPTION),
                rs.getString(INVENTORY_COLUMN_LOCATION));
    }

    @Override
    public ArrayList<Inventory> getAllInventory() {
        ArrayList<Inventory> inventory = new ArrayList<>();
        String sql = "SELECT * FROM " + TABLE_INVENTORY;
        try (PreparedStatement ps = conn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                inventory.add(map(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return inventory;
    }

    @Override
    public Inventory getInventory(int id) {
        String sql = "SELECT * FROM " + TABLE_INVENTORY + " WHERE " + INVENTORY_COLUMN_ID + " = ?";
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
}
