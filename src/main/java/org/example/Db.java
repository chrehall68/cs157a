// src/main/java/org/example/Db.java
package org.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;

public class Db {
    private static Properties properties;

    public static void setProperties(Properties props) {
        properties = props;
    }

    public static Connection get() {
        // properties should have
        // MYSQL_USERNAME, MYSQL_PASSWORD, DB_LOCATION
        // DB_LOCATION should be something like 127.0.0.1:3306/pcparts
        String username = properties.getProperty("MYSQL_USERNAME");
        String password = properties.getProperty("MYSQL_PASSWORD");
        String location = properties.getProperty("DB_LOCATION");
        if (username == null || password == null || location == null) {
            throw new IllegalStateException(
                    "Please set MYSQL_USERNAME, MYSQL_PASSWORD, and DB_LOCATION in your app.properties.");
        }

        try {
            return DriverManager.getConnection("jdbc:mysql://" + location, username, password);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static void main(String[] args) {
        try (Connection ignored = get()) {
            System.out.println("Connected!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
