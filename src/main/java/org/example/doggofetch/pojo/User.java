package org.example.doggofetch.pojo;

/**
 * User pojo
 * April 2, 2026
 * Hania
 * Nov 2026 - fixed constructor that never set userName (C1)
 */

public class User {
    private int id;
    private String userName;
    private String firstName;
    private String lastName;
    private String password;
    private String userRole;

    public User(int id, String userName, String firstName, String lastName, String password, String userRole) {
        this.id = id;
        this.userName = userName;
        this.firstName = firstName;
        this.lastName = lastName;
        this.password = password;
        this.userRole = userRole;
    }

    public User(String userName, String firstName, String lastName, String password, String userRole) {
        this(0, userName, firstName, lastName, password, userRole);
    }

    public int getId() {return id;}

    public void setId(int id) {this.id = id;}

    public String getUserName() {return userName;}

    public void setUserName(String userName) {this.userName = userName;}

    public String getFirstName() {return firstName;}

    public void setFirstName(String firstName) {this.firstName = firstName;}

    public String getLastName() {return lastName;}

    public void setLastName(String lastName) {this.lastName = lastName;}

    public String getPassword() {return password;}

    public void setPassword(String password) {this.password = password;}

    public String getUserRole() {return userRole;}

    public void setUserRole(String userRole) {this.userRole = userRole;}

    /** Admins can manage users; everyone else (Staff) can't. */
    public boolean isAdmin() {return "Admin".equalsIgnoreCase(userRole == null ? "" : userRole.trim());}

    @Override
    public String toString() {return userName;}
}
