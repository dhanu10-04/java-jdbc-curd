package Banking_system;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Random;
import java.util.Scanner;

public class Accounts {

    private Connection conn;
    private Scanner sc;

    public Accounts(Connection conn, Scanner sc) {
        this.conn = conn;
        this.sc = sc;
    }

    // Open Account
    public void openAccount(String email) {

        try {

            // Check if account already exists
            String checkQuery = "SELECT * FROM accounts WHERE email=?";

            PreparedStatement check = conn.prepareStatement(checkQuery);
            check.setString(1, email);

            ResultSet rs = check.executeQuery();

            if (rs.next()) {
                System.out.println("Account Already Exists!");
                return;
            }

            // Get user's name
            String userQuery = "SELECT full_name FROM users WHERE email=?";

            PreparedStatement ps1 = conn.prepareStatement(userQuery);
            ps1.setString(1, email);

            ResultSet userRs = ps1.executeQuery();

            String fullName = "";

            if (userRs.next()) {
                fullName = userRs.getString("full_name");
            }

            long accountNumber = generateAccountNumber();

            System.out.print("Set 4 Digit Security PIN : ");
            String pin = sc.next();

            String insertQuery =
                    "INSERT INTO accounts(account_number,full_name,email,balance,security_pin) VALUES(?,?,?,?,?)";

            PreparedStatement insert = conn.prepareStatement(insertQuery);

            insert.setLong(1, accountNumber);
            insert.setString(2, fullName);
            insert.setString(3, email);
            insert.setDouble(4, 0.0);
            insert.setString(5, pin);

            int rows = insert.executeUpdate();

            if (rows > 0) {

                System.out.println("\nAccount Created Successfully!");
                System.out.println("Account Number : " + accountNumber);

            } else {
                System.out.println("Account Creation Failed.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

    }

    // Generate Random Account Number
    private long generateAccountNumber() {

        Random random = new Random();

        long accountNumber;

        while (true) {

            accountNumber = 1000000000L + (long) (random.nextDouble() * 9000000000L);

            if (!accountExists(accountNumber)) {
                return accountNumber;
            }
        }

    }

    // Check Account Exists
    private boolean accountExists(long accountNumber) {

        String query = "SELECT * FROM accounts WHERE account_number=?";

        try {

            PreparedStatement ps = conn.prepareStatement(query);

            ps.setLong(1, accountNumber);

            ResultSet rs = ps.executeQuery();

            return rs.next();

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

}