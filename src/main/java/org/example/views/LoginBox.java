package org.example.views;

import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.gui2.*;

import java.util.function.BiConsumer;

public class LoginBox extends View {
    private TextBox userBox;
    private TextBox passwordBox;
    private BiConsumer<String, String> action;

    public LoginBox(Window window, WindowBasedTextGUI textGUI, BiConsumer<String, String> action){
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
        buttons.addComponent(new Button("Cancel", ()->window.setComponent(new LoginMenu(window, textGUI).getComponent())));
        buttons.addComponent(new Button("Submit", ()->this.action.accept(userBox.getText(), passwordBox.getText())));
        result.addComponent(buttons);

        return result;
    }
}
