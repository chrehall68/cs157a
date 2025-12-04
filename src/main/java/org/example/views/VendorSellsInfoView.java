package org.example.views;

import org.example.model.VendorSells;

import com.googlecode.lanterna.gui2.Button;
import com.googlecode.lanterna.gui2.Component;
import com.googlecode.lanterna.gui2.Label;
import com.googlecode.lanterna.gui2.Panel;
import com.googlecode.lanterna.gui2.Window;
import com.googlecode.lanterna.gui2.WindowBasedTextGUI;

class DesignVendorSellsInfoView extends View {
    private VendorSells designVendorSells;
    private View parent;

    public DesignVendorSellsInfoView(Window window, WindowBasedTextGUI textGUI, VendorSells designVendorSells,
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