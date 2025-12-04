package org.example.views;

import java.util.List;

import org.example.dao.DesignDao;
import org.example.model.VendorSells;

import com.googlecode.lanterna.gui2.Button;
import com.googlecode.lanterna.gui2.Component;
import com.googlecode.lanterna.gui2.Label;
import com.googlecode.lanterna.gui2.Panel;
import com.googlecode.lanterna.gui2.Window;
import com.googlecode.lanterna.gui2.WindowBasedTextGUI;
import com.googlecode.lanterna.gui2.dialogs.MessageDialog;
import com.googlecode.lanterna.gui2.table.Table;

public class DesignVendorSellsView extends View {
    private int designId;
    private View parent;

    public DesignVendorSellsView(Window window, WindowBasedTextGUI textGUI, int designId, View parent) {
        super(window, textGUI);
        this.designId = designId;
        this.parent = parent;
    }

    @Override
    public Component getComponent() {
        // just show the list
        // with an option to go back
        Panel result = new Panel();

        Panel leftPanel = new Panel();
        leftPanel.addComponent(new Button("Back", () -> window.setComponent(parent.getComponent())));
        result.addComponent(leftPanel);

        Panel rightPanel = new Panel();
        rightPanel.addComponent(new Label("Vendors"));
        Table<String> table = new Table<>("Part", "Vendor", "Price");
        try {
            List<VendorSells> lst = new DesignDao().getDesignVendorSells(designId);
            for (VendorSells dvs : lst) {
                table.getTableModel().addRow(dvs.manufacturer() + dvs.manufacturerPartId(), dvs.vendor(),
                        dvs.price().toString());
            }
            rightPanel.addComponent(table);
            result.addComponent(rightPanel);
            table.setSelectAction(() -> window.setComponent(
                    new DesignVendorSellsInfoView(window, textGUI, lst.get(table.getSelectedRow()), parent)
                            .getComponent()));
        } catch (Exception e) {
            MessageDialog.showMessageDialog(textGUI, "Error", e.getMessage());
        }

        return result;
    }

}
