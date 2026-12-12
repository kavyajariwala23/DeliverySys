package model;

import java.sql.*;
import java.util.*;

public class Customer { 
    String dbUrl = "jdbc:mysql://localhost:3306/Snapeat";
    String USER = System.getenv().getOrDefault("DELIVERYSYS_DB_USER", "root");
    String PASSWORD = System.getenv().getOrDefault("DELIVERYSYS_DB_PASSWORD", "");   
    
    public void browseRestaurant() {
        String query = "SELECT rest_id, rest_name FROM Restaurant";
        try (Connection conn = DriverManager.getConnection(dbUrl, USER, PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            System.out.println("List of Restaurants:");
            while (rs.next()) {
                int restId = rs.getInt("rest_id");
                String restName = rs.getString("rest_name"); 
                System.out.println("ID: " + restId + " | Name: " + restName);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void orderFood(Scanner sc, String cust_name, int restId, Map<Integer, Integer> foodItems) {
        int cust_id = -1;
        int order_id = -1;
        int agent_id = -1;
        double totalBill = 0;
        int totalQuantity = 0;

        String fetchCustQuery = "SELECT cust_id FROM Customer WHERE username = ?";
        String fetchAgentQuery = "SELECT agent_id FROM DeliveryAgent ORDER BY RAND() LIMIT 1"; // Fetch a random agent
        String insertOrderQuery = "INSERT INTO Orders (cust_id, rest_id, agent_id) VALUES (?, ?, ?)";
        String fetchItemQuery = "SELECT item_name, item_price FROM Menu WHERE item_id = ?";
        String insertOrderDetailsQuery = "INSERT INTO Orderdetails (order_id, item_name, item_id, item_quantity, total_price) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(dbUrl, USER, PASSWORD);
             PreparedStatement fetchCustStmt = conn.prepareStatement(fetchCustQuery);
             PreparedStatement fetchAgentStmt = conn.prepareStatement(fetchAgentQuery);
             PreparedStatement insertOrderStmt = conn.prepareStatement(insertOrderQuery, Statement.RETURN_GENERATED_KEYS);
             PreparedStatement fetchItemStmt = conn.prepareStatement(fetchItemQuery);
             PreparedStatement insertOrderDetailsStmt = conn.prepareStatement(insertOrderDetailsQuery)) {

            conn.setAutoCommit(false); // 🚀 Start transaction

            // ✅ Step 1: Get Customer ID
            fetchCustStmt.setString(1, cust_name);
            ResultSet rs = fetchCustStmt.executeQuery();
            if (rs.next()) {
                cust_id = rs.getInt("cust_id");
                System.out.println("✅ Customer ID found: " + cust_id);
            } else {
                System.out.println("⚠️ No customer found with name: " + cust_name);
                return;
            }

            // ✅ Step 2: Fetch a random delivery agent
            ResultSet agentRs = fetchAgentStmt.executeQuery();
            if (agentRs.next()) {
                agent_id = agentRs.getInt("agent_id");
                System.out.println("✅ Delivery Agent ID assigned: " + agent_id);
            } else {
                System.out.println("⚠️ No available delivery agents found.");
                return;
            }

            // ✅ Step 3: Insert into Orders table
            insertOrderStmt.setInt(1, cust_id);
            insertOrderStmt.setInt(2, restId);
            insertOrderStmt.setInt(3, agent_id);
            insertOrderStmt.executeUpdate();

            // ✅ Step 4: Retrieve the generated order_id
            ResultSet generatedKeys = insertOrderStmt.getGeneratedKeys();
            if (generatedKeys.next()) {
                order_id = generatedKeys.getInt(1);
                System.out.println("✅ Order ID generated: " + order_id);
            } else {
                throw new SQLException("❌ Order ID retrieval failed.");
            }

            // ✅ Step 5: Insert each selected item into Orderdetails table
            for (Map.Entry<Integer, Integer> entry : foodItems.entrySet()) {
                int itemId = entry.getKey();
                int itemQuantity = entry.getValue();
                double itemPrice = 0.0;
                String itemName = "";

                // 🔹 Fetch item_name and item_price from Menu table
                fetchItemStmt.setInt(1, itemId);
                ResultSet itemRs = fetchItemStmt.executeQuery();
                if (itemRs.next()) {
                    itemName = itemRs.getString("item_name");
                    itemPrice = itemRs.getDouble("item_price");
                } else {
                    System.out.println("⚠️ Item ID " + itemId + " not found in Menu.");
                    continue; // Skip if item not found
                }

                double totalPrice = itemPrice * itemQuantity;
                totalBill += totalPrice;
                totalQuantity += itemQuantity;

                // 🔹 Insert into Orderdetails
                insertOrderDetailsStmt.setInt(1, order_id);
                insertOrderDetailsStmt.setString(2, itemName);
                insertOrderDetailsStmt.setInt(3, itemId);
                insertOrderDetailsStmt.setInt(4, itemQuantity);
                insertOrderDetailsStmt.setDouble(5, totalPrice);
                insertOrderDetailsStmt.addBatch();
            }

            insertOrderDetailsStmt.executeBatch(); // Execute batch insert for all items
            conn.commit();

            // ✅ Ask user for invoice generation
            sc.nextLine(); // 🚀 Clear buffer
            System.out.println("\nDo you want to generate an Invoice? (y/n): ");
            String input = sc.nextLine().trim();

            if (input.equalsIgnoreCase("y")) {
                generateInvoice(sc, totalQuantity, order_id, totalBill);
            }

        } catch (SQLException e) {
            System.err.println("❌ Error while processing order: " + e.getMessage());
            e.printStackTrace();
        }
    }

    
    public void viewOrder(String cust_name) {
        String query = "SELECT od.order_id, od.item_name, od.total_price " +
                       "FROM Orderdetails od " +
                       "JOIN Orders o ON od.order_id = o.order_id " +
                       "JOIN Customer c ON o.cust_id = c.cust_id " +
                       "WHERE c.username = ?";

        try (Connection conn = DriverManager.getConnection(dbUrl, USER, PASSWORD);
             PreparedStatement fetchStmt = conn.prepareStatement(query)) {

            fetchStmt.setString(1, cust_name);  
            ResultSet rs = fetchStmt.executeQuery();

            boolean hasOrders = false;
            System.out.println("\n📦 Order Details for " + cust_name + ":");
            System.out.println("+----------+-----------------+-------------+");
            System.out.println("| Order ID | Item Name       | Total Price |");
            System.out.println("+----------+-----------------+-------------+");

            while (rs.next()) {
                hasOrders = true;
                int orderId = rs.getInt("order_id");
                String itemName = rs.getString("item_name");
                double totalPrice = rs.getDouble("total_price");

                System.out.printf("| %-8d | %-15s | ₹%-10.2f |\n", orderId, itemName, totalPrice);
            }

            if (!hasOrders) {
                System.out.println("| ❌ No orders found for this customer.        |");
            }

            System.out.println("+----------+-----------------+-------------+");

        } catch (SQLException e) {
            System.err.println("❌ Error while fetching order details: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public void generateInvoice(Scanner sc, int totalQuantity, int order_id, double total_price) {
        String insertInvoiceQuery = "INSERT INTO Invoice (item_quantity, order_id, total_price, payment_mode) VALUES (?, ?, ?, ?)";

        // ✅ Ask user for payment mode
        System.out.println("Enter Payment Mode (Cash/UPI/Cards/Wallets): ");
        String payment_mode = sc.nextLine().trim();

        try (Connection conn = DriverManager.getConnection(dbUrl, USER, PASSWORD);
             PreparedStatement insertInvoiceStmt = conn.prepareStatement(insertInvoiceQuery)) {

            conn.setAutoCommit(false); // Start transaction

            // ✅ Insert Invoice Data into Database
            insertInvoiceStmt.setInt(1, totalQuantity);
            insertInvoiceStmt.setInt(2, order_id);
            insertInvoiceStmt.setDouble(3, total_price);
            insertInvoiceStmt.setString(4, payment_mode);
            insertInvoiceStmt.executeUpdate();

            conn.commit(); // Commit transaction

            // ✅ Print Invoice
            System.out.println("\n========================================");
            System.out.println("              🧾 INVOICE                ");
            System.out.println("========================================");
            System.out.println(" Order ID      : " + order_id);
            System.out.println(" Total Items   : " + totalQuantity);
            System.out.println(" Total Price   : ₹" + total_price);
            System.out.println(" Payment Mode  : " + payment_mode);
            System.out.println("========================================");
            System.out.println("      ✅ Payment Successful! ✅         ");
            System.out.println("========================================\n");

        } catch (SQLException e) {
            System.err.println("❌ Error while processing invoice: " + e.getMessage());
            e.printStackTrace();
        }
    }
}









