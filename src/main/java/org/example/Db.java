// src/main/java/org/example/Db.java
package org.example;

import java.sql.Connection;
import java.sql.DriverManager;

public class Db {
    public static Connection get() {
        String username = System.getenv("MYSQL_USERNAME");
        String password = System.getenv("MYSQL_PASSWORD");
        String location = System.getenv("DB_LOCATION");  // ie 127.0.0.1:3306/pcparts
        if (username == null || password == null || location == null) {
            throw new IllegalStateException("Please set MYSQL_USERNAME, MYSQL_PASSWORD, and DB_LOCATION in your env.");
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
