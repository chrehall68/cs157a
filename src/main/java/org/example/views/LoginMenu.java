package org.example.views;

import com.googlecode.lanterna.gui2.*;
import com.googlecode.lanterna.gui2.dialogs.MessageDialog;
import com.googlecode.lanterna.gui2.dialogs.MessageDialogButton;
import com.googlecode.lanterna.gui2.menu.Menu;
import com.googlecode.lanterna.gui2.menu.MenuItem;

public class LoginMenu implements  View {
    @Override
    public Component getComponent(Window window) {
        Panel panel = new Panel();

        panel.addComponent(new Button("Login", ()->{
            window.setComponent(new LoginBox().getComponent(window));
        }));
        panel.addComponent(new Button("Create User", ()->{
            window.setComponent(new LoginBox().getComponent(window));
        }));
        panel.addComponent(new Button("Quit", ()->{
            System.exit(0);
        }));

        return panel;
    }
}
