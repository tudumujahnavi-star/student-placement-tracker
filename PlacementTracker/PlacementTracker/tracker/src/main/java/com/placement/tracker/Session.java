package com.placement.tracker;

public class Session {
    private static Integer currentUserId;
    private static String currentUserRole;
    private static String currentUsername;

    public static void login(int id, String username, String role) {
        currentUserId = id;
        currentUsername = username;
        currentUserRole = role;
    }

    public static void logout() {
        currentUserId = null;
        currentUsername = null;
        currentUserRole = null;
    }

    public static Integer getCurrentUserId() { return currentUserId; }
    public static String getCurrentUserRole() { return currentUserRole; }
    public static String getCurrentUsername() { return currentUsername; }
    public static boolean isAdmin() { return "ADMIN".equals(currentUserRole); }
    public static boolean isStudent() { return "STUDENT".equals(currentUserRole); }
}
