package org.example.doggofetch.tables;

import org.example.doggofetch.dao.OrderDAO;
import org.example.doggofetch.database.Database;
import org.example.doggofetch.pojo.Order;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;

import static org.example.doggofetch.database.DBConst.*;

/**
 * OrderTable
 * March 2026
 * Hania - updated April 2 to add CRUD methods
 * Nov 2026 - parameterized queries (C3)
 */
public class OrderTable implements OrderDAO {
    private static OrderTable instance;

    public static OrderTable getInstance() {
        if (instance == null) {
            instance = new OrderTable();
        }
        return instance;
    }

    private Connection conn() {
        return Database.getInstance().getConnection();
    }

    private static Order map(ResultSet rs) throws SQLException {
        int userId = rs.getInt(ORDER_COLUMN_USER_ID);
        return new Order(
                rs.getInt(ORDER_COLUMN_ID),
                rs.getString(ORDER_COLUMN_DATE),
                rs.getInt(ORDER_COLUMN_QUANTITY),
                rs.getString(ORDER_COLUMN_STATUS),
                rs.wasNull() ? null : userId);
    }

    @Override
    public ArrayList<Order> getAllOrders() {
        ArrayList<Order> orders = new ArrayList<>();
        String sql = "SELECT * FROM " + TABLE_ORDER + " ORDER BY " + ORDER_COLUMN_ID + " DESC";
        try (PreparedStatement ps = conn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                orders.add(map(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }

    @Override
    public Order getOrder(int id) {
        String sql = "SELECT * FROM " + TABLE_ORDER + " WHERE " + ORDER_COLUMN_ID + " = ?";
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

    private static void bindFields(PreparedStatement ps, Order o) throws SQLException {
        ps.setString(1, o.getOrderDate());
        ps.setInt(2, o.getOrderQuantity());
        ps.setString(3, o.getOrderStatus());
        if (o.getUserId() == null) {
            ps.setNull(4, Types.INTEGER);
        } else {
            ps.setInt(4, o.getUserId());
        }
    }

    public void createOrder(Order order) {
        String sql = "INSERT INTO " + TABLE_ORDER + " (" +
                ORDER_COLUMN_DATE + ", " + ORDER_COLUMN_QUANTITY + ", " +
                ORDER_COLUMN_STATUS + ", " + ORDER_COLUMN_USER_ID + ") VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            bindFields(ps, order);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateOrder(Order order) {
        String sql = "UPDATE " + TABLE_ORDER + " SET " +
                ORDER_COLUMN_DATE + " = ?, " +
                ORDER_COLUMN_QUANTITY + " = ?, " +
                ORDER_COLUMN_STATUS + " = ?, " +
                ORDER_COLUMN_USER_ID + " = ? " +
                "WHERE " + ORDER_COLUMN_ID + " = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            bindFields(ps, order);
            ps.setInt(5, order.getOrderId());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteOrder(int id) {
        String sql = "DELETE FROM " + TABLE_ORDER + " WHERE " + ORDER_COLUMN_ID + " = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
