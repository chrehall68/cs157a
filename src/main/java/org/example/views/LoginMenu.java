package org.example.views;

import java.util.function.BiConsumer;

import org.example.dao.UserDao;

import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.gui2.Button;
import com.googlecode.lanterna.gui2.Component;
import com.googlecode.lanterna.gui2.Direction;
import com.googlecode.lanterna.gui2.Label;
import com.googlecode.lanterna.gui2.LinearLayout;
import com.googlecode.lanterna.gui2.Panel;
import com.googlecode.lanterna.gui2.TextBox;
import com.googlecode.lanterna.gui2.Window;
import com.googlecode.lanterna.gui2.WindowBasedTextGUI;
import com.googlecode.lanterna.gui2.dialogs.MessageDialog;

class LoginBox extends View {
    private TextBox userBox;
    private TextBox passwordBox;
    private BiConsumer<String, String> action;

    public LoginBox(Window window, WindowBasedTextGUI textGUI, BiConsumer<String, String> action) {
        super(window, textGUI);
        this.action = action;
        userBox = new TextBox();
        userBox.setPreferredSize(new TerminalSize(30, 1));

        passwordBox = new TextBox();
        passwordBox.setPreferredSize(new TerminalSize(30, 1));
    }

    @Override
    public Component getComponent() {
        Panel result = new Panel();
        result.setLayoutManager(new LinearLayout(Direction.VERTICAL));
        // username: xxx
        // password: xxx
        // cancel submit

        // make username panel
        Panel usernamePanel = new Panel();
        usernamePanel.setLayoutManager(new LinearLayout(Direction.HORIZONTAL));
        usernamePanel.addComponent(new Label("Username:"));
        usernamePanel.addComponent(userBox);
        result.addComponent(usernamePanel);

        // repeat for password
        Panel passwordPanel = new Panel();
        passwordPanel.setLayoutManager(new LinearLayout(Direction.HORIZONTAL));
        passwordPanel.addComponent(new Label("Password:"));
        passwordPanel.addComponent(passwordBox);
        result.addComponent(passwordPanel);

        Panel buttons = new Panel();
        buttons.setLayoutManager(new LinearLayout(Direction.HORIZONTAL));
        buttons.addComponent(
                new Button("Cancel", () -> window.setComponent(new LoginMenu(window, textGUI).getComponent())));
        buttons.addComponent(new Button("Submit", () -> this.action.accept(userBox.getText(), passwordBox.getText())));
        result.addComponent(buttons);

        return result;
    }
}

public class LoginMenu extends View {
    public LoginMenu(Window window, WindowBasedTextGUI textGUI) {
        super(window, textGUI);
    }

    public Component getComponent() {
        Panel panel = new Panel();

        panel.addComponent(new Button("Login",
                () -> window.setComponent(new LoginBox(window, textGUI, this::loginHandler).getComponent())));
        panel.addComponent(new Button("Create User",
                () -> window.setComponent(new LoginBox(window, textGUI, this::createUserHandler).getComponent())));
        panel.addComponent(new Button("Quit", () -> System.exit(0)));

        return panel;
    }

    private void loginHandler(String username, String password) {
        try {
            long userId = new UserDao().login(username, password);
            if (userId != -1) {
                // redirect to main page
                window.setComponent(new Home(window, textGUI, userId).getComponent());
            } else {
                MessageDialog.showMessageDialog(textGUI, "Invalid Credentials",
                        "Username/password combination not found. Please try again.");
            }
        } catch (Exception e) {
            MessageDialog.showMessageDialog(textGUI, "Error", e.getMessage());
        }
    }

    private void createUserHandler(String username, String password) {
        try {
            long userId = new UserDao().createUser(username, password, false);
            // redirect to main page
            // TODO - what if the user is a vendor?
            // they should have an extra option
            window.setComponent(new Home(window, textGUI, userId).getComponent());
        } catch (Exception e) {
            MessageDialog.showMessageDialog(textGUI, "Error", e.getMessage());
        }
    }
}
