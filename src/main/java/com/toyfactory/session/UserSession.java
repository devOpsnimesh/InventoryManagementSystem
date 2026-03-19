package com.toyfactory.session;

import com.toyfactory.model.User;

/**
 * Singleton representing the currently logged-in user session.
 */
public class UserSession {
    private static final UserSession INSTANCE = new UserSession();

    private User currentUser;

    private UserSession() {}

    public static UserSession getInstance() {
        return INSTANCE;
    }

    public void login(User user) {
        this.currentUser = user;
    }

    public void logout() {
        this.currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isAdmin() {
        return currentUser != null && "ADMIN".equalsIgnoreCase(currentUser.getRole());
    }

    public boolean isStaff() {
        return currentUser != null && "STAFF".equalsIgnoreCase(currentUser.getRole());
    }

    public String getRole() {
        return currentUser != null ? currentUser.getRole() : "";
    }
}