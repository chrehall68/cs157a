package org.example.views;

import java.util.List;

import org.example.dao.SocialDao;
import org.example.model.Social;

import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.gui2.ActionListBox;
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

class SocialMenu extends View {
    private View parent;
    private long userId;
    private String link;
    private boolean adding;

    public SocialMenu(Window window, WindowBasedTextGUI textGUI, long userId, String link, boolean adding,
            View parent) {
        super(window, textGUI);
        this.parent = parent;
        this.userId = userId;
        this.link = link;
        this.adding = adding;
    }

    @Override
    public Component getComponent() {
        Panel result = new Panel();
        String description = "";
        if (!adding) {
            try {
                Social social = new SocialDao().getSocial(userId, link);
                description = social.description();
            } catch (Exception e) {
                MessageDialog.showMessageDialog(textGUI, "Error", e.getMessage());
                // redirect back
                window.setComponent(parent.getComponent());
                return new Panel();
            }
        }

        Panel linkPanel = new Panel();
        linkPanel.setLayoutManager(new LinearLayout(Direction.HORIZONTAL));
        linkPanel.addComponent(new Label("Link:"));
        TextBox linkBox = new TextBox(new TerminalSize(50, 1), link);
        linkPanel.addComponent(linkBox);
        result.addComponent(linkPanel);

        Panel descriptionPanel = new Panel();
        descriptionPanel.setLayoutManager(new LinearLayout(Direction.HORIZONTAL));
        descriptionPanel.addComponent(new Label("Description:"));
        TextBox descriptionBox = new TextBox(new TerminalSize(50, 1), description);
        descriptionPanel.addComponent(descriptionBox);
        result.addComponent(descriptionPanel);

        Panel buttons = new Panel();
        buttons.setLayoutManager(new LinearLayout(Direction.HORIZONTAL));
        buttons.addComponent(
                new Button("Back", () -> window.setComponent(parent.getComponent())));
        if (!adding) {
            // editing existing one
            buttons.addComponent(new Button("Save", () -> {
                try {
                    boolean success = new SocialDao().updateSocial(userId, link, linkBox.getText(),
                            descriptionBox.getText());
                    if (success) {
                        MessageDialog.showMessageDialog(textGUI, "Success", "Successfully updated social");
                        // refresh view
                        window.setComponent(
                                new SocialMenu(window, textGUI, userId, linkBox.getText(), adding, parent)
                                        .getComponent());
                    } else {
                        MessageDialog.showMessageDialog(textGUI, "Error", "Failed to update social");
                    }
                } catch (Exception e) {
                    MessageDialog.showMessageDialog(textGUI, "Error", e.getMessage());
                }
            }));
            buttons.addComponent(new Button("Delete", () -> {
                try {
                    boolean success = new SocialDao().deleteSocial(userId, link);
                    if (success) {
                        MessageDialog.showMessageDialog(textGUI, "Success", "Successfully deleted social");
                        // go back
                        window.setComponent(parent.getComponent());
                    } else {
                        MessageDialog.showMessageDialog(textGUI, "Error", "Failed to delete social");
                    }

                } catch (Exception e) {
                    MessageDialog.showMessageDialog(textGUI, "Error", e.getMessage());
                }
            }));
        } else {
            // adding a new one
            buttons.addComponent(new Button("Save", () -> {
                try {
                    boolean success = new SocialDao().addSocial(userId, linkBox.getText(),
                            descriptionBox.getText());
                    if (success) {
                        MessageDialog.showMessageDialog(textGUI, "Success", "Successfully created social");
                        // go back
                        window.setComponent(parent.getComponent());
                    } else {
                        MessageDialog.showMessageDialog(textGUI, "Error", "Failed to create social");
                    }
                } catch (Exception e) {
                    MessageDialog.showMessageDialog(textGUI, "Error", e.getMessage());
                }
            }));
        }
        result.addComponent(buttons);

        return result;
    }
}

public class SocialView extends View {
    private View parent;
    private long userId;

    public SocialView(Window window, WindowBasedTextGUI textGUI, long userId, View parent) {
        super(window, textGUI);
        this.parent = parent;
        this.userId = userId;
    }

    @Override
    public Component getComponent() {
        try {
            Panel result = new Panel();
            result.setLayoutManager(new LinearLayout(Direction.HORIZONTAL));
            ActionListBox actionListBox = new ActionListBox();
            List<Social> socials = new SocialDao().getSocials(userId);
            for (Social social : socials) {
                actionListBox.addItem(social.link(), () -> window.setComponent(
                        new SocialMenu(window, textGUI, userId, social.link(), false, this).getComponent()));
            }

            Panel buttons = new Panel();
            buttons.addComponent(
                    new Button("Back", () -> window.setComponent(parent.getComponent())));
            buttons.addComponent(
                    new Button("Add", () -> window.setComponent(
                            new SocialMenu(window, textGUI, userId, "", true, this).getComponent())));
            result.addComponent(buttons);
            result.addComponent(actionListBox);
            return result;
        } catch (Exception e) {
            MessageDialog.showMessageDialog(textGUI, "Error", e.getMessage());
            // and redirect back
            window.setComponent(parent.getComponent());
            return new Panel();
        }
    }

}
