import java.sql.*;
import java.util.Scanner;

public class User {
    static Connection conn = HelpDeskSystem.conn;
    static Scanner scanner = new Scanner(System.in);
    String fullname, username, password, email, phoneNumber;
    int userId;

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getFullname() {
        return fullname;
    }

    public void setFullname(String fullname) {
        this.fullname = fullname;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public User(String fullname, String username, String password, String email, String phoneNumber) {
        this.fullname = fullname;
        this.username = username;
        this.password = password;
        this.email = email;
        this.phoneNumber = phoneNumber;
    }

    @Override
    public String toString() {
        return "User [fullname=" + fullname + ", username=" + username + ", password=" + password + ", email=" + email
                + ", phoneNumber=" + phoneNumber + ", userId=" + userId + "]";
    }

    public static User getUserById(int userId) throws SQLException {
        String query = "SELECT * FROM users WHERE user_id = ?";
        Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/helpdeskdb", "root", "root");

        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, userId); 
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
               
                return new User(
                        rs.getString("fullname"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("email"),
                        rs.getString("phone_number"));
            }
        }
        return null; 
    }
    public static void registerUser(User user) throws SQLException {
        String query = "INSERT INTO users (fullname, username, password, email, phone_number) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, user.fullname);
            stmt.setString(2, user.username);
            stmt.setString(3, PasswordUtil.hash(user.password));
            stmt.setString(4, user.email);
            stmt.setString(5, user.phoneNumber);
            stmt.executeUpdate();
        }
    }

    public static void registerUser() throws SQLException {
        System.out.println("\n-- User Registration --");
        System.out.print("Enter full name: ");
        String fullname = scanner.nextLine();
        System.out.print("Enter username: ");
        String username = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();
        System.out.print("Enter email: ");
        String email = scanner.nextLine();
        System.out.print("Enter phone number: ");
        String phoneNumber = scanner.nextLine();

        User user = new User(fullname, username, password, email, phoneNumber);
        registerUserInDB(user);
        System.out.println("Registration successful!");
    }

    public static void registerUserInDB(User user) throws SQLException {
        String query = "INSERT INTO users (fullname, username, password, email, phone_number) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, user.fullname);
            stmt.setString(2, user.username);
            stmt.setString(3, user.password);
            stmt.setString(4, user.email);
            stmt.setString(5, user.phoneNumber);
            stmt.executeUpdate();
        }
    }

    public static void userLogin() throws SQLException {
        System.out.println("\n-- User Login --");
        System.out.print("Enter username: ");
        String username = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        User user = authenticateUser(username, password);
        if (user != null) {
            System.out.println("Login successful! Welcome, " + user.fullname);
            userMenu(user);
        } else {
            System.out.println("Invalid username or password.");
        }
    }

    public static User authenticateUser(String username, String password) throws SQLException {
        String query = "SELECT * FROM users WHERE username = ? AND password = ?";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, username);
            stmt.setString(2, PasswordUtil.hash(password));
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new User(rs.getString("fullname"), rs.getString("username"), rs.getString("password"),
                        rs.getString("email"), rs.getString("phone_number"));
            }
        }
        return null;
    }

    public static void userMenu(User user) throws SQLException {
        while (true) {
            System.out.println("\n-- User Menu --");
            System.out.println("1. Create Ticket");
            System.out.println("2. View Ticket Status");
            System.out.println("3. Logout");
            System.out.print("Enter your choice: ");
            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    Ticket.createTicket(user);
                    break;
                case 2:
                    Ticket.viewTicketStatus(user);
                    break;
                case 3:
                    System.out.println("Logged out.");
                    return;
                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }

    public static int getUserIdByUsername(String username) throws SQLException {
        String query = "SELECT user_id FROM users WHERE username = ?";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("user_id");
            }
        }
        return -1; 
    }

}
