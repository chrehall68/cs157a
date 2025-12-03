package org.example.views;

import java.util.List;

import org.example.dao.DesignDao;
import org.example.dao.TagDao;
import org.example.model.Tag;

import com.googlecode.lanterna.gui2.ActionListBox;
import com.googlecode.lanterna.gui2.Component;
import com.googlecode.lanterna.gui2.Direction;
import com.googlecode.lanterna.gui2.Label;
import com.googlecode.lanterna.gui2.LinearLayout;
import com.googlecode.lanterna.gui2.Panel;
import com.googlecode.lanterna.gui2.Window;
import com.googlecode.lanterna.gui2.WindowBasedTextGUI;
import com.googlecode.lanterna.gui2.dialogs.MessageDialog;
import com.googlecode.lanterna.gui2.dialogs.TextInputDialog;
import com.googlecode.lanterna.gui2.dialogs.TextInputDialogBuilder;
import com.googlecode.lanterna.gui2.menu.MenuItem;

public class AddTagMenu extends View {
    private int designId;
    private View parent;

    public AddTagMenu(Window window, WindowBasedTextGUI textGUI, int designId, View parent) {
        super(window, textGUI);
        this.designId = designId;
        this.parent = parent;
    }

    @Override
    public Component getComponent() {
        Panel result = new Panel();
        result.setLayoutManager(new LinearLayout(Direction.HORIZONTAL));

        // left panel
        // allow creating a new tag and going back
        TextInputDialogBuilder builder = new TextInputDialogBuilder();
        builder.setTitle("Create Tag");
        builder.setDescription("Tag name: ");
        TextInputDialog dialog = builder.build();
        Panel leftPanel = new Panel();
        leftPanel.setLayoutManager(new LinearLayout(Direction.VERTICAL));
        leftPanel.addComponent(new MenuItem("Back", () -> window.setComponent(parent.getComponent())));
        leftPanel.addComponent(new MenuItem("Create New Tag", () -> {
            String inp = dialog.showDialog(textGUI);
            if (inp != null) {
                try {
                    boolean success = new TagDao().createTag(inp);
                    if (success) {
                        MessageDialog.showMessageDialog(textGUI, "Success", "Successfully created tag " + inp);
                        // and now refresh the tags by just loading another view
                        window.setComponent(new AddTagMenu(window, textGUI, designId, parent).getComponent());
                    } else {
                        MessageDialog.showMessageDialog(textGUI, "Error", "Failed to create tag " + inp);
                    }
                } catch (Exception e) {
                    MessageDialog.showMessageDialog(textGUI, "Error Creating Tag", e.getMessage());
                }
            }
        }));
        result.addComponent(leftPanel);

        // just show existing tags
        Panel rightPanel = new Panel();
        rightPanel.addComponent(new Label("Possible Tags (select to add):"));
        List<Tag> tags;
        try {
            tags = new TagDao().getTags();
        } catch (Exception e) {
            MessageDialog.showMessageDialog(textGUI, "Error", e.getMessage());
            // and redirect back
            window.setComponent(parent.getComponent());
            return new Panel();
        }
        ActionListBox existingTagBox = new ActionListBox();
        for (Tag tag : tags) {
            existingTagBox.addItem(tag.tagText(), () -> {
                try {
                    boolean success = new DesignDao().addTag(designId, tag.tagId());
                    if (success) {
                        MessageDialog.showMessageDialog(textGUI, "Success", "Successfully added tag " + tag.tagText());
                    } else {
                        MessageDialog.showMessageDialog(textGUI, "Error", "Failed to add tag " + tag.tagText());
                    }
                } catch (Exception e) {
                    MessageDialog.showMessageDialog(textGUI, "Error Adding Tag", e.getMessage());
                }
            });
        }
        rightPanel.addComponent(existingTagBox);
        result.addComponent(rightPanel);

        return result;
    }

}
