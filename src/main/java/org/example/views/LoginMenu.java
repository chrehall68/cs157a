package org.example.views;

import com.googlecode.lanterna.gui2.*;
import com.googlecode.lanterna.gui2.dialogs.MessageDialog;
import org.example.dao.UserDao;

public class LoginMenu extends   View {
    public LoginMenu(Window window, WindowBasedTextGUI textGUI){
        super(window, textGUI);
    }
    public Component getComponent() {
        Panel panel = new Panel();

        panel.addComponent(new Button("Login", ()->
            window.setComponent(new LoginBox(window, textGUI, this::loginHandler).getComponent())
        ));
        panel.addComponent(new Button("Create User", ()->
            window.setComponent(new LoginBox(window, textGUI, this::createUserHandler).getComponent())
        ));
        panel.addComponent(new Button("Quit", ()->
            System.exit(0)
        ));

        return panel;
    }

    private void loginHandler(String username, String password){
        try{
            boolean result = new UserDao().login(username, password);
            if (result){
                // redirect to main page
            } else {
                MessageDialog.showMessageDialog(textGUI, "Invalid Credentials", "Username/password combination not found. Please try again.");
            }
        } catch (Exception e){
            MessageDialog.showMessageDialog(textGUI, "Error", e.getMessage());
        }
    }

    private void createUserHandler(String username, String password){
        try{
            new UserDao().createUser(username, password, false);
            // redirect to main page
        } catch (Exception e){
            MessageDialog.showMessageDialog(textGUI, "Error", e.getMessage());
        }
    }
}
