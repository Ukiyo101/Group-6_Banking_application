
package database;

public class DatabaseConfig {

    private static final String DATABASE_NAME = "banking_db";
    private static final String USERNAME = "root";

    // Change this to your MySQL password.
    // Keep it as an empty string if your root account has no password.
    private static final String PASSWORD = "";

    private static final String DATABASE_URL =
            "jdbc:mysql://localhost:3306/" + DATABASE_NAME
            + "?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";

    public static String getDatabaseUrl() {
        return DATABASE_URL;
    }

    public static String getUsername() {
        return USERNAME;
    }

    public static String getPassword() {
        return PASSWORD;
    }
}
