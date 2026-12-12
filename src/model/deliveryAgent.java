 package model;
 
 import java.sql.*;

public class deliveryAgent { //extend Account later
     private final static String URL = "jdbc:mysql://localhost:3306/Snapeat";
     protected static String USER = System.getenv().getOrDefault("DELIVERYSYS_DB_USER", "root");
     protected static String PASSWORD = System.getenv().getOrDefault("DELIVERYSYS_DB_PASSWORD", "");
    
    public void viewOrders(String agentUsername) {
            String query = "SELECT o.order_id, c.username AS customer_name, r.rest_name, o.order_status " +
               "FROM Orders o " +
               "JOIN DeliveryAgent a ON o.agent_id = a.agent_id " +
               "JOIN Customer c ON c.username = c.username " +
               "JOIN Restaurant r ON o.rest_id = r.rest_id " +
               "WHERE a.username = ?";

            try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
                 PreparedStatement pstmt = conn.prepareStatement(query)) {

                pstmt.setString(1, agentUsername);
                ResultSet rs = pstmt.executeQuery();

                System.out.println("\n===== Assigned Orders =====");
                boolean hasOrders = false;
                while (rs.next()) {
                    hasOrders = true;
                    int order_id = rs.getInt("order_id");
                    String customer_name = rs.getString("customer_name");
                    String rest_name = rs.getString("rest_name");
         
                    String status = rs.getString("status");
                    System.out.println("Order ID: " + order_id + " | Customer: " + customer_name + 
                                       " | Restaurant: " + rest_name + "| Status: " + status);
                }

                if (!hasOrders) {
                    System.out.println("No orders assigned to you.");
                }

            } catch (SQLException e) {
                System.err.println("❌ Error fetching orders: " + e.getMessage());
                e.printStackTrace();
            }
        }

    
    public void updateOrders(int orderId, String newStatus) {
        String updateQuery = "UPDATE Orders SET order_status = ? WHERE order_id = ?";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(updateQuery)) {

            pstmt.setString(1, newStatus);
            pstmt.setInt(2, orderId);

            int rowsUpdated = pstmt.executeUpdate();
            if (rowsUpdated > 0) {
                System.out.println("✅ Order ID " + orderId + " updated to " + newStatus);
            } else {
                System.out.println("⚠️ Order not found or already updated.");
            }

        } catch (SQLException e) {
            System.err.println("❌ Error updating order status: " + e.getMessage());
            e.printStackTrace();
        }
    }

}