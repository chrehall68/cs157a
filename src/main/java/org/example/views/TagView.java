package org.example.views;

import java.util.List;

import org.example.dao.DesignDao;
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
import com.googlecode.lanterna.gui2.menu.MenuItem;

public class TagView extends View {
    private int designId;
    private View parent;
    private boolean readonly;

    public TagView(Window window, WindowBasedTextGUI textGUI, int designId, boolean readonly, View parent) {
        super(window, textGUI);
        this.designId = designId;
        this.readonly = readonly;
        this.parent = parent;
    }

    @Override
    public Component getComponent() {
        Panel result = new Panel();
        result.setLayoutManager(new LinearLayout(Direction.HORIZONTAL));

        Panel leftSide = new Panel();
        leftSide.setLayoutManager(new LinearLayout(Direction.VERTICAL));
        result.addComponent(leftSide);
        leftSide.addComponent(new MenuItem("Back", () -> window.setComponent(parent.getComponent())));

        if (!readonly) {
            MenuItem menuItem = new MenuItem("Add tag",
                    () -> window.setComponent(new AddTagMenu(window, textGUI, designId, this).getComponent()));
            leftSide.addComponent(menuItem);
        }
        Panel rightSide = new Panel();
        rightSide.setLayoutManager(new LinearLayout(Direction.VERTICAL));
        result.addComponent(rightSide);
        List<Tag> tags;
        try {
            tags = new DesignDao().getDesignTags(designId);
        } catch (Exception e) {
            MessageDialog.showMessageDialog(textGUI, "Error", e.getMessage());
            // and redirect back
            window.setComponent(parent.getComponent());
            return new Panel();
        }
        ActionListBox tagBox = new ActionListBox();
        for (Tag tag : tags) {
            tagBox.addItem(tag.tagText(), () -> {
                if (readonly) {
                    return;
                }
                try {
                    boolean success = new DesignDao().deleteTag(designId, tag.tagId());
                    if (success) {
                        MessageDialog.showMessageDialog(textGUI, "Success",
                                "Successfully removed tag " + tag.tagText());
                        // and now refresh the tags by just loading another view
                        window.setComponent(new TagView(window, textGUI, designId, readonly, parent).getComponent());
                    } else {
                        MessageDialog.showMessageDialog(textGUI, "Error", "Failed to remove tag " + tag.tagText());
                    }
                } catch (Exception e) {
                    MessageDialog.showMessageDialog(textGUI, "Error Removing Tag", e.getMessage());
                }
            });
        }
        if (!readonly) {
            rightSide.addComponent(new Label("Current Tags (select to remove):"));
        } else {
            rightSide.addComponent(new Label("Current Tags:"));
        }
        rightSide.addComponent(tagBox);

        return result;
    }

}
