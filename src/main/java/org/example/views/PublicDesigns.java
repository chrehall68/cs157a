package org.example.views;

import java.util.ArrayList;
import java.util.List;

import org.example.dao.DesignDao;
import org.example.model.AnonymizedDesign;

import com.googlecode.lanterna.gui2.ActionListBox;
import com.googlecode.lanterna.gui2.Button;
import com.googlecode.lanterna.gui2.Component;
import com.googlecode.lanterna.gui2.Direction;
import com.googlecode.lanterna.gui2.Label;
import com.googlecode.lanterna.gui2.LinearLayout;
import com.googlecode.lanterna.gui2.Panel;
import com.googlecode.lanterna.gui2.Window;
import com.googlecode.lanterna.gui2.WindowBasedTextGUI;
import com.googlecode.lanterna.gui2.dialogs.MessageDialog;

public class PublicDesigns extends View {
    private View parent;

    public PublicDesigns(Window window, WindowBasedTextGUI textGUI, View parent) {
        super(window, textGUI);
        this.parent = parent;
    }

    @Override
    public Component getComponent() {
        // just list all public designs from AnonymizedDesign
        // but page the results
        Panel result = new Panel();
        result.setLayoutManager(new LinearLayout(Direction.VERTICAL));
        result.addComponent(new Label("Public Designs"));

        ActionListBox actionListBox = new ActionListBox();
        List<AnonymizedDesign> designs = new ArrayList<>();
        try {
            designs = new DesignDao().getAnonymizedDesigns();
        } catch (Exception e) {
            MessageDialog.showMessageDialog(textGUI, "Error", e.getMessage());
            // and redirect back
            window.setComponent(parent.getComponent());
            return new Panel();
        }

        for (AnonymizedDesign design : designs) {
            actionListBox.addItem(design.nickname(), () -> window.setComponent(
                    new AnonymizedDesignView(window, textGUI, design.designId(), this)
                            .getComponent()));
        }
        result.addComponent(actionListBox);

        result.addComponent(new Button("Back", () -> window.setComponent(parent.getComponent())));

        return result;
    }
}
