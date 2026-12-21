package org.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class CategoryDatabase {

    public static List<Category> loadCategories() throws SQLException {
        ArrayList<Category> cats = new ArrayList<>();
        String sql = "SELECT category_id, name, description FROM categories ORDER BY name";

        try (Connection con = DbConnection.getConnection()) {
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                Category category = new Category(
                        rs.getInt("category_id"),
                        rs.getString("name"),
                        rs.getString("description")
                );
                cats.add(category);
            }
        }
        return cats;
    }

    // returns the id of the category with this name, or -1 if there is none
    public static int findIdByName(String name) throws SQLException {
        String sql = "SELECT category_id FROM categories WHERE name = ?";

        try (Connection con = DbConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, name);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("category_id");
            }
        }
        return -1;
    }

    public static void insertCategory(String name, String description) throws SQLException {
        String sql = "INSERT INTO categories (name, description) VALUES (?, ?)";

        try (Connection con = DbConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, name);
            ps.setString(2, description);
            ps.executeUpdate();
        }
    }

    public static void updateCategory(int id, String name, String description) throws SQLException {
        String sql = "UPDATE categories SET name = ?, description = ? WHERE category_id = ?";

        try (Connection con = DbConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, name);
            ps.setString(2, description);
            ps.setInt(3, id);
            ps.executeUpdate();
        }
    }

    // how many reports use this category (we can't delete it if > 0)
    public static int countReports(int id) throws SQLException {
        String sql = "SELECT COUNT(*) FROM item_reports WHERE category_id = ?";

        try (Connection con = DbConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1);
        }
    }

    public static void deleteCategory(int id) throws SQLException {
        String sql = "DELETE FROM categories WHERE category_id = ?";

        try (Connection con = DbConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}