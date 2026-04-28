package org.example;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;

public class AuthorsBrowser {

    public static void main(String[] args) {
        String authors = "SELECT * FROM Authors";
        try (Connection c = DatabaseUtil.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(authors)) {
            System.out.println("All authors:");
            while (rs.next())
                System.out.println("ID: " + rs.getInt("AuthorID") + " | " + rs.getString("FirstName") + " " + rs.getString("LastName"));
        } catch (SQLException e) {
            System.out.println(
                    "Database error: " + e.getMessage());
        }
        System.out.print("Enter last-name prefix to search: ");
        Scanner in1 = new Scanner(System.in);
        String lname = in1.next();
        String search = "SELECT * FROM Authors WHERE LastName LIKE " + "'" + lname + "%" + "'";
        try (Connection c = DatabaseUtil.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(search)) {
            while (rs.next())
                System.out.println("ID: " + rs.getInt("AuthorID") + " | " + rs.getString("FirstName") + " " + rs.getString("LastName"));
        } catch (SQLException e) {
            System.out.println(
                    "Database error: " + e.getMessage());

        }
    }}
