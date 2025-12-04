package org.example.views;

import java.util.List;

import org.example.dao.DesignDao;
import org.example.model.DesignVendorSells;

import com.googlecode.lanterna.gui2.Button;
import com.googlecode.lanterna.gui2.Component;
import com.googlecode.lanterna.gui2.Label;
import com.googlecode.lanterna.gui2.Panel;
import com.googlecode.lanterna.gui2.Window;
import com.googlecode.lanterna.gui2.WindowBasedTextGUI;
import com.googlecode.lanterna.gui2.dialogs.MessageDialog;
import com.googlecode.lanterna.gui2.table.Table;

class DesignVendorSellsInfoView extends View {
    private DesignVendorSells designVendorSells;
    private View parent;

    public DesignVendorSellsInfoView(Window window, WindowBasedTextGUI textGUI, DesignVendorSells designVendorSells,
            View parent) {
        super(window, textGUI);
        this.designVendorSells = designVendorSells;
        this.parent = parent;
    }

    @Override
    public Component getComponent() {
        Panel result = new Panel();
        result.addComponent(new Label("Manufacturer: " + designVendorSells.manufacturer()));
        result.addComponent(new Label("Manufacturer Part Id: " + designVendorSells.manufacturerPartId()));
        result.addComponent(new Label("Vendor: " + designVendorSells.vendor()));
        result.addComponent(new Label("Website Link: " + designVendorSells.websiteLink()));
        result.addComponent(new Label("Inventory" + designVendorSells.inventory()));
        result.addComponent(new Label("Product Link: " + designVendorSells.productLink()));
        result.addComponent(new Label("Price: " + designVendorSells.price()));
        result.addComponent(new Button("Back", () -> window.setComponent(parent.getComponent())));
        return result;
    }
}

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
            List<DesignVendorSells> lst = new DesignDao().getDesignVendorSells(designId);
            for (DesignVendorSells dvs : lst) {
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
