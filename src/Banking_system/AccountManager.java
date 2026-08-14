package Banking_system;

import java.sql.*;
import java.util.Scanner;

public class AccountManager {

    private Connection conn;
    private Scanner sc;

    public AccountManager(Connection conn, Scanner sc) {
        this.conn = conn;
        this.sc = sc;
    }

    // Deposit Money
    public void deposit(String email) {

        try {

            System.out.print("Enter Security PIN : ");
            String pin = sc.next();

            System.out.print("Enter Amount : ");
            double amount = sc.nextDouble();

            String query = "UPDATE accounts SET balance = balance + ? WHERE email=? AND security_pin=?";

            PreparedStatement ps = conn.prepareStatement(query);

            ps.setDouble(1, amount);
            ps.setString(2, email);
            ps.setString(3, pin);

            int rows = ps.executeUpdate();

            if (rows > 0) {

                saveTransaction(email, "DEPOSIT", amount);
                System.out.println("Deposit Successful.");

            } else {
                System.out.println("Invalid PIN.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

    }

    // Withdraw Money
    public void withdraw(String email) {

        try {

            System.out.print("Enter Security PIN : ");
            String pin = sc.next();

            System.out.print("Enter Amount : ");
            double amount = sc.nextDouble();

            double balance = getBalance(email);

            if (balance < amount) {
                System.out.println("Insufficient Balance.");
                return;
            }

            String query = "UPDATE accounts SET balance = balance - ? WHERE email=? AND security_pin=?";

            PreparedStatement ps = conn.prepareStatement(query);

            ps.setDouble(1, amount);
            ps.setString(2, email);
            ps.setString(3, pin);

            int rows = ps.executeUpdate();

            if (rows > 0) {

                saveTransaction(email, "WITHDRAW", amount);
                System.out.println("Withdrawal Successful.");

            } else {
                System.out.println("Invalid PIN.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

    }

    // Check Balance
    public void checkBalance(String email) {

        try {

            System.out.print("Enter Security PIN : ");
            String pin = sc.next();

            String query = "SELECT balance FROM accounts WHERE email=? AND security_pin=?";

            PreparedStatement ps = conn.prepareStatement(query);

            ps.setString(1, email);
            ps.setString(2, pin);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                System.out.println("Available Balance : " + rs.getDouble("balance"));
            } else {
                System.out.println("Invalid PIN.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

    }

    // Account Details
    public void accountDetails(String email) {

        try {

            String query = "SELECT * FROM accounts WHERE email=?";

            PreparedStatement ps = conn.prepareStatement(query);

            ps.setString(1, email);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                System.out.println("\n----- ACCOUNT DETAILS -----");

                System.out.println("Account Number : " + rs.getLong("account_number"));
                System.out.println("Name           : " + rs.getString("full_name"));
                System.out.println("Email          : " + rs.getString("email"));
                System.out.println("Balance        : " + rs.getDouble("balance"));

            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

    }

    // Change PIN
    public void changePin(String email) {

        try {

            System.out.print("Enter Old PIN : ");
            String oldPin = sc.next();

            System.out.print("Enter New PIN : ");
            String newPin = sc.next();

            String query = "UPDATE accounts SET security_pin=? WHERE email=? AND security_pin=?";

            PreparedStatement ps = conn.prepareStatement(query);

            ps.setString(1, newPin);
            ps.setString(2, email);
            ps.setString(3, oldPin);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("PIN Changed Successfully.");
            } else {
                System.out.println("Invalid Old PIN.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

    }

    // Transfer Money
    public void transfer(String senderEmail) {

        try {

            System.out.print("Receiver Email : ");
            String receiverEmail = sc.next();

            System.out.print("Security PIN : ");
            String pin = sc.next();

            System.out.print("Amount : ");
            double amount = sc.nextDouble();

            double balance = getBalance(senderEmail);

            if (balance < amount) {
                System.out.println("Insufficient Balance.");
                return;
            }

            conn.setAutoCommit(false);

            String senderQuery =
                    "UPDATE accounts SET balance=balance-? WHERE email=? AND security_pin=?";

            PreparedStatement sender = conn.prepareStatement(senderQuery);

            sender.setDouble(1, amount);
            sender.setString(2, senderEmail);
            sender.setString(3, pin);

            int senderRows = sender.executeUpdate();

            String receiverQuery =
                    "UPDATE accounts SET balance=balance+? WHERE email=?";

            PreparedStatement receiver = conn.prepareStatement(receiverQuery);

            receiver.setDouble(1, amount);
            receiver.setString(2, receiverEmail);

            int receiverRows = receiver.executeUpdate();

            if (senderRows > 0 && receiverRows > 0) {

                conn.commit();

                saveTransaction(senderEmail, "TRANSFER", amount);

                System.out.println("Transfer Successful.");

            } else {

                conn.rollback();

                System.out.println("Transfer Failed.");

            }

            conn.setAutoCommit(true);

        } catch (SQLException e) {

            try {
                conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }

            e.printStackTrace();
        }

    }

    // Get Balance
    private double getBalance(String email) {

        String query = "SELECT balance FROM accounts WHERE email=?";

        try {

            PreparedStatement ps = conn.prepareStatement(query);

            ps.setString(1, email);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getDouble("balance");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    // Save Transaction
    private void saveTransaction(String email, String type, double amount) {

        try {

            String accountQuery = "SELECT account_number FROM accounts WHERE email=?";

            PreparedStatement ps = conn.prepareStatement(accountQuery);

            ps.setString(1, email);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                long accountNumber = rs.getLong("account_number");

                String query =
                        "INSERT INTO transactions(account_number,transaction_type,amount) VALUES(?,?,?)";

                PreparedStatement insert = conn.prepareStatement(query);

                insert.setLong(1, accountNumber);
                insert.setString(2, type);
                insert.setDouble(3, amount);

                insert.executeUpdate();

            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

    }

}