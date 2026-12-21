package org.example;

import java.sql.SQLException;

public class AuthService {

    public static String login(String username, String password) throws SQLException {
        if (isEmpty(username) || isEmpty(password)) {
            return "Enter your username and password";
        }
        User user = UserDatabase.checkLogin(username.trim(), password);
        if (user == null) {
            return "Wrong username or password";
        }
        if (!user.isActive()) {
            return "This account is disabled";
        }
        Session.login(user);
        return null;
    }

    // every new account is a normal USER, admins are added from the database
    public static String register(String username, String fullName, String email,
                                  String password, String confirm) throws SQLException {
        String error = checkRegistration(username, fullName, email, password, confirm);
        if (error != null) {
            return error;
        }
        if (UserDatabase.usernameExists(username.trim())) {
            return "This username is already taken";
        }
        String salt = PasswordHasher.newSalt();
        String hash = PasswordHasher.hash(password, salt);
        UserDatabase.insertUser(username.trim(), fullName.trim(), email.trim(), Role.USER, hash, salt);
        return null;
    }

    public static String checkRegistration(String username, String fullName, String email,
                                           String password, String confirm) {
        if (isEmpty(username) || !username.trim().matches("[A-Za-z0-9_.]{3,30}")) {
            return "Username must be 3-30 letters or digits (you can use . and _)";
        }
        if (isEmpty(fullName) || fullName.trim().length() < 3) {
            return "Enter your full name";
        }
        if (isEmpty(email) || !email.trim().matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            return "Enter a valid email";
        }
        if (password == null || password.length() < 6) {
            return "Password must have at least 6 characters";
        }
        if (!hasLetterAndDigit(password)) {
            return "Password must contain letters and numbers";
        }
        if (!password.equals(confirm)) {
            return "The two passwords are not the same";
        }
        return null;
    }

    public static void logout() {
        Session.logout();
    }

    private static boolean hasLetterAndDigit(String s) {
        boolean letter = false;
        boolean digit = false;
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (Character.isLetter(ch)) {
                letter = true;
            }
            if (Character.isDigit(ch)) {
                digit = true;
            }
        }
        return letter && digit;
    }

    private static boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }
}