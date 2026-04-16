package com.example.workshop.util;

import com.example.workshop.model.User;

/**
 * SessionManager stores the currently logged-in user
 * so it can be accessed across controllers.
 */
public class SessionManager {

    private static User currentUser;

    // Set the logged-in user
    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    // Get the logged-in user
    public static User getCurrentUser() {
        return currentUser;
    }

    // Get the logged-in user's ID
    public static int getUserId() {
        return (currentUser != null) ? currentUser.getId() : -1;
    }

    // Get the logged-in user's role
    public static String getUserRole() {
        return (currentUser != null) ? currentUser.getRole() : null;
    }

    // Clear session (use on logout)
    public static void clear() {
        currentUser = null;
    }

    // Helper: check if someone is logged in
    public static boolean isLoggedIn() {
        return currentUser != null;
    }
}
