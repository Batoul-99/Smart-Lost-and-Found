package org.example;

// keeps the user that is logged in
public class Session {

    private static User currentUser;

    public static User getUser() {
        return currentUser;
    }

    public static void login(User user) {
        currentUser = user;
    }

    public static void logout() {
        currentUser = null;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }
}
