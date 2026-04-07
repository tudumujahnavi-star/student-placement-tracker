package com.placement.tracker.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.nio.file.Files;
import java.nio.file.Paths;

public class SetupDb {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
        try (Connection conn = DriverManager.getConnection(url, "root", "Myk@@##5");
             Statement stmt = conn.createStatement()) {
            
            String sql = new String(Files.readAllBytes(Paths.get("schema.sql")));
            String[] queries = sql.split(";");
            for (String query : queries) {
                if (query.trim().length() > 0) {
                    stmt.execute(query.trim());
                    System.out.println("Executed successfully.");
                }
            }
            System.out.println("DATABASE FULLY DEPLOYED TO MYSQL! OK!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
