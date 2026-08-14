package Banking_system;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class User {

    private Connection conn;
    private Scanner sc;

    public User(Connection conn, Scanner sc) {
        this.conn = conn;
        this.sc = sc;
    }

    // Register User
    public void register() {

        sc.nextLine(); // clear buffer

        System.out.print("Enter Full Name : ");
        String fullName = sc.nextLine();

        System.out.print("Enter Email : ");
        String email = sc.nextLine();

        System.out.print("Enter Password : ");
        String password = sc.nextLine();

        if (userExists(email)) {
            System.out.println("User Already Exists!");
            return;
        }

        String query = "INSERT INTO users(full_name,email,password) VALUES(?,?,?)";

        try {
            PreparedStatement ps = conn.prepareStatement(query);

            ps.setString(1, fullName);
            ps.setString(2, email);
            ps.setString(3, password);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Registration Successful.");
            } else {
                System.out.println("Registration Failed.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

    }

    // Login
    public String login() {

        sc.nextLine();

        System.out.print("Enter Email : ");
        String email = sc.nextLine();

        System.out.print("Enter Password : ");
        String password = sc.nextLine();

        String query = "SELECT * FROM users WHERE email=? AND password=?";

        try {

            PreparedStatement ps = conn.prepareStatement(query);

            ps.setString(1, email);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                System.out.println("Login Successful.");
                return email;
            } else {
                System.out.println("Invalid Email or Password.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // Check User Exists
    private boolean userExists(String email) {

        String query = "SELECT * FROM users WHERE email=?";

        try {

            PreparedStatement ps = conn.prepareStatement(query);

            ps.setString(1, email);

            ResultSet rs = ps.executeQuery();

            return rs.next();

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }
}