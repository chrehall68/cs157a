package org.example.views;

import org.example.dao.DesignDao;
import org.example.model.AnonymizedDesign;

import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.gui2.Borders;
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

public class AnonymizedDesignView extends View {
    private int designId;
    private View parent;

    public AnonymizedDesignView(Window window, WindowBasedTextGUI textGUI, int designId, View parent) {
        super(window, textGUI);
        this.designId = designId;
        this.parent = parent;
    }

    public Component getComponent() {
        AnonymizedDesign design;
        try {
            design = new DesignDao().getAnonymizedDesign(designId);
        } catch (Exception e) {
            MessageDialog.showMessageDialog(textGUI, "Error", e.getMessage());
            // and redirect back
            window.setComponent(parent.getComponent());
            return new Panel();
        }

        // succeeded
        Panel result = new Panel();
        result.setLayoutManager(new LinearLayout(Direction.VERTICAL));
        result.withBorder(Borders.singleLine("Design id: " + design.designId()));

        result.addComponent(new Label("Nickname: " + design.nickname()));

        Panel descriptionPanel = new Panel();
        descriptionPanel.setLayoutManager(new LinearLayout(Direction.HORIZONTAL));
        descriptionPanel.addComponent(new Label("Description: "));
        TextBox descriptionBox = new TextBox(new TerminalSize(50, 5), design.description());
        descriptionBox.setReadOnly(true);
        descriptionPanel.addComponent(descriptionBox);
        result.addComponent(descriptionPanel);

        result.addComponent(new Label("Status: " + design.status()));

        if (design.status().equals("built")) {
            result.addComponent(new Label("Built date: " + design.creationDate()));
        }

        // actions
        Panel actionPanel = new Panel();
        actionPanel.setLayoutManager(new LinearLayout(Direction.HORIZONTAL));
        actionPanel.addComponent(new Button("Back", () -> window.setComponent(parent.getComponent())));
        actionPanel.addComponent(new Button("Tags",
                () -> window.setComponent(new TagView(window, textGUI, designId, true, parent).getComponent())));
        actionPanel.addComponent(new Button("Parts",
                () -> window.setComponent(new DesignPartView(window, textGUI, designId, true, this).getComponent())));

        result.addComponent(actionPanel);

        return result;
    }
}
