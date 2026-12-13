
package database;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class DatabaseConfig {

    private static final Properties properties = new Properties();

    static {
        try (FileInputStream input =
                new FileInputStream("config.properties")) {

            properties.load(input);

        } catch (IOException e) {
            throw new ExceptionInInitializerError(
                    "Cannot load config.properties: " + e.getMessage()
            );
        }
    }

    public static String getHost() {
        return properties.getProperty("db.host");
    }

    public static String getPort() {
        return properties.getProperty("db.port");
    }

    public static String getDatabase() {
        return properties.getProperty("db.name");
    }

    public static String getUsername() {
        return properties.getProperty("db.username");
    }

    public static String getPassword() {
        return properties.getProperty("db.password");
    }

    public static String getServerUrl() {
        return "jdbc:mysql://" + getHost() + ":" + getPort() + "/";
    }

    public static String getDatabaseUrl() {
        return getServerUrl() + "`" + getDatabase() + "`";
    }
}
