package org.example.doggofetch.dao;

import org.example.doggofetch.pojo.User;

import java.util.ArrayList;

/**
 * UserDAO
 * April 2, 2026
 * Hania
 */

public interface UserDAO {
    public ArrayList<User> getAllUsers();
    public User getUser (int id);
    public void createUser(User user);
    public void updateUser(User user);
    public boolean deleteUser(int id);
}