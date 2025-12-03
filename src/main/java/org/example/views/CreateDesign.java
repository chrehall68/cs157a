package org.example.views;

import java.sql.Date;

import org.example.dao.DesignDao;

import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.gui2.Button;
import com.googlecode.lanterna.gui2.ComboBox;
import com.googlecode.lanterna.gui2.Component;
import com.googlecode.lanterna.gui2.Direction;
import com.googlecode.lanterna.gui2.Label;
import com.googlecode.lanterna.gui2.LinearLayout;
import com.googlecode.lanterna.gui2.Panel;
import com.googlecode.lanterna.gui2.TextBox;
import com.googlecode.lanterna.gui2.Window;
import com.googlecode.lanterna.gui2.WindowBasedTextGUI;
import com.googlecode.lanterna.gui2.dialogs.MessageDialog;

public class CreateDesign extends View {
    private View parent;
    private long userId;

    public CreateDesign(Window window, WindowBasedTextGUI textGUI, long userId, View parent) {
        super(window, textGUI);
        this.parent = parent;
        this.userId = userId;
    }

    @Override
    public Component getComponent() {
        Panel result = new Panel();

        // a design needs nickname, description, visibility, status, and creation date
        // (if built)
        Panel nicknamePanel = new Panel();
        nicknamePanel.setLayoutManager(new LinearLayout(Direction.HORIZONTAL));
        nicknamePanel.addComponent(new Label("Nickname: "));
        TextBox nicknameBox = new TextBox(new TerminalSize(50, 1));
        nicknamePanel.addComponent(nicknameBox);
        result.addComponent(nicknamePanel);

        Panel descriptionPanel = new Panel();
        descriptionPanel.setLayoutManager(new LinearLayout(Direction.HORIZONTAL));
        descriptionPanel.addComponent(new Label("Description: "));
        TextBox descriptionBox = new TextBox(new TerminalSize(50, 5));
        descriptionPanel.addComponent(descriptionBox);
        result.addComponent(descriptionPanel);

        Panel visibilityPanel = new Panel();
        visibilityPanel.setLayoutManager(new LinearLayout(Direction.HORIZONTAL));
        visibilityPanel.addComponent(new Label("Visibility: "));
        ComboBox<String> visibilityBox = new ComboBox<String>();
        visibilityBox.addItem("public");
        visibilityBox.addItem("private");
        visibilityBox.setSelectedIndex(0);
        visibilityPanel.addComponent(visibilityBox);
        result.addComponent(visibilityPanel);

        Panel creationPanel = new Panel();
        creationPanel.setLayoutManager(new LinearLayout(Direction.HORIZONTAL));
        TextBox creationBox = new TextBox(new TerminalSize(50, 1));

        Panel statusPanel = new Panel();
        statusPanel.setLayoutManager(new LinearLayout(Direction.HORIZONTAL));
        statusPanel.addComponent(new Label("Status: "));
        ComboBox<String> statusBox = new ComboBox<String>();
        statusBox.addItem("planning");
        statusBox.addItem("assembling");
        statusBox.addItem("built");
        statusBox.setSelectedIndex(0);
        statusBox.addListener((selected, previous, unused) -> {
            if (selected == 2) {
                creationPanel.addComponent(new Label("Creation date (YYYY-MM-DD): "));
                creationPanel.addComponent(creationBox);
            } else {
                creationPanel.removeAllComponents();
            }
        });
        statusPanel.addComponent(statusBox);
        result.addComponent(statusPanel);
        result.addComponent(creationPanel);

        // actions
        Panel actionPanel = new Panel();
        actionPanel.setLayoutManager(new LinearLayout(Direction.HORIZONTAL));
        actionPanel.addComponent(new Button("Cancel", () -> window.setComponent(parent.getComponent())));
        actionPanel.addComponent(new Button("Submit", () -> {
            Date creationDate = null;
            if (statusBox.getSelectedItem().equals("built")) {
                try {
                    creationDate = Date.valueOf(creationBox.getText());
                } catch (Exception e) {
                    MessageDialog.showMessageDialog(textGUI, "Error", "Invalid date format.");
                    return;
                }
            }
            try {
                boolean success = new DesignDao().createDesign(userId, nicknameBox.getText(), descriptionBox.getText(),
                        visibilityBox.getSelectedItem(), statusBox.getSelectedItem(), creationDate);
                if (success) {
                    MessageDialog.showMessageDialog(textGUI, "Success", "Sucessfully created design");
                    window.setComponent(parent.getComponent());
                } else {
                    MessageDialog.showMessageDialog(textGUI, "Error", "Failed to create design");
                }
            } catch (Exception e) {
                MessageDialog.showMessageDialog(textGUI, "Error", e.getMessage());
            }
        }));
        result.addComponent(actionPanel);

        return result;
    }
}
