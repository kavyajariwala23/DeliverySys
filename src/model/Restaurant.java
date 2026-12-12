package model;

import java.sql.*;
import storage.storage;
import java.util.*;

public class Restaurant {
    
    storage store = new storage();
    
     private final static String URL = "jdbc:mysql://localhost:3306/Snapeat";
     protected static String USER = System.getenv().getOrDefault("DELIVERYSYS_DB_USER", "root");
     protected static String PASSWORD = System.getenv().getOrDefault("DELIVERYSYS_DB_PASSWORD", "");
    
    public void viewItem(String username) {
        
        String fetchRestIdQuery = "SELECT rest_id FROM Restaurant WHERE username = ?";
        String query = "SELECT item_id, item_name, item_price FROM Menu WHERE rest_id = ?";
        
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
         PreparedStatement fetchRestIdStmt = conn.prepareStatement(fetchRestIdQuery);
         PreparedStatement pstmt = conn.prepareStatement(query)) {
            
         fetchRestIdStmt.setString(1, username);
         ResultSet rs1 = fetchRestIdStmt.executeQuery();
         
         if (rs1.next()) {
             int rest_id = rs1.getInt("rest_id");
                     pstmt.setInt(1, rest_id);
                     ResultSet rs = pstmt.executeQuery();


            System.out.println("\n===== MENU ITEMS =====");
            boolean hasItems = false;
            while (rs.next()) {
                hasItems = true;
                int item_id = rs.getInt("item_id");
                String item_name = rs.getString("item_name");
                double item_price = rs.getDouble("item_price");
                System.out.println("Item ID: " + item_id + " | Name: " + item_name + " | Price: ₹" + item_price);
            }

            if (!hasItems) {
                System.out.println("No menu items found for this restaurant.");
            }
         }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
   public void addItems(String username, int item_id, String item_name, int item_price) {
        String fetchRestIdQuery = "SELECT rest_id FROM Restaurant WHERE username = ?";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement fetchRestIdStmt = conn.prepareStatement(fetchRestIdQuery)) {

            fetchRestIdStmt.setString(1, username);
            ResultSet rs = fetchRestIdStmt.executeQuery();

            if (rs.next()) { // ✅ Ensure there is a result
                int rest_id = rs.getInt("rest_id"); // ✅ Extract `rest_id` as an integer

                // ✅ Now pass the extracted `rest_id` to insert method
                store.insert("Menu", "item_id, rest_id, item_name, item_price", item_id, rest_id, item_name, item_price);
            } else {
                System.out.println("❌ No restaurant found for username: " + username);
            }

        } catch (SQLException e) {
            System.err.println("❌ Error fetching restaurant ID: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public void deleteItems(int id) {
        store.delete("Menu", "item_id", id);
    }

    
    public void viewOrders(Scanner sc, String username) {
        String fetchRestIdQuery = "SELECT rest_id FROM Restaurant WHERE username = ?";
        String fetchOrdersQuery = "SELECT o.order_id, c.username AS customer_name, o.order_status " +
                                  "FROM Orders o " +
                                  "JOIN Customer c ON o.cust_id = c.cust_id " +
                                  "WHERE o.rest_id = ?";
        String fetchOrderDetailsQuery = "SELECT item_name, item_quantity FROM Orderdetails WHERE order_id = ?";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement fetchRestIdStmt = conn.prepareStatement(fetchRestIdQuery);
             PreparedStatement fetchOrdersStmt = conn.prepareStatement(fetchOrdersQuery);
             PreparedStatement fetchOrderDetailsStmt = conn.prepareStatement(fetchOrderDetailsQuery)) {

            // Fetch restaurant ID based on username
            fetchRestIdStmt.setString(1, username);
            ResultSet restIdRs = fetchRestIdStmt.executeQuery();

            if (!restIdRs.next()) {
                System.out.println("❌ No restaurant found for username: " + username);
                return;
            }

            int rest_id = restIdRs.getInt("rest_id"); // ✅ Get the rest_id

            // Fetch Orders for this restaurant
            fetchOrdersStmt.setInt(1, rest_id);
            ResultSet ordersRs = fetchOrdersStmt.executeQuery();

            System.out.println("\n========================================");
            System.out.println("        📦 ORDERS FOR RESTAURANT        ");
            System.out.println("========================================");

            boolean hasOrders = false;
            while (ordersRs.next()) {
                hasOrders = true;
                int orderId = ordersRs.getInt("order_id");
                String customerName = ordersRs.getString("customer_name");
                String orderStatus = ordersRs.getString("order_status");

                System.out.println("\n----------------------------------------");
                System.out.println(" Order ID      : " + orderId);
                System.out.println(" Customer Name : " + customerName);
                System.out.println(" Status        : " + orderStatus);
                System.out.println(" Items Ordered :");

                // Fetch order details
                fetchOrderDetailsStmt.setInt(1, orderId);
                ResultSet orderDetailsRs = fetchOrderDetailsStmt.executeQuery();

                while (orderDetailsRs.next()) {
                    String itemName = orderDetailsRs.getString("item_name");
                    int itemQuantity = orderDetailsRs.getInt("item_quantity");
                    System.out.printf(" - %-20s %3d%n", itemName, itemQuantity);
                }

                System.out.println("----------------------------------------");
            }

            if (!hasOrders) {
                System.out.println("❌ No orders found for this restaurant.");
            }

            System.out.println("========================================\n");

        } catch (SQLException e) {
            System.err.println("❌ Error fetching orders: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void updateOrders(Scanner sc, String username) {
        String fetchRestIdQuery = "SELECT rest_id FROM Restaurant WHERE username = ?";
        String fetchPendingOrdersQuery = "SELECT order_id, order_status FROM Orders WHERE rest_id = ? AND order_status IN ('Pending', 'Preparing')";
        String updateOrderStatusQuery = "UPDATE Orders SET order_status = ? WHERE order_id = ?";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement fetchRestIdStmt = conn.prepareStatement(fetchRestIdQuery);
             PreparedStatement fetchPendingOrdersStmt = conn.prepareStatement(fetchPendingOrdersQuery);
             PreparedStatement updateOrderStmt = conn.prepareStatement(updateOrderStatusQuery)) {

            // 🔍 Fetch restaurant ID using username
            fetchRestIdStmt.setString(1, username);
            ResultSet restIdRs = fetchRestIdStmt.executeQuery();

            if (!restIdRs.next()) {
                System.out.println("❌ No restaurant found for username: " + username);
                return;
            }

            int rest_id = restIdRs.getInt("rest_id"); // ✅ Get the rest_id

            // 🔍 Fetch pending orders for this restaurant
            fetchPendingOrdersStmt.setInt(1, rest_id);
            ResultSet pendingOrdersRs = fetchPendingOrdersStmt.executeQuery();

            boolean hasPendingOrders = false;
            List<Integer> orderIds = new ArrayList<>();

            System.out.println("\n========================================");
            System.out.println("        🔄 UPDATE ORDER STATUS         ");
            System.out.println("========================================");

            while (pendingOrdersRs.next()) {
                hasPendingOrders = true;
                int orderId = pendingOrdersRs.getInt("order_id");
                String orderStatus = pendingOrdersRs.getString("order_status");
                orderIds.add(orderId);

                System.out.println(" Order ID: " + orderId + " | Status: " + orderStatus);
            }

            if (!hasPendingOrders) {
                System.out.println("✅ No pending orders to update.");
                System.out.println("========================================\n");
                return;
            }

            System.out.print("\nEnter Order ID to update or '0' to exit: ");
            int orderIdToUpdate = sc.nextInt();
            sc.nextLine(); // Consume newline

            if (orderIdToUpdate == 0) {
                System.out.println("🚪 Exiting order update menu.");
                return;
            }

            if (!orderIds.contains(orderIdToUpdate)) {
                System.out.println("❌ Invalid Order ID. Try again.");
                return;
            }

            System.out.println("\nChoose new status: ");
            System.out.println("1. Preparing Food");
            System.out.println("2. Out for Delivery");
            System.out.print("Enter choice: ");
            int choice = sc.nextInt();
            sc.nextLine(); // Consume newline

            String newStatus = switch (choice) {
                case 1 -> "Preparing";
                case 2 -> "Out for Delivery";
                default -> null;
            };

            if (newStatus == null) {
                System.out.println("❌ Invalid choice. No update performed.");
                return;
            }

            updateOrderStmt.setString(1, newStatus);
            updateOrderStmt.setInt(2, orderIdToUpdate);
            int updatedRows = updateOrderStmt.executeUpdate();

            if (updatedRows > 0) {
                System.out.println("✅ Order ID " + orderIdToUpdate + " updated to: " + newStatus);
            } else {
                System.out.println("❌ Update failed. Try again.");
            }

            System.out.println("========================================\n");

        } catch (SQLException e) {
            System.err.println("❌ Error updating order status: " + e.getMessage());
            e.printStackTrace();
        }
    }


}
