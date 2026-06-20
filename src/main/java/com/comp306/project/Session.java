package com.comp306.project;

public final class Session {
    private static String role = "Admin";
    private static String username = "admin";
    private static String loginId = "admin";
    private static String activeMemberId = "";

    private Session() {
    }

    public static String getRole() {
        return role;
    }

    public static void setRole(String role) {
        Session.role = role;
    }

    public static String getUsername() {
        return username;
    }

    public static void setUsername(String username) {
        Session.username = username == null || username.isBlank() ? "guest" : username;
    }

    public static String getLoginId() {
        return loginId;
    }

    public static void setLoginId(String loginId) {
        Session.loginId = loginId == null || loginId.isBlank() ? "guest" : loginId.trim();
    }

    public static void startAdminSession(String adminId) {
        role = "Admin";
        loginId = adminId == null || adminId.isBlank() ? "admin" : adminId.trim();
        username = loginId;
        activeMemberId = "";
    }

    public static void startUserSession(String memberId) {
        role = "User";
        loginId = memberId == null || memberId.isBlank() ? "unknown-member" : memberId.trim();
        username = loginId;
        activeMemberId = loginId;
    }

    public static boolean isAdmin() {
        return "Admin".equalsIgnoreCase(role);
    }

    public static boolean isUser() {
        return "User".equalsIgnoreCase(role);
    }

    public static String getActiveMemberId() {
        return activeMemberId;
    }

    public static void setActiveMemberId(String activeMemberId) {
        Session.activeMemberId = activeMemberId == null ? "" : activeMemberId.trim();
    }

    public static boolean hasActiveMemberId() {
        return !activeMemberId.isBlank();
    }
}
