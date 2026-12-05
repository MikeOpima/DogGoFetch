package org.example.doggofetch.tables;

import org.example.doggofetch.TestDatabase;
import org.example.doggofetch.pojo.User;
import org.example.doggofetch.security.PasswordUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;

import static org.junit.jupiter.api.Assertions.*;

class UserTableTest {
    private final UserTable users = UserTable.getInstance();
    private Connection db;

    @BeforeEach
    void setUp() throws Exception {
        db = TestDatabase.fresh();
        users.createUser(new User(0, "admin1", "User1", "Admin", "can123", "Admin"));
    }

    @Test
    void passwordsAreStoredHashed() {
        User saved = users.getUserByUserName("admin1");
        assertNotEquals("can123", saved.getPassword());
        assertTrue(PasswordUtil.isHashed(saved.getPassword()));
    }

    @Test
    void signInWithCorrectPassword() {
        User u = users.authenticate("admin1", "can123");
        assertNotNull(u);
        assertEquals("admin1", u.getUserName());
        assertTrue(u.isAdmin());
    }

    @Test
    void signInRejectsWrongPasswordUnknownUserAndBlanks() {
        assertNull(users.authenticate("admin1", "wrong"));
        assertNull(users.authenticate("nobody", "can123"));
        assertNull(users.authenticate("", "can123"));
        assertNull(users.authenticate("admin1", null));
    }

    @Test
    void oldPlainTextPasswordIsUpgradedOnSignIn() throws Exception {
        try (PreparedStatement ps = db.prepareStatement(
                "INSERT INTO User (UserName, FirstName, LastName, Password, UserRole) VALUES (?, ?, ?, ?, ?)")) {
            ps.setString(1, "legacy");
            ps.setString(2, "Old");
            ps.setString(3, "Account");
            ps.setString(4, "letmein");
            ps.setString(5, "Staff");
            ps.executeUpdate();
        }
        assertNotNull(users.authenticate("legacy", "letmein"));
        assertTrue(PasswordUtil.isHashed(users.getUserByUserName("legacy").getPassword()));
        assertNotNull(users.authenticate("legacy", "letmein"), "still works after the upgrade");
    }

    @Test
    void countsAdmins() {
        assertEquals(1, users.countAdmins());
        users.createUser(new User(0, "kat", "Kat", "K", "pw12345", "Staff"));
        assertEquals(1, users.countAdmins());
        users.createUser(new User(0, "boss", "Boss", "B", "pw12345", "Admin"));
        assertEquals(2, users.countAdmins());
    }

    @Test
    void updateKeepsExistingHashAndHashesNewPassword() {
        User u = users.getUserByUserName("admin1");
        String oldHash = u.getPassword();
        u.setFirstName("Mike");
        users.updateUser(u); // password field still holds the hash -> must not be re-hashed
        assertEquals(oldHash, users.getUserByUserName("admin1").getPassword());
        assertNotNull(users.authenticate("admin1", "can123"));

        u.setPassword("NewPass#1");
        users.updateUser(u);
        assertNull(users.authenticate("admin1", "can123"));
        assertNotNull(users.authenticate("admin1", "NewPass#1"));
    }

    @Test
    void deleteUser() {
        int id = users.getUserByUserName("admin1").getId();
        assertTrue(users.deleteUser(id));
        assertNull(users.getUser(id));
    }
}
