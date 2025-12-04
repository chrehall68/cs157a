package org.example.views;

import java.util.List;

import org.example.dao.VendorDao;
import org.example.model.Vendor;

import com.googlecode.lanterna.gui2.ActionListBox;
import com.googlecode.lanterna.gui2.Button;
import com.googlecode.lanterna.gui2.Component;
import com.googlecode.lanterna.gui2.Label;
import com.googlecode.lanterna.gui2.Panel;
import com.googlecode.lanterna.gui2.Window;
import com.googlecode.lanterna.gui2.WindowBasedTextGUI;
import com.googlecode.lanterna.gui2.dialogs.MessageDialog;

public class VendorView extends View {
    private long userId;
    private View parent;

    public VendorView(Window window, WindowBasedTextGUI textGUI, long userId, View parent) {
        super(window, textGUI);
        this.userId = userId;
        this.parent = parent;
    }

    @Override
    public Component getComponent() {
        // check if user is a vendor
        Panel result = new Panel();
        List<Vendor> vendorIds = null;
        try {
            vendorIds = new VendorDao().getVendors(userId);
        } catch (Exception e) {
            MessageDialog.showMessageDialog(textGUI, "Error", e.getMessage());
            return result;
        }

        if (vendorIds.size() == 0) {
            result.addComponent(new Label("You are not a vendor manager"));
        } else {
            ActionListBox actionListBox = new ActionListBox();
            for (Vendor vendor : vendorIds) {
                actionListBox.addItem(vendor.name(), () -> window.setComponent(
                        new VendorSellsView(window, textGUI, vendor.vendorId(), vendor.name(), this).getComponent()));
            }
            result.addComponent(actionListBox);
        }
        result.addComponent(new Button("Back", () -> window.setComponent(parent.getComponent())));

        return result;
    }
}
