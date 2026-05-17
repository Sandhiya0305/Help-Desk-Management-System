
import java.sql.*;
import java.util.Random;
import java.util.Scanner;

public class Agent {

    static Connection conn = HelpDeskSystem.conn;
    static Scanner scanner = new Scanner(System.in);
    String fullname, username, password, email;
    int agentId;
    static int agentCount = 5;

    Agent(String fullname, String username, String password, String email) {
        this.fullname = fullname;
        this.username = username;
        this.password = password;
        this.email = email;
    }

    public static void createAgent(Agent agent) throws SQLException {
        String query = "INSERT INTO agents (fullname, username, password, email) VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = HelpDeskSystem.conn.prepareStatement(query)) {
            stmt.setString(1, agent.fullname);
            stmt.setString(2, agent.username);
            stmt.setString(3, agent.password);
            stmt.setString(4, agent.email);
            stmt.executeUpdate();
        }
        agentCount++;
    }

    public static void assignTicketToRandomAgent(Ticket ticket) throws SQLException {
        Random rand = new Random();
        int randomAgentId = rand.nextInt(agentCount) + 1; 

        String query = "UPDATE tickets SET assigned_to = ? WHERE ticket_number = ?";
        try (PreparedStatement stmt = HelpDeskSystem.conn.prepareStatement(query)) {
            stmt.setInt(1, 1);
            stmt.setString(2, ticket.ticketNumber);
            stmt.executeUpdate();
            System.out.println("Ticket assigned Successfully to an agent");
        }
    }

    public static void createAgent() throws SQLException {
        System.out.println("\n-- Create Agent --");
        System.out.print("Enter agent full name: ");
        String fullname = scanner.nextLine();
        System.out.print("Enter agent username: ");
        String username = scanner.nextLine();
        System.out.print("Enter agent password: ");
        String password = scanner.nextLine();
        System.out.print("Enter agent email: ");
        String email = scanner.nextLine();

        Agent agent = new Agent(fullname, username, password, email);
        createAgentInDB(agent);
        System.out.println("Agent created successfully!");
    }

    public static void createAgentInDB(Agent agent) throws SQLException {
        String query = "INSERT INTO agents (fullname, username, password, email) VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, agent.fullname);
            stmt.setString(2, agent.username);
            stmt.setString(3, PasswordUtil.hash(agent.password));
            stmt.setString(4, agent.email);
            stmt.executeUpdate();
        }
    }

    public static boolean agentLogin(String username, String password) throws SQLException {
        String query = "SELECT * FROM agents WHERE username = ? AND password = ?";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, username);
            stmt.setString(2, PasswordUtil.hash(password));
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                System.out.println("Agent logged in successfully.");
                return true;
            }
        }
        System.out.println("Invalid username or password, or not an agent.");
        return false;
    }
public static void agentMenu() throws SQLException {
    Scanner scanner = new Scanner(System.in);

    System.out.print("Enter your username: ");
    String username = scanner.nextLine();

    System.out.print("Enter your password: ");
    String password = scanner.nextLine();

    if (agentLogin(username, password)) {
        boolean loggedIn = true;
        while (loggedIn) {
            System.out.println("\n=== Agent Menu ===");
            System.out.println("1. View Assigned Tickets");
            System.out.println("2. Update Ticket Status");
            System.out.println("3. Logout");
            System.out.print("Please choose an option: ");
            int option = scanner.nextInt();
            scanner.nextLine();  
            switch (option) {
                case 1:
                    viewAssignedTickets(username);
                    break;
                case 2:
                    updateTicketStatus(username);
                    break;
                case 3:
                    System.out.println("Logging out...");
                    loggedIn = false; 
                    break;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    } else {
        System.out.println("Invalid username or password, or not an agent.");
    }
}

public static void viewAssignedTickets(String username) throws SQLException {
    int agentId = getAgentId(username); 
    String query = "SELECT * FROM tickets WHERE assigned_to = ?";
    try (PreparedStatement stmt = conn.prepareStatement(query)) {
        stmt.setInt(1, agentId);
        ResultSet rs = stmt.executeQuery();

        System.out.println("\nAssigned Tickets:");
        while (rs.next()) {
            System.out.println(
                "Ticket Number: " + rs.getString("ticket_number") +
                               ", Title: " + rs.getString("title") +
                               ", State: " + rs.getString("state") +
                               ", Priority: " + rs.getString("priority")+
                               ", Email id: "+rs.getString("email_id")+
                               ", Contact No: "+rs.getString("contact_number")
                               );
        }
    }
}

public static void updateTicketStatus(String username) throws SQLException {
    Scanner scanner = new Scanner(System.in);

    System.out.print("Enter the ticket number to update: ");
    String ticketNumber = scanner.nextLine();

    Ticket ticket = getTicketByTicketNumber(ticketNumber);
    System.out.println();
    if (ticket != null && ticket.assignedTo == getAgentId(username)) {
        System.out.print("Enter new state (open, inprogress, pending, closed, cancelled, completed): ");
        String newState = scanner.nextLine();
        ticket.setState(newState);

        System.out.print("Enter new priority (high, medium, low): ");
        String newPriority = scanner.nextLine();
        ticket.setPriority(newPriority);

        System.out.print("Enter comment: ");
        String comment = scanner.nextLine();
        ticket.addComment(comment);

        updateTicket(ticket);
    } else {
        System.out.println("Ticket not assigned to you or does not exist.");
    }
}
public static void assignTicketToUser(String ticketNumber, int userId) throws SQLException {
    String query = "UPDATE tickets SET assigned_to = ? WHERE ticket_number = ?";
    try (PreparedStatement stmt = conn.prepareStatement(query)) {
        stmt.setInt(1, userId);  
        stmt.setString(2, ticketNumber);  
        int rowsAffected = stmt.executeUpdate();
        if (rowsAffected > 0) {
            System.out.println("Ticket " + ticketNumber + " has been assigned to user with ID " + userId);
        } else {
            System.out.println("Failed to assign ticket or ticket not found.");
        }
    }
}
public static int getAgentId(String username) throws SQLException {
    String query = "SELECT agent_id FROM agents WHERE username = ?";
    try (PreparedStatement stmt = conn.prepareStatement(query)) {
        stmt.setString(1, username);
        ResultSet rs = stmt.executeQuery();

        if (rs.next()) {
            System.out.println(rs.getInt("agent_id"));
            return rs.getInt("agent_id");
        }
    }
    return -1;  
}

public static Ticket getTicketByTicketNumber(String ticketNumber) throws SQLException {
    String query = "SELECT * FROM tickets WHERE ticket_number = ?";
    try (PreparedStatement stmt = conn.prepareStatement(query)) {
        stmt.setString(1, ticketNumber);
        ResultSet rs = stmt.executeQuery();

        if (rs.next()) {
            return new Ticket(
                rs.getString("title"),
                rs.getString("description"),
                rs.getInt("assigned_to"),
                rs.getInt("created_by"),
                rs.getString("state"),
                rs.getString("priority"),
                rs.getString("ticket_number")
            );
        }
    }
    return null;  
}

public static void updateTicket(Ticket ticket) throws SQLException {
    String query = "UPDATE tickets SET state = ?, priority = ?, comments = ? WHERE ticket_number = ?";
    try (PreparedStatement stmt = conn.prepareStatement(query)) {
        stmt.setString(1, ticket.state);
        stmt.setString(2, ticket.priority);
        stmt.setString(3, ticket.comments);
        stmt.setString(4, ticket.ticketNumber);

        int rowsAffected = stmt.executeUpdate();
        if (rowsAffected > 0) {
            System.out.println("Ticket updated successfully!");
        } else {
            System.out.println("Failed to update the ticket.");
        }
    }
}


}
