import java.sql.*;
import java.util.Scanner;
import java.io.*;
import java.util.Properties;

public class HelpDeskSystem {

    static Connection conn;
    static Scanner scanner = new Scanner(System.in);

    private static final Properties env = loadEnv();
    private static final String DB_URL = env.getProperty("HELPDESK_DB_URL", System.getenv("HELPDESK_DB_URL"));
    private static final String DB_USER = env.getProperty("HELPDESK_DB_USER", System.getenv("HELPDESK_DB_USER"));
    private static final String DB_PASSWORD = env.getProperty("HELPDESK_DB_PASSWORD", System.getenv("HELPDESK_DB_PASSWORD"));

    private static Properties loadEnv() {
        Properties props = new Properties();
        File envFile = new File(".env");

        if (!envFile.exists()) {
            return props;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(envFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#") || !line.contains("=")) {
                    continue;
                }

                String[] parts = line.split("=", 2);
                props.setProperty(parts[0].trim(), parts[1].trim());
            }
        } catch (IOException e) {
            System.out.println("Warning: could not read .env file.");
        }

        return props;
    }

    public static void main(String[] args) {
        try {

            conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            
            while (true) {
                System.out.println("\n-- Help Desk System --");
                System.out.println("1. Register (User)");
                System.out.println("2. User Login");
                System.out.println("3. Agent Login");
                System.out.println("4. Admin Login");
                System.out.println("5. Exit");
                System.out.print("Enter your choice: ");
                int choice = scanner.nextInt();
                scanner.nextLine();
                switch (choice) {
                    case 1:
                        User.registerUser();
                        break;
                    case 2:
                        User.userLogin();
                        break;
                    case 3:
                        Agent.agentMenu();
                        break;
                    case 4:
                        adminLogin();
                        break;
                    case 5:
                        System.out.println("Exiting...");
                        return;
                    default:
                        System.out.println("Invalid choice. Try again.");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void adminLogin() throws SQLException {
        System.out.println("\n-- Admin Login --");
        System.out.print("Enter admin username: ");
        String username = scanner.nextLine();
        System.out.print("Enter admin password: ");
        String password = scanner.nextLine();

        if ("admin".equals(username) && "adminpass".equals(password)) {
            System.out.println("Admin login successful!");
            adminMenu();
        } else {
            System.out.println("Invalid admin credentials.");
        }
    }

    public static void adminMenu() throws SQLException {
        while (true) {
            System.out.println("\n-- Admin Menu --");
            System.out.println("1. Create Agent");
            System.out.println("2. Logout");
            System.out.print("Enter your choice: ");
            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    Agent.createAgent();
                    break;
                case 2:
                    System.out.println("Logged out.");
                    return;
                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }
}
