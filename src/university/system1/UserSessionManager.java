
package university.system1;

public class UserSessionManager {
    private static int userId;
    private static String userType; // "ADMIN", "FACULTY", "STUDENT"
    private static String userName;
    
    public static void setUser(int id, String type, String name) {
        userId = id;
        userType = type;
        userName = name;
    }
    
    public static int getUserId() { return userId; }
    public static String getUserType() { return userType; }
    public static String getUserName() { return userName; }
    
    public static boolean isAdmin() { return "ADMIN".equals(userType); }
    public static boolean isFaculty() { return "FACULTY".equals(userType); }
    public static boolean isStudent() { return "STUDENT".equals(userType); }
    
    public static void logout() {
        userId = 0;
        userType = null;
        userName = null;
    }
}
