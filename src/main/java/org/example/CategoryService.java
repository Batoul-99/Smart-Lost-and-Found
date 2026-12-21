package org.example;

import java.sql.SQLException;
import java.util.List;

// every method returns an error message, or null when everything is ok
public class CategoryService {

    public static List<Category> getAll() throws SQLException {
        return CategoryDatabase.loadCategories();
    }

    public static String add(String name, String description) throws SQLException {
        String error = checkAdmin();
        if (error != null) {
            return error;
        }
        error = checkName(name);
        if (error != null) {
            return error;
        }
        if (CategoryDatabase.findIdByName(name.trim()) != -1) {
            return "This category already exists";
        }
        CategoryDatabase.insertCategory(name.trim(), emptyToNull(description));
        return null;
    }

    public static String update(Category category, String name, String description) throws SQLException {
        String error = checkAdmin();
        if (error != null) {
            return error;
        }
        error = checkName(name);
        if (error != null) {
            return error;
        }
        int otherId = CategoryDatabase.findIdByName(name.trim());
        if (otherId != -1 && otherId != category.getId()) {
            return "This category already exists";
        }
        CategoryDatabase.updateCategory(category.getId(), name.trim(), emptyToNull(description));
        return null;
    }

    public static String delete(Category category) throws SQLException {
        String error = checkAdmin();
        if (error != null) {
            return error;
        }
        int count = CategoryDatabase.countReports(category.getId());
        if (count > 0) {
            return "Cannot delete: " + count + " report(s) use this category";
        }
        CategoryDatabase.deleteCategory(category.getId());
        return null;
    }

    private static String checkAdmin() {
        User user = Session.getUser();
        if (user == null || !user.isAdmin()) {
            return "Only an administrator can manage categories";
        }
        return null;
    }

    private static String checkName(String name) {
        if (name == null || name.trim().length() < 3 || name.trim().length() > 60) {
            return "Category name must have between 3 and 60 characters";
        }
        return null;
    }

    private static String emptyToNull(String s) {
        if (s == null || s.trim().isEmpty()) {
            return null;
        }
        return s.trim();
    }
}