package Banking_system;

import java.sql.*;
import java.util.Scanner;

public class BankingApp {

    private static final String url = "jdbc:mysql://localhost:3306/banking_system";
    private static final String user = "root";
    private static final String password = "Chinni@123";

    public static void main(String[] args) {

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            Connection conn = DriverManager.getConnection(url, user, password);

            Scanner sc = new Scanner(System.in);

            User user = new User(conn, sc);
            Accounts accounts = new Accounts(conn, sc);
            AccountManager accountManager = new AccountManager(conn, sc);

            while (true) {
                System.out.println("\n===== BANKING SYSTEM =====");
                System.out.println("1. Register");
                System.out.println("2. Login");
                System.out.println("3. Exit");
                System.out.print("Enter Choice : ");

                int choice = sc.nextInt();

                switch (choice) {

                    case 1:
                        user.register();
                        break;

                    case 2:

                        String email = user.login();

                        if (email != null) {

                            while (true) {

                                System.out.println("\n===== USER MENU =====");
                                System.out.println("1. Open Account");
                                System.out.println("2. Deposit");
                                System.out.println("3. Withdraw");
                                System.out.println("4. Transfer");
                                System.out.println("5. Check Balance");
                                System.out.println("6. Account Details");
                                System.out.println("7. Change PIN");
                                System.out.println("8. Logout");

                                System.out.print("Enter Choice : ");

                                int option = sc.nextInt();

                                switch (option) {

                                    case 1:
                                        accounts.openAccount(email);
                                        break;

                                    case 2:
                                        accountManager.deposit(email);
                                        break;

                                    case 3:
                                        accountManager.withdraw(email);
                                        break;

                                    case 4:
                                        accountManager.transfer(email);
                                        break;

                                    case 5:
                                        accountManager.checkBalance(email);
                                        break;

                                    case 6:
                                        accountManager.accountDetails(email);
                                        break;

                                    case 7:
                                        accountManager.changePin(email);
                                        break;

                                    case 8:
                                        System.out.println("Logged Out Successfully.");
                                        break;

                                    default:
                                        System.out.println("Invalid Choice.");
                                }

                                if (option == 8)
                                    break;
                            }

                        }

                        break;

                    case 3:
                        conn.close();
                        sc.close();
                        System.out.println("Thank You...");
                        System.exit(0);

                    default:
                        System.out.println("Invalid Choice.");
                }

            }

        } catch (Exception e) {
            e.printStackTrace();
        }

    }
}