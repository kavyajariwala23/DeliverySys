package storage;

import java.sql.*;
import java.util.*;

public class initializeData{
    storage store = new storage();

    public void tableCreation() {
        store.createTable("User", 
        "username VARCHAR(100) PRIMARY KEY, " +
        "password VARCHAR(255) NOT NULL, " +
        "type VARCHAR(50) NOT NULL"
        );

        store.createTable("Customer", 
            "cust_id INT AUTO_INCREMENT PRIMARY KEY, " +
            "username VARCHAR(100) UNIQUE NOT NULL, " +  
            "ph_no VARCHAR(15) NOT NULL, " +
            "home_add TEXT, " +
            "other_add TEXT, " +
            "FOREIGN KEY (username) REFERENCES User(username) ON DELETE CASCADE"
        ); 

        store.createTable("Restaurant", 
            "rest_id INT AUTO_INCREMENT PRIMARY KEY, " +
            "rest_name VARCHAR(100) NOT NULL, " +       
            "username VARCHAR(100) NOT NULL, " + 
            "FOREIGN KEY (username) REFERENCES User(username) ON DELETE CASCADE"
        );

        store.createTable("DeliveryAgent", 
            "agent_id INT AUTO_INCREMENT PRIMARY KEY, " +
            "username VARCHAR(100) UNIQUE NOT NULL, " +  // 🔹 Username instead of agent_name
            "ph_no VARCHAR(15) NOT NULL, " +
            "FOREIGN KEY (username) REFERENCES User(username) ON DELETE CASCADE"
        );


        store.createTable("Branch", 
            "b_name VARCHAR(255) PRIMARY KEY, " + 
            "rest_id INT, " +
            "area VARCHAR(255) NOT NULL, " +
            "b_photo VARCHAR(255), " + 
            "ratings DECIMAL(3,2), " +
            "FOREIGN KEY (rest_id) REFERENCES Restaurant(rest_id) ON DELETE CASCADE"
        );

        

        store.createTable("Menu", 
            "item_id INT  PRIMARY KEY, " +
            "rest_id INT, " +
            "item_name VARCHAR(255) NOT NULL, " +
            "item_price DECIMAL(10,2) NOT NULL, " +
            "FOREIGN KEY (rest_id) REFERENCES Restaurant(rest_id) ON DELETE CASCADE"
        );

        store.createTable("Orders", 
            "order_id INT AUTO_INCREMENT PRIMARY KEY, " +
            "rest_id INT, " +  
            "cust_id INT, " +
            "agent_id INT, " +
            "order_status ENUM('Pending', 'Preparing', 'Out for Delivery', 'Delivered') DEFAULT 'Pending', " +
            "order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
            "FOREIGN KEY (rest_id) REFERENCES Restaurant(rest_id) ON DELETE CASCADE, " +
            "FOREIGN KEY (cust_id) REFERENCES Customer(cust_id) ON DELETE CASCADE, " +
            "FOREIGN KEY (agent_id) REFERENCES DeliveryAgent(agent_id) ON DELETE SET NULL"
        );

        store.createTable("Orderdetails", 
            "detail_id INT AUTO_INCREMENT PRIMARY KEY, " +
            "order_id INT, " +
            "item_name VARCHAR(255) NOT NULL, " + 
            "item_id INT, " +
            "item_quantity INT DEFAULT 1, " +
            "total_price DECIMAL(10,2), " +
            "FOREIGN KEY (order_id) REFERENCES Orders(order_id) ON DELETE CASCADE, " +
            "FOREIGN KEY (item_id) REFERENCES Menu(item_id) ON DELETE CASCADE, " +  
            "INDEX(order_id)"
        );

        store.createTable("Invoice", 
            "invoice_id INT AUTO_INCREMENT PRIMARY KEY, " +
            "item_quantity INT NOT NULL, " +
            "order_id INT, " +
            "total_price DECIMAL(10,2) NOT NULL, " +
            "payment_mode VARCHAR(50) NOT NULL, " +
            "FOREIGN KEY (order_id) REFERENCES Orders(order_id) ON DELETE CASCADE"
        );
    }
    public void addCustomerDetails(Connection conn, String username, Scanner sc) throws SQLException {
        System.out.print("Enter Phone Number: ");
        String phone = sc.nextLine();
        System.out.print("Enter Home Address: ");
        String homeAddress = sc.nextLine();
        System.out.print("Enter Other Address (or press enter to skip): ");
        String otherAddress = sc.nextLine();

        String query = "INSERT INTO Customer (username, ph_no, home_add, other_add) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, username);
            pstmt.setString(2, phone);
            pstmt.setString(3, homeAddress);
            pstmt.setString(4, otherAddress.isEmpty() ? null : otherAddress);
            pstmt.executeUpdate();
        }
    }

    public void addRestaurantDetails(Connection conn, String username, Scanner sc) throws SQLException {
        System.out.print("Enter Restaurant Name: ");
        String restName = sc.nextLine();

        String query = "INSERT INTO Restaurant (username, rest_name) VALUES (?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, username);
            pstmt.setString(2, restName);
            pstmt.executeUpdate();
        }
    }

    public void addDeliveryAgentDetails(Connection conn, String username, Scanner sc) throws SQLException {
        System.out.print("Enter Phone Number: ");
        String phone = sc.nextLine();

        String query = "INSERT INTO DeliveryAgent (username, ph_no) VALUES (?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, username);
            pstmt.setString(2, phone);
            pstmt.executeUpdate();
        }
    }

}
