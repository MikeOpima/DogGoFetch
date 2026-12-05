package org.example.doggofetch.tables;

import org.example.doggofetch.dao.UserDAO;
import org.example.doggofetch.database.Database;
import org.example.doggofetch.pojo.User;
import org.example.doggofetch.security.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import static org.example.doggofetch.database.DBConst.*;

/**
 * UserTable
 * @date April 2, 2026
 * @author Hania
 * Nov 2026 - parameterized queries (C3), passwords stored hashed, real credential check (C2)
 */
public class UserTable implements UserDAO {
    private static UserTable instance;

    public static UserTable getInstance() {
        if (instance == null) {
            instance = new UserTable();
        }
        return instance;
    }

    private Connection conn() {
        return Database.getInstance().getConnection();
    }

    private static User map(ResultSet rs) throws SQLException {
        return new User(
                rs.getInt(USER_COLUMN_ID),
                rs.getString(USER_COLUMN_USER_NAME),
                rs.getString(USER_COLUMN_FIRST_NAME),
                rs.getString(USER_COLUMN_LAST_NAME),
                rs.getString(USER_COLUMN_PASSWORD),
                rs.getString(USER_COLUMN_ROLE));
    }

    @Override
    public ArrayList<User> getAllUsers() {
        ArrayList<User> users = new ArrayList<>();
        String sql = "SELECT * FROM " + TABLE_USER + " ORDER BY " + USER_COLUMN_USER_NAME;
        try (PreparedStatement ps = conn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                users.add(map(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return users;
    }

    @Override
    public User getUser(int id) {
        String sql = "SELECT * FROM " + TABLE_USER + " WHERE " + USER_COLUMN_ID + " = ?";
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

    public User getUserByUserName(String userName) {
        String sql = "SELECT * FROM " + TABLE_USER + " WHERE " + USER_COLUMN_USER_NAME + " = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, userName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Returns the user when the username and password match, otherwise null.
     * Accounts still holding a plain-text password are upgraded to a hash on first login.
     */
    public User authenticate(String userName, String plainPassword) {
        if (userName == null || userName.isBlank() || plainPassword == null) return null;
        User user = getUserByUserName(userName.trim());
        if (user == null || !PasswordUtil.verify(plainPassword, user.getPassword())) {
            return null;
        }
        if (!PasswordUtil.isHashed(user.getPassword())) {
            setPasswordHash(user.getId(), PasswordUtil.hash(plainPassword));
        }
        return user;
    }

    private void setPasswordHash(int id, String hash) {
        String sql = "UPDATE " + TABLE_USER + " SET " + USER_COLUMN_PASSWORD + " = ? WHERE " + USER_COLUMN_ID + " = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, hash);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static String toStoredPassword(String password) {
        return PasswordUtil.isHashed(password) ? password : PasswordUtil.hash(password);
    }

    @Override
    public void createUser(User user) {
        String sql = "INSERT INTO " + TABLE_USER + " (" +
                USER_COLUMN_USER_NAME + ", " + USER_COLUMN_FIRST_NAME + ", " + USER_COLUMN_LAST_NAME + ", " +
                USER_COLUMN_PASSWORD + ", " + USER_COLUMN_ROLE + ") VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, user.getUserName());
            ps.setString(2, user.getFirstName());
            ps.setString(3, user.getLastName());
            ps.setString(4, toStoredPassword(user.getPassword()));
            ps.setString(5, user.getUserRole());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void updateUser(User user) {
        String sql = "UPDATE " + TABLE_USER + " SET " +
                USER_COLUMN_USER_NAME + " = ?, " +
                USER_COLUMN_FIRST_NAME + " = ?, " +
                USER_COLUMN_LAST_NAME + " = ?, " +
                USER_COLUMN_PASSWORD + " = ?, " +
                USER_COLUMN_ROLE + " = ? " +
                "WHERE " + USER_COLUMN_ID + " = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, user.getUserName());
            ps.setString(2, user.getFirstName());
            ps.setString(3, user.getLastName());
            ps.setString(4, toStoredPassword(user.getPassword()));
            ps.setString(5, user.getUserRole());
            ps.setInt(6, user.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /** How many accounts have the Admin role (used so the last admin can't be removed or demoted). */
    public int countAdmins() {
        String sql = "SELECT COUNT(*) FROM " + TABLE_USER + " WHERE LOWER(" + USER_COLUMN_ROLE + ") = 'admin'";
        try (PreparedStatement ps = conn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    @Override
    public boolean deleteUser(int id) {
        String sql = "DELETE FROM " + TABLE_USER + " WHERE " + USER_COLUMN_ID + " = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false; // e.g. still referenced by another table
        }
    }
}
