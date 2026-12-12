package storage;

import java.sql.*;
import java.util.Collections;

public class storage {
    
    private static final String URL = "jdbc:mysql://localhost:3306/";
    private static final String USER = System.getenv().getOrDefault("DELIVERYSYS_DB_USER", "root");
    private static final String PASSWORD = System.getenv().getOrDefault("DELIVERYSYS_DB_PASSWORD", "");
    private static final String DATABASE_NAME = "Snapeat";

    public void initializeDatabase() {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement()) {
            
            String checkDatabaseQuery = "SHOW DATABASES LIKE '" + DATABASE_NAME + "'";
            ResultSet rs = stmt.executeQuery(checkDatabaseQuery);

            if (rs.next()) {
                System.out.println("Database '" + DATABASE_NAME + "' already exists.");
            } else {
                // Create database if it does not exist
                String createDatabaseQuery = "CREATE DATABASE " + DATABASE_NAME;
                stmt.executeUpdate(createDatabaseQuery);
                System.out.println("Database '" + DATABASE_NAME + "' created successfully!");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void createTable(String tableName, String tableSchema) {
        String createTableQuery = "CREATE TABLE IF NOT EXISTS " + tableName + " (" + tableSchema + ")";
        String dbUrl = URL + DATABASE_NAME;
        
        try (Connection conn = DriverManager.getConnection(dbUrl, USER, PASSWORD);
             Statement stmt = conn.createStatement()) {
            
            stmt.executeUpdate(createTableQuery);
            System.out.println("Table '" + tableName + "' created successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void insert(String tableName, String columns, Object... values) {
        String dbUrl = URL + DATABASE_NAME;

        String placeholders = String.join(", ", Collections.nCopies(values.length, "?"));
        String insertQuery = "INSERT INTO " + tableName + " (" + columns + ") VALUES (" + placeholders + ")";
        String[] columnArray = columns.split(",");

        // Construct check query correctly with proper spacing
        String checkQuery = "SELECT COUNT(*) FROM " + tableName + " WHERE " 
                            + String.join(" = ? AND ", columnArray) + " = ?";

        try (Connection conn = DriverManager.getConnection(dbUrl, USER, PASSWORD);
             PreparedStatement checkStmt = conn.prepareStatement(checkQuery);
             PreparedStatement pstmt = conn.prepareStatement(insertQuery)) {

            for (int j = 0; j < values.length; j++) {
                if (values[j] instanceof ResultSet) {
                    throw new IllegalArgumentException("❌ ERROR: Cannot insert a ResultSet into the database!");
                }
                checkStmt.setObject(j + 1, values[j]); 
            }

            ResultSet rs = checkStmt.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) {
                System.out.println("⚠️ Row already exists in " + tableName + ", skipping...");
                return; // ✅ Instead of stopping everything, just skip this insert
            }

            // Set parameters for insertion
            for (int j = 0; j < values.length; j++) {
                pstmt.setObject(j + 1, values[j]);
            }

            int rowsInserted = pstmt.executeUpdate();
            if (rowsInserted > 0) {
                System.out.println("✅ Inserted successfully into " + tableName);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    
    public void showTables() {
        String query = "SHOW TABLES";
        String dbUrl = URL + DATABASE_NAME;
        try (Connection conn = DriverManager.getConnection(dbUrl, USER, PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            System.out.println("Tables in the database:");
            while (rs.next()) {
                System.out.println("- " + rs.getString(1));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public void displayTable(String tableName) {
        String query = "SELECT * FROM " + tableName;
        String dbUrl = URL + DATABASE_NAME;
        try (Connection conn = DriverManager.getConnection(dbUrl, USER, PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            // Get column names
            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();

            // Print column headers
            for (int i = 1; i <= columnCount; i++) {
                System.out.print(metaData.getColumnName(i) + "\t");
            }
            System.out.println();

            // Print rows
            while (rs.next()) {
                for (int i = 1; i <= columnCount; i++) {
                    System.out.print(rs.getString(i) + "\t");
                }
                System.out.println();
            }
        } catch (SQLException e) {
            System.out.println("Error: Table '" + tableName + "' not found.");
            e.printStackTrace();
        }
    }
    
    public void delete(String tableName, String conditionColumn, Object conditionValue) {
        String dbUrl = URL + DATABASE_NAME;
    
        String deleteQuery = "DELETE FROM " + tableName + " WHERE " + conditionColumn + " = ?";

        try (Connection conn = DriverManager.getConnection(dbUrl, USER, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(deleteQuery)) {

            pstmt.setObject(1, conditionValue);
            int rowsDeleted = pstmt.executeUpdate();

            if (rowsDeleted > 0) {
                System.out.println("✅ Successfully deleted from " + tableName);
            } else {
                System.out.println("⚠️ No matching record found.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public static void update() {
        
    }
}
