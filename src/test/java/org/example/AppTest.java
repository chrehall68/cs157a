package org.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.Properties;

import org.example.dao.UserDao;

import junit.framework.Test;
import junit.framework.TestCase;
import junit.framework.TestSuite;

/**
 * Unit test for simple App.
 */
public class AppTest
        extends TestCase {
    /**
     * Create the test case
     *
     * @param testName name of the test case
     */
    public AppTest(String testName) {
        super(testName);
        Properties props = new Properties();
        props.setProperty("MYSQL_USERNAME", "root");
        props.setProperty("MYSQL_PASSWORD", "password");
        props.setProperty("DB_LOCATION", "127.0.0.1:3306/pcparts");
        Db.setProperties(props);
    }

    /**
     * @return the suite of tests being tested
     */
    public static Test suite() {
        return new TestSuite(AppTest.class);
    }

    /**
     * Cleans up any users in Users db
     */
    private void cleanupUser(String displayName) {
        try (Connection c = Db.get();
                PreparedStatement ps = c.prepareStatement("DELETE FROM `User` WHERE display_name = ?")) {
            ps.setString(1, displayName);
            ps.executeUpdate();
        } catch (Exception ignored) {
        }
    }

    public void testCreateUserAndLogin() throws Exception {
        UserDao dao = new UserDao();
        String name = "testuser_" + System.currentTimeMillis();
        String pass = "pw123";

        try {
            long id = dao.createUser(name, pass, /* isAdmin */ false);
            assertTrue("user_id should be > 0", id > 0);

            assertEquals("login should succeed with correct password", id, dao.login(name, pass));
            assertEquals("login should fail with wrong password", -1, dao.login(name, pass + "_wrong"));
        } finally {
            cleanupUser(name);
        }
    }
}