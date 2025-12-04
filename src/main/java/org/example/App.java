package org.example;

import java.io.FileInputStream;
import java.util.List;
import java.util.Properties;

import org.example.views.LoginMenu;

// UI stuff
import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.gui2.BasicWindow;
import com.googlecode.lanterna.gui2.DefaultWindowManager;
import com.googlecode.lanterna.gui2.EmptySpace;
import com.googlecode.lanterna.gui2.MultiWindowTextGUI;
import com.googlecode.lanterna.gui2.Window;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.screen.TerminalScreen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;
import com.googlecode.lanterna.terminal.Terminal;

public class App {
    public static void main(String[] args) throws Exception {
        // just check that the properties file exists
        Properties properties = new Properties();
        try {
            properties.load(new FileInputStream("app.properties"));
            Db.setProperties(properties);
        } catch (Exception e) {
            System.out.println(
                    "Error reading properties file. Make sure that there is a file named app.properties in the current directory.");
            System.exit(1);
        }
        if (properties.containsKey("TUI") && properties.getProperty("TUI").toLowerCase().equals("true")) {

            // Setup terminal and screen layers
            Terminal terminal = new DefaultTerminalFactory().createHeadlessTerminal();
            Screen screen = new TerminalScreen(terminal);
            screen.startScreen();

            // Create window to hold the panel
            BasicWindow window = new BasicWindow();
            window.setHints(List.of(Window.Hint.CENTERED));

            // Create gui and start gui
            MultiWindowTextGUI gui = new MultiWindowTextGUI(screen, new DefaultWindowManager(),
                    new EmptySpace(TextColor.ANSI.BLUE));
            window.setComponent(new LoginMenu(window, gui).getComponent());
            gui.addWindowAndWait(window);
        } else {
            new ScannerApp().run();
        }
    }
}
