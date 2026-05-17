import java.sql.*;
import java.util.*;
public class Ticket {

    static Connection conn = HelpDeskSystem.conn;
    static Scanner scanner = new Scanner(System.in);
    String title, description, ticketNumber, contactNumber, emailId, comments;
    int createdBy;
    int assignedTo;
    String priority, state;
    static Random rand = new Random();

    Ticket(String title, String description, int createdBy, String priority) {
        this.title = title;
        this.description = description;
        this.createdBy = createdBy;
        this.priority = priority;
        this.comments = "";
        this.state = "open";
        this.ticketNumber = "TKT-" + rand.nextInt(1000);
        try {
            this.contactNumber = getUserById(createdBy).phoneNumber;
            this.emailId = getUserById(createdBy).email;
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public Ticket(String title, String description, int assigned_to, int created_by, String state, String priority,String ticket_number) {
        this.title = title;
        this.description = description;
        assignedTo = assigned_to;
        createdBy = created_by;
        this.state = state;
        this.priority = priority;
        ticketNumber = ticket_number;
    }

    public static User getUserById(int userId) throws SQLException {
        String query = "SELECT * FROM users WHERE user_id = ?";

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

    public static void createTicket(User user) throws SQLException {
        System.out.println("\n-- Create Ticket --");
        System.out.print("Enter ticket title: ");
        String title = scanner.nextLine();
        System.out.print("Enter ticket description: ");
        String description = scanner.nextLine();
        System.out.print("Enter the priority (High/ medium / low) : ");
        String priority = scanner.nextLine();

        int userId = User.getUserIdByUsername(user.username);

        if (userId == -1) {
            System.out.println("Error: User not found.");
            return;
        }

        Ticket ticket = new Ticket(title, description, userId, priority); 
        createTicketInDB(ticket);

    }

    public static void createTicketInDB(Ticket ticket) throws SQLException {
        
        List<Integer> agentIds = getAvailableAgents();

        if (agentIds.isEmpty()) {
            System.out.println("No available agents to assign the ticket.");
            return;
        }

        
        Random random = new Random();
        int randomAgentId = agentIds.get(random.nextInt(agentIds.size())); 

        
        ticket.assignedTo = randomAgentId;

        
        String query = "INSERT INTO tickets (title, description, ticket_number, created_by, contact_number, email_id,  state, priority, assigned_to, comments) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, ticket.title);
            stmt.setString(2, ticket.description);
            stmt.setString(3, ticket.ticketNumber);
            stmt.setInt(4, ticket.createdBy);
            stmt.setString(5, ticket.contactNumber);
            stmt.setString(6, ticket.emailId);
            stmt.setString(7, ticket.state);
            stmt.setString(8, ticket.priority);
            stmt.setInt(9, ticket.assignedTo);
            stmt.setString(10, ticket.comments);

            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        String generatedTicketNumber = generatedKeys.getString(1);
                        ticket.ticketNumber = generatedTicketNumber;
                        System.out.println("Ticket created successfully! Ticket Number: " + generatedTicketNumber);
                    }
                }
            } else {
                System.out.println("Failed to create the ticket.");
            }
        }
    }


    public static void viewTicketStatus(User user) throws SQLException {
        System.out.println("\n-- View Ticket Status -- ");
        System.out.print("Enter your ticket ID: ");
        int ticketNumber = HelpDeskSystem.scanner.nextInt();

        String query = "SELECT * FROM tickets WHERE ticket_id = ? AND email_id = ?";
        try (PreparedStatement stmt = HelpDeskSystem.conn.prepareStatement(query)) {
            stmt.setInt(1, ticketNumber);
            stmt.setString(2, user.email);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                System.out.println("Ticket Number: " + rs.getString("ticket_number"));
                System.out.println("Title: " + rs.getString("title"));
                System.out.println("Description: " + rs.getString("description"));
                System.out.println("Assigned Agent: " + rs.getString("assigned_to"));
                System.out.println("State: " + rs.getString("state"));
                System.out.println("Priority: " + rs.getString("priority"));
            } else {
                System.out.println("No ticket found with this number.");
            }
        }
    }

    public static void createTicket(Ticket ticket) throws SQLException {
        String query = "INSERT INTO tickets (title, description, ticket_number, created_by, contact_number, email_id) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, ticket.title);
            stmt.setString(2, ticket.description);
            stmt.setString(3, ticket.ticketNumber);
            stmt.setInt(4, User.getUserById(ticket.createdBy).userId); 
            stmt.setString(5, ticket.contactNumber);
            stmt.setString(6, ticket.emailId);
            stmt.executeUpdate();
        }
    }


    public void setState(String state) {
        this.state = state;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public void addComment(String comment) {
        this.comments += comment + "\n";  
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

    public static List<Integer> getAvailableAgents() throws SQLException {
        List<Integer> agentIds = new ArrayList<>();

        String query = "SELECT agent_id FROM agents";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                agentIds.add(rs.getInt("agent_id"));
            }
        }

        return agentIds;
    }

}
