package org.example;

import junit.framework.Test;
import junit.framework.TestCase;
import junit.framework.TestSuite;
import org.example.dao.UserDao;
import java.sql.Connection;
import java.sql.PreparedStatement;

/**
 * Unit test for simple App.
 */
public class AppTest 
    extends TestCase
{
    /**
     * Create the test case
     *
     * @param testName name of the test case
     */
    public AppTest( String testName )
    {
        super( testName );
    }

    /**
     * @return the suite of tests being tested
     */
    public static Test suite()
    {
        return new TestSuite( AppTest.class );
    }

    /**
     * Rigourous Test :-)
     */
    public void testApp()
    {
        assertTrue( true );
    }

    /**
     * Cleans up any users in Users db
     */
    private void cleanupUser(String displayName) {
        try (Connection c = Db.get();
            PreparedStatement ps = c.prepareStatement("DELETE FROM `User` WHERE display_name = ?")) {
            ps.setString(1, displayName);
            ps.executeUpdate();
        } catch (Exception ignored) {}
    }

    public void testCreateUserAndLogin() throws Exception {
        UserDao dao = new UserDao();
        String name = "testuser_" + System.currentTimeMillis();
        String pass = "pw123";

        try {
            long id = dao.createUser(name, pass, /*isAdmin*/ false);
            assertTrue("user_id should be > 0", id > 0);

            assertTrue("login should succeed with correct password", dao.login(name, pass));
            assertFalse("login should fail with wrong password", dao.login(name, pass + "_wrong"));
        } finally {
            cleanupUser(name);
        }
    }
}