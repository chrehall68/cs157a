package org.example.views;

import org.example.dao.DesignDao;
import org.example.model.Design;

import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.gui2.Borders;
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

public class DesignView extends View {
    private int designId;
    private View parent;

    public DesignView(Window window, WindowBasedTextGUI textGUI, int designId, View parent) {
        super(window, textGUI);
        this.designId = designId;
        this.parent = parent;
    }

    public Component getComponent() {
        Design design = null;
        try {
            design = new DesignDao().getDesign(designId);
        } catch (Exception e) {
            MessageDialog.showMessageDialog(textGUI, "Error", e.getMessage());
            // and redirect back
            window.setComponent(parent.getComponent());
            return new Panel();
        }

        final Design finalDesign = design;

        // succeeded
        Panel result = new Panel();
        result.setLayoutManager(new LinearLayout(Direction.VERTICAL));
        result.withBorder(Borders.singleLine("Design id: " + design.designId()));

        Panel nicknamePanel = new Panel();
        nicknamePanel.setLayoutManager(new LinearLayout(Direction.HORIZONTAL));
        nicknamePanel.addComponent(new Label("Nickname: "));
        TextBox nicknameBox = new TextBox(new TerminalSize(50, 1), design.nickname());
        nicknamePanel.addComponent(nicknameBox);
        result.addComponent(nicknamePanel);

        Panel descriptionPanel = new Panel();
        descriptionPanel.setLayoutManager(new LinearLayout(Direction.HORIZONTAL));
        descriptionPanel.addComponent(new Label("Description: "));
        TextBox descriptionBox = new TextBox(new TerminalSize(50, 5), design.description());
        descriptionPanel.addComponent(descriptionBox);
        result.addComponent(descriptionPanel);

        Panel visibilityPanel = new Panel();
        visibilityPanel.setLayoutManager(new LinearLayout(Direction.HORIZONTAL));
        visibilityPanel.addComponent(new Label("Visibility: "));
        ComboBox<String> visibilityBox = new ComboBox<String>();
        visibilityBox.addItem("public");
        visibilityBox.addItem("private");
        visibilityBox.setSelectedIndex(design.visibility().equals("public") ? 0 : 1);
        visibilityPanel.addComponent(visibilityBox);
        result.addComponent(visibilityPanel);

        Panel statusPanel = new Panel();
        statusPanel.setLayoutManager(new LinearLayout(Direction.HORIZONTAL));
        statusPanel.addComponent(new Label("Status: "));
        ComboBox<String> statusBox = new ComboBox<String>();
        statusBox.addItem("planning");
        statusBox.addItem("assembling");
        statusBox.addItem("built");
        if (design.status().equals("planning")) {
            statusBox.setSelectedIndex(0);
        } else if (design.status().equals("assembling")) {
            statusBox.setSelectedIndex(1);
        } else {
            statusBox.setSelectedIndex(2);
        }
        statusPanel.addComponent(statusBox);
        result.addComponent(statusPanel);

        if (design.status().equals("built")) {
            result.addComponent(new Label("Built date: " + design.creationDate()));
        }

        // actions
        Panel actionPanel = new Panel();
        actionPanel.setLayoutManager(new LinearLayout(Direction.HORIZONTAL));
        actionPanel.addComponent(new Button("Back", () -> window.setComponent(parent.getComponent())));
        actionPanel.addComponent(new Button("Save", () -> {
            try {
                new DesignDao().updateDesign(designId, nicknameBox.getText(), descriptionBox.getText(),
                        visibilityBox.getSelectedItem(),
                        statusBox.getSelectedItem(),
                        finalDesign.creationDate());
                MessageDialog.showMessageDialog(textGUI, "Success", "Design saved.");
                window.setComponent(new DesignView(window, textGUI, designId, parent).getComponent());
            } catch (Exception e) {
                MessageDialog.showMessageDialog(textGUI, "Error", e.getMessage());
            }
        }));
        actionPanel.addComponent(new Button("Tags",
                () -> window.setComponent(new TagView(window, textGUI, designId, false, this).getComponent())));
        actionPanel.addComponent(new Button("Parts",
                () -> window.setComponent(new DesignPartView(window, textGUI, designId, false, this).getComponent())));
        actionPanel.addComponent(new Button("Delete", () -> {
            try {
                new DesignDao().deleteDesign(designId);
                MessageDialog.showMessageDialog(textGUI, "Success", "Design deleted.");
                window.setComponent(parent.getComponent());
            } catch (Exception e) {
                MessageDialog.showMessageDialog(textGUI, "Error", e.getMessage());
            }
        }));

        result.addComponent(actionPanel);

        return result;
    }
}
