package org.example;
import org.example.dao.UserDao;
import org.example.dao.SellsDao;
import org.example.model.Sell;

import java.util.List;

public class App {
    public static void main(String[] args) {
        try {
            // quick health check (read-only)
            SellsDao dao = new SellsDao();
            List<Sell> vendor1 = dao.listByVendor(1); 
            System.out.println("Sells rows for vendor 1: " + vendor1.size());

            // UserDao read-only health check (runs a login query for a non-existent user).
            UserDao userDao = new UserDao();
            boolean loginResult = userDao.login("health_check_user_nonexistent", "no-password");
            System.out.println("UserDao login query executed, returned: " + loginResult);

            System.out.println("OK");
        } catch (Exception e) {
            System.out.println("App smoke-test failed:");
            e.printStackTrace();
        }
    }
}
