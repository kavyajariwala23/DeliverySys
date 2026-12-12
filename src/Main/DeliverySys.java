package Main;

import java.util.*;
import model.*;
import storage.*;
import java.sql.*;

public class DeliverySys{
    public static Scanner sc = new Scanner(System.in);
    
    private final static String URL = "jdbc:mysql://localhost:3306/";
    protected static String USER = System.getenv().getOrDefault("DELIVERYSYS_DB_USER", "root");
    protected static String PASSWORD = System.getenv().getOrDefault("DELIVERYSYS_DB_PASSWORD", "");
    private final static String DATABASE_NAME = "Snapeat";
    
    public static void main(String[] args) {
        storage store = new storage();
        initializeData data = new initializeData();
        
        store.initializeDatabase();
        data.tableCreation();

        
        System.out.println("Welcome to SnapEat");
        
        while (true) {
            System.out.println("1. Login\n2. Signup\n3. Exit");
            System.out.print("Enter your choice: ");
            int choice = sc.nextInt();
            sc.nextLine();
            
            switch (choice) {
                case 1:
                    System.out.print("Enter your Username: ");
                    String username = sc.nextLine();
                    System.out.print("Enter your Password: ");
                    String password = sc.nextLine();
                    boolean isLoggedIn = login(username, password);
                    if (!isLoggedIn) {
                        System.out.println("Login failed.");
                    }
                    break;
                case 2:
                    signup(data);
                    break;
                case 3:
                    System.out.println("Exiting...");
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
                    break;
            }
        }
    }
    
     public static boolean login(String username, String password) {
        Scanner sc = new Scanner(System.in);
        Customer cust = new Customer();
        Restaurant rest = new Restaurant();
        deliveryAgent agent = new deliveryAgent();
        storage store = new storage();
        
            
        String dbUrl = URL + DATABASE_NAME;
        String query = "SELECT type FROM User WHERE username = ? AND password = ?";

        try (Connection conn = DriverManager.getConnection(dbUrl, USER, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, username);
            pstmt.setString(2, password);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String userType = rs.getString("type");

                switch (userType.toLowerCase()) {
                    case "customer":
                        System.out.println("Welcome, " + username);
                        customerMenu(sc, cust, rest, username);
                        return true;

                    case "restaurant":
                        System.out.println("Welcome, " + username);
                        restaurantMenu(sc, rest, store, username);
                        return true;

                    case "delivery_agent":
                        System.out.println("Welcome, " + username);
                        deliveryAgentMenu(sc, agent, username);
                        return true;
                        
                    case "admin":
                        System.out.println("Welcome, " + username);
                        adminMenu(sc, store);
                        return true;

                    default:
                        System.out.println("Invalid user type in database.");
                        return false;
                }
            } else {
                System.out.println("User not registered.");
                return false;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    //@Override
    public static void signup(initializeData data) {
    Scanner sc = new Scanner(System.in);

    System.out.print("Enter new Username: ");
    String username = sc.nextLine();
    System.out.print("Enter new Password: ");
    String password = sc.nextLine();
    System.out.print("Enter User Type (customer/restaurant/delivery_agent): ");
    String type = sc.nextLine().toLowerCase();
    
    String dbUrl = URL + DATABASE_NAME;
    String insertUserQuery = "INSERT INTO User (username, password, type) VALUES (?, ?, ?)";

    try (Connection conn = DriverManager.getConnection(dbUrl, USER, PASSWORD);
         PreparedStatement pstmt = conn.prepareStatement(insertUserQuery)) {
        
        pstmt.setString(1, username);
        pstmt.setString(2, password);
        pstmt.setString(3, type);
        int rowsInserted = pstmt.executeUpdate();
        
        if (rowsInserted > 0) {
            System.out.println("Signup successful! Now enter additional details.");

            switch (type) {
                case "customer":
                    data.addCustomerDetails(conn, username, sc);
                    break;
                case "restaurant":
                    data.addRestaurantDetails(conn, username, sc);
                    break;
                case "delivery_agent":
                    data.addDeliveryAgentDetails(conn, username, sc);
                    break;
                default:
                    System.out.println("Invalid user type. Signup failed.");
                    return;
            }
            System.out.println("Registration complete!");
        } else {
            System.out.println("Signup failed. Please try again.");
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
}
    
    public static void customerMenu(Scanner sc, Customer cust, Restaurant rest, String username) {
        boolean flag = true;
        while (flag) {
            System.out.println("CUSTOMER MENU");
            System.out.println("1. Browse Restaurant");
            System.out.println("2. Order Food");
            System.out.println("3. View Order");
            System.out.println("10. Exit");
            System.out.print("Enter your choice: ");

            int choice = sc.nextInt();
            sc.nextLine();
            
            if (choice == 10) break;
            
            switch (choice) {
                case 1:
                    cust.browseRestaurant(); 
                    break;
                case 2:
                    cust.browseRestaurant(); 
                    System.out.print("Enter Restaurant name: ");
                    String rest_name = sc.nextLine();
                    String dbUrl = URL + DATABASE_NAME;

                    String fetchUsernameQuery = "SELECT username, rest_id FROM Restaurant WHERE rest_name = ?";
                    String rest_username = null;
                    int rest_Id = -1;

                    try (Connection conn = DriverManager.getConnection(dbUrl, USER, PASSWORD);
                         PreparedStatement pstmt = conn.prepareStatement(fetchUsernameQuery)) {

                        pstmt.setString(1, rest_name);
                        ResultSet rs = pstmt.executeQuery();

                        if (rs.next()) {
                            rest_username = rs.getString("username");
                            rest_Id = rs.getInt("rest_id");
                        } else {
                            System.out.println("❌ Restaurant not found!");
                            return; // Exit if restaurant name is invalid
                        }
                    } catch (SQLException e) {
                        System.err.println("❌ Error fetching restaurant username: " + e.getMessage());
                        e.printStackTrace();
                        return;
                    }

                    // Display menu items for the restaurant
                    rest.viewItem(rest_username);

                    Map<Integer, Integer> foodItems = new HashMap<>();
                    while (true) {
                        System.out.print("Enter Food Item ID (or -1 to stop): ");
                        int itemId = sc.nextInt();
                        if (itemId == -1) break;

                        System.out.print("Enter Quantity: ");
                        int quantity = sc.nextInt();
                        foodItems.put(itemId, quantity);
                    }

                    // Pass restaurant ID for ordering
                    cust.orderFood(sc, username, rest_Id, foodItems);
                case 3:
                    cust.viewOrder(username);
                    break;
                    
                case 10:
                    flag = false;
                    
                default:
                    System.out.println("Wrong Input!!!");
            }
        }
    }

    public static void restaurantMenu(Scanner sc, Restaurant rest, storage store, String username) {
        boolean flag = true;
        while (flag) {
            System.out.println("\n========================================");
            System.out.println("          🍽️ RESTAURANT MENU          ");
            System.out.println("========================================");
            System.out.println("1. View items");
            System.out.println("2. Add items");
            System.out.println("3. Delete items");
            System.out.println("4. View Orders");
            System.out.println("5. Update Orders");
            System.out.println("10. Exit");
            System.out.print("Enter your choice: ");

            int choice = sc.nextInt();
            sc.nextLine(); 

            if (choice == 10) break;

            switch (choice) {
                case 1:
                    rest.viewItem(username);
                    break;
                case 2:
                    System.out.print("Enter your item id: ");
                    int item_id  = sc.nextInt();
                    sc.nextLine();
                    System.out.print("Enter your item name: ");
                    String item_name  = sc.nextLine();
                    System.out.print("Enter your item price: ");
                    int item_price  = sc.nextInt();
                    
                    rest.addItems(username, item_id, item_name, item_price);
                    break;
                case 3:
                    System.out.print("Enter your item id: ");
                    int id  = sc.nextInt();
                    sc.nextLine();
                    rest.deleteItems(id);
                    break;
                case 4:
                    rest.viewOrders(sc, username);
                    break;
                case 5:
                    rest.updateOrders(sc, username); // ✅ Calls new updateOrders() method
                    break;
                case 10:
                    flag = false;
                default:
                    System.out.println("❌ Wrong Input! Try again.");
            }
        }


    }

    public static void deliveryAgentMenu(Scanner sc, deliveryAgent agent, String agentUsername) {
        boolean flag = true;
        while (flag) {
            System.out.println("\n===== DELIVERY AGENT MENU =====");
            System.out.println("1. View Assigned Orders");
            System.out.println("2. Update Order Status");
            System.out.println("10. Exit");
            System.out.print("Enter your choice: ");

            int choice = sc.nextInt();
            sc.nextLine(); // Consume newline

            if (choice == 10) break;

            switch (choice) {
                case 1:
                    // Viewing assigned orders
                    agent.viewOrders(agentUsername);
                    break;
                case 2:
                    // Updating order status
                    System.out.print("Enter Order ID to update: ");
                    int orderId = sc.nextInt();
                    sc.nextLine(); // Consume newline

                    System.out.print("Enter new status (On the way/Delivered): ");
                    String newStatus = sc.nextLine();

                    // Validating the input status
                    if (!newStatus.equalsIgnoreCase("On the way") && !newStatus.equalsIgnoreCase("Delivered")) {
                        System.out.println("❌ Invalid status. Please enter 'On the way' or 'Delivered'.");
                    } else {
                        agent.updateOrders(orderId, newStatus);
                    }
                    break;
                    
                case 10: 
                    flag = false;
                default:
                    System.out.println("⚠️ Wrong Input! Please enter a valid choice.");
            }
        }
    }

    
    public static void adminMenu(Scanner sc, storage store) {
        
        System.out.println("ADMIN MENU");
        
       System.out.println("1. Display Tables");
       System.out.println("2. Dispaly Table info");
       System.out.println("10. Exit");
       
        System.out.print("Enter your choice: ");
        int choice = sc.nextInt();
        sc.nextLine();

        switch (choice) {
            case 1:
                store.showTables();
                break;
            case 2:
                System.out.println("Enter table name: ");
                String tbname = sc.nextLine();
                store.displayTable(tbname);
                break;
            case 10:
                break;
            default:
                System.out.println("Wrong Input!!!");
        }
    }
}
