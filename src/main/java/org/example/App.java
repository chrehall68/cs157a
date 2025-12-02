package org.example;
// UI stuff
import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.gui2.*;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.screen.TerminalScreen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;
import com.googlecode.lanterna.terminal.Terminal;

import org.example.dao.UserDao;
import org.example.dao.SellsDao;
import org.example.model.Sell;
import org.example.views.LoginBox;
import org.example.views.LoginMenu;

import java.util.List;

public class App {
    /*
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
    }*/
    public static void main(String[] args) throws Exception{
        // Setup terminal and screen layers
        Terminal terminal = new DefaultTerminalFactory().createHeadlessTerminal();
        Screen screen = new TerminalScreen(terminal);
        screen.startScreen();


        // Create window to hold the panel
        BasicWindow window = new BasicWindow();
        window.setHints(List.of(Window.Hint.CENTERED));

        // Create gui and start gui
        MultiWindowTextGUI gui = new MultiWindowTextGUI(screen, new DefaultWindowManager(), new EmptySpace(TextColor.ANSI.BLUE));
        window.setComponent(new LoginMenu(window, gui).getComponent());
        gui.addWindowAndWait(window);
    }
}
