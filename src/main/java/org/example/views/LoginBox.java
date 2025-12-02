package org.example.views;

import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.gui2.*;

public class LoginBox implements View {
    private TextBox userBox;
    private TextBox passwordBox;

    public LoginBox(){
        userBox = new TextBox();
        userBox.setPreferredSize(new TerminalSize(30, 1));

        passwordBox = new TextBox();
        passwordBox.setPreferredSize(new TerminalSize(30, 1));
    }

    public final TextBox getUserBox() {
        return userBox;
    }
    public final TextBox getPasswordBox() {
        return passwordBox;
    }

    @Override
    public Component getComponent(Window window) {
        Panel result = new Panel();
        result.setLayoutManager(new LinearLayout(Direction.VERTICAL));
        // username: xxx
        // password: xxx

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

        return result;
    }
}
