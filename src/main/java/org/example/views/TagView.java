package org.example.views;

import java.util.List;

import org.example.dao.DesignDao;
import org.example.model.Tag;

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
import com.googlecode.lanterna.gui2.menu.Menu;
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
        // TODO - add readonly version
        Panel result = new Panel();
        result.setLayoutManager(new LinearLayout(Direction.HORIZONTAL));

        Panel leftSide = new Panel();
        leftSide.setLayoutManager(new LinearLayout(Direction.VERTICAL));
        result.addComponent(leftSide);
        leftSide.addComponent(new Button("Back", () -> window.setComponent(parent.getComponent())));

        if (!readonly) {
            Menu addTagMenu = new Menu("Add Tag");
            addTagMenu.add(
                    new MenuItem("Existing Tag", () -> MessageDialog.showMessageDialog(textGUI, "Existing", "yes")));
            addTagMenu.add(new MenuItem("New Tag", () -> MessageDialog.showMessageDialog(textGUI, "New", "yes")));
            leftSide.addComponent(addTagMenu);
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
            tagBox.addItem(tag.tagText(), () -> MessageDialog.showMessageDialog(textGUI, "temp", ""));
        }
        rightSide.addComponent(new Label("Tags:"));
        rightSide.addComponent(tagBox);

        return result;
    }

}
