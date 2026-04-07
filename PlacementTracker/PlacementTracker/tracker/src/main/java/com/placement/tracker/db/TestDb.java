package com.placement.tracker.db;
import java.sql.DriverManager;
import java.sql.Connection;

public class TestDb {
    public static void main(String[] args) {
        String[] users = {"root", "admin", "user", "yasas"};
        String url = "jdbc:mysql://localhost:3306/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
        for (String u : users) {
            try {
                Connection c = DriverManager.getConnection(url, u, "Myk@@##5");
                System.out.println("SUCCESS_USER=" + u);
                System.exit(0);
            } catch (Exception e) {
                // ignore
            }
        }
        System.out.println("ALL_USERS_FAILED");
    }
}
