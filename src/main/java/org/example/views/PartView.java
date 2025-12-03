package org.example.views;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import org.example.Db;
import org.example.model.parts.CPU;
import org.example.model.parts.PartId;

import com.googlecode.lanterna.gui2.ActionListBox;
import com.googlecode.lanterna.gui2.Button;
import com.googlecode.lanterna.gui2.ComboBox;
import com.googlecode.lanterna.gui2.Component;
import com.googlecode.lanterna.gui2.Direction;
import com.googlecode.lanterna.gui2.EmptySpace;
import com.googlecode.lanterna.gui2.Label;
import com.googlecode.lanterna.gui2.LinearLayout;
import com.googlecode.lanterna.gui2.Panel;
import com.googlecode.lanterna.gui2.Window;
import com.googlecode.lanterna.gui2.WindowBasedTextGUI;
import com.googlecode.lanterna.gui2.dialogs.MessageDialog;

public class PartView extends View {
    private int partTypeIdx;
    private View parent;

    public PartView(Window window, WindowBasedTextGUI textGUI, int partTypeIdx, View parent) {
        super(window, textGUI);
        this.partTypeIdx = partTypeIdx;
        this.parent = parent;
    }

    @Override
    public Component getComponent() {
        Panel result = new Panel();
        result.setLayoutManager(new LinearLayout(Direction.HORIZONTAL));

        // control buttons
        Panel buttons = new Panel();
        buttons.setLayoutManager(new LinearLayout(Direction.VERTICAL));
        // combo box for part type
        buttons.addComponent(new Label("Part type"));
        ComboBox<String> comboBox = new ComboBox<String>();
        comboBox.addItem("CPU");
        comboBox.addItem("GPU");
        comboBox.addItem("Motherboard");
        comboBox.addItem("RAM");
        comboBox.addItem("Storage");
        comboBox.addItem("PSU");
        comboBox.addItem("Cooler");
        comboBox.setSelectedIndex(partTypeIdx);
        comboBox.addListener((selected, previous, changedByUserInteraction) -> {
            window.setComponent(new PartView(window, textGUI, selected, parent).getComponent());
        });
        buttons.addComponent(comboBox);
        buttons.addComponent(new EmptySpace());

        buttons.addComponent(new Button("Back", () -> window.setComponent(parent.getComponent())));
        result.addComponent(buttons);

        // displayed parts
        String partType = comboBox.getSelectedItem();
        ActionListBox parts = new ActionListBox();
        if (partType.equals("CPU")) {
            try {
                Connection c = Db.get();
                PreparedStatement s = c.prepareStatement("SELECT * FROM CPU");
                ResultSet rs = s.executeQuery();
                while (rs.next()) {
                    CPU cpu = new CPU(new PartId(rs.getString(1), rs.getString(2)), rs.getInt(3), rs.getInt(4),
                            rs.getInt(5));
                    parts.addItem(cpu.partId().toString(),
                            () -> MessageDialog.showMessageDialog(textGUI, cpu.partId().toString(), "hi"));
                }
                rs.close();
                s.close();
                c.close();
            } catch (Exception e) {
                MessageDialog.showMessageDialog(textGUI, "Error", e.getMessage());
            }
        }
        result.addComponent(parts);
        return result;
    }
}
