package org.example;

import java.sql.Connection;

import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * Hello world!
 *
 */
public class App 
{
    public static void main( String[] args )
    {
        String username = System.getenv("MYSQL_USERNAME");
        String password = System.getenv("MYSQL_PASSWORD");
        System.out.println( "Logging in to database with user " + username + " and password " + password);
        try{
            Connection c = DriverManager.getConnection("jdbc:mysql://127.0.0.1:3306/pcparts", username, password);
            PreparedStatement s = c.prepareStatement("SELECT COUNT(*) as cnt FROM User WHERE user_id = ?;");
            s.setInt(1, 2);
            ResultSet r = s.executeQuery();
            while (r.next()){
                System.out.println(r.getInt("cnt"));
            }
            r.close();
            s.close();
            c.close();
        } catch (Exception e){
            System.out.println("failed to connect");
            e.printStackTrace();
        }
    }
}
