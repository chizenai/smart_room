package com.zixishi.server.context;

public class UserContext {
    
    private static final ThreadLocal<Long> userId = new ThreadLocal<>();
    private static final ThreadLocal<String> userType = new ThreadLocal<>();
    private static final ThreadLocal<String> role = new ThreadLocal<>();
    
    public static void setUserId(Long id) {
        userId.set(id);
    }
    
    public static Long getUserId() {
        return userId.get();
    }
    
    public static void setUserType(String type) {
        userType.set(type);
    }
    
    public static String getUserType() {
        return userType.get();
    }
    
    public static void setRole(String userRole) {
        role.set(userRole);
    }
    
    public static String getRole() {
        return role.get();
    }
    
    public static void clear() {
        userId.remove();
        userType.remove();
        role.remove();
    }
}
