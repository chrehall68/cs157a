// src/main/java/org/example/Db.java
package org.example;

import java.sql.Connection;
import java.sql.DriverManager;

public class Db {
    private static final String URL = "jdbc:mysql://127.0.0.1:3306/pcparts";

    public static Connection get() {
        String username = System.getenv("MYSQL_USERNAME");
        String password = System.getenv("MYSQL_PASSWORD");
        if (username == null || password == null) {
            throw new IllegalStateException("Set MYSQL_USERNAME and MYSQL_PASSWORD in your Run Configuration.");
        }

        try {
            System.out.println("Connecting to database as " + username + " …");
            return DriverManager.getConnection(URL, username, password);
        } catch (Exception e) {
            System.out.println("failed to connect");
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
