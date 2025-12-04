package org.example.views;

import java.math.BigDecimal;
import java.util.List;
import java.util.regex.Pattern;

import org.example.dao.SellsDao;
import org.example.dao.VendorDao;
import org.example.model.Sell;
import org.example.model.Vendor;

import com.googlecode.lanterna.TerminalSize;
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
import com.googlecode.lanterna.gui2.table.Table;

class SellsView extends View {
    private View parent;
    private long vendorId;
    private String manufacturer;
    private String manufacturerPartId;

    public SellsView(Window window, WindowBasedTextGUI textGUI, long vendorId, String manufacturer,
            String manufacturerPartId, View parent) {
        super(window, textGUI);
        this.parent = parent;
        this.vendorId = vendorId;
        this.manufacturer = manufacturer;
        this.manufacturerPartId = manufacturerPartId;
    }

    @Override
    public Component getComponent() {
        Panel result = new Panel();
        Sell sell;
        try {
            sell = new SellsDao().get((int) vendorId, manufacturer, manufacturerPartId);
        } catch (Exception e) {
            MessageDialog.showMessageDialog(textGUI, "Error", e.getMessage());
            return result;
        }
        result.addComponent(new Label("Manufacturer: " + manufacturer));
        result.addComponent(new Label("Manufacturer Part Id: " + manufacturerPartId));

        Panel inventoryPanel = new Panel();
        inventoryPanel.setLayoutManager(new LinearLayout(Direction.HORIZONTAL));
        inventoryPanel.addComponent(new Label("Inventory"));
        TextBox inventoryBox = new TextBox(new TerminalSize(10, 1), "" + sell.inventory());
        inventoryBox.setValidationPattern(Pattern.compile("[0-9]{1,8}"));
        inventoryPanel.addComponent(inventoryBox);
        result.addComponent(inventoryPanel);

        Panel linkPanel = new Panel();
        linkPanel.setLayoutManager(new LinearLayout(Direction.HORIZONTAL));
        linkPanel.addComponent(new Label("Product Link"));
        TextBox linkBox = new TextBox(new TerminalSize(50, 1), sell.productLink());
        linkPanel.addComponent(linkBox);
        result.addComponent(linkPanel);

        Panel pricePanel = new Panel();
        pricePanel.setLayoutManager(new LinearLayout(Direction.HORIZONTAL));
        pricePanel.addComponent(new Label("Price"));
        TextBox priceBox = new TextBox(new TerminalSize(10, 1), sell.price().toString());
        priceBox.setValidationPattern(Pattern.compile("[0-9]{1,7}(\\.([0-9]+)?)?"));
        pricePanel.addComponent(priceBox);
        result.addComponent(pricePanel);

        Panel actionPanel = new Panel();
        actionPanel.setLayoutManager(new LinearLayout(Direction.HORIZONTAL));
        actionPanel.addComponent(new Button("Back", () -> window.setComponent(parent.getComponent())));
        actionPanel.addComponent(new Button("Save", () -> {
            int inventory = 0;
            try {
                inventory = Integer.parseInt(inventoryBox.getText());
            } catch (Exception e) {
                MessageDialog.showMessageDialog(textGUI, "Error", "Please ensure inventory is a valid integer");
            }
            BigDecimal price = null;
            try {

                price = BigDecimal.valueOf(Double.parseDouble(priceBox.getText()));
            } catch (Exception e) {
                MessageDialog.showMessageDialog(textGUI, "Error", "Please ensure price is a valid double");
            }

            try {
                Sell newSell = new Sell((int) vendorId, manufacturer, manufacturerPartId,
                        inventory, linkBox.getText(),
                        price);
                boolean success = new SellsDao().update(newSell);
                if (success) {
                    MessageDialog.showMessageDialog(textGUI, "Success", "Successfully updated sell");
                } else {
                    MessageDialog.showMessageDialog(textGUI, "Error", "Failed to update sell");
                }
                // and refresh this component
                window.setComponent(new SellsView(window, textGUI, vendorId, manufacturer,
                        manufacturerPartId, parent).getComponent());
            } catch (Exception e) {
                MessageDialog.showMessageDialog(textGUI, "Error", e.getMessage());
            }
        }));
        actionPanel.addComponent(new Button("Delete", () -> {
            try {
                boolean success = new SellsDao().delete((int) vendorId, manufacturer, manufacturerPartId);
                if (success) {
                    MessageDialog.showMessageDialog(textGUI, "Success", "Successfully deleted sell");
                    // and redirect to parent
                    window.setComponent(parent.getComponent());
                } else {
                    MessageDialog.showMessageDialog(textGUI, "Error", "Failed to delete sell");
                }

            } catch (Exception e) {
                MessageDialog.showMessageDialog(textGUI, "Error", e.getMessage());
            }
        }));
        result.addComponent(actionPanel);
        return result;
    }

}

public class VendorSellsView extends View {
    private long vendorId;
    private String vendorName;
    private View parent;

    public VendorSellsView(Window window, WindowBasedTextGUI textGUI, long vendorId, String vendorName, View parent) {
        super(window, textGUI);
        this.vendorId = vendorId;
        this.vendorName = vendorName;
        this.parent = parent;
    }

    public Component getComponent() {
        // just show the list
        // with an option to go back
        Vendor vendor;
        try {
            vendor = new VendorDao().getVendor((int) vendorId);
        } catch (Exception e) {
            MessageDialog.showMessageDialog(textGUI, "Error", e.getMessage());
            return new Panel();
        }

        Panel result = new Panel();
        result.setLayoutManager(new LinearLayout(Direction.HORIZONTAL));

        Panel leftPanel = new Panel();

        Panel linkPanel = new Panel();
        linkPanel.addComponent(new Label("Vendor Link:"));
        TextBox linkBox = new TextBox(new TerminalSize(50, 1), vendor.websiteLink());
        linkPanel.addComponent(linkBox);
        leftPanel.addComponent(linkPanel);
        leftPanel.addComponent(new Button("Save", () -> {
            try {
                boolean success = new VendorDao().update((int) vendorId, linkBox.getText());
                if (success) {
                    MessageDialog.showMessageDialog(textGUI, "Success", "Successfully updated vendor");
                    // and refresh this component
                    window.setComponent(
                            new VendorSellsView(window, textGUI, vendorId, vendorName, parent).getComponent());
                } else {
                    MessageDialog.showMessageDialog(textGUI, "Error", "Failed to update vendor");
                }
            } catch (Exception e) {
                MessageDialog.showMessageDialog(textGUI, "Error", e.getMessage());
            }
        }));

        leftPanel.addComponent(new Button("Back", () -> window.setComponent(parent.getComponent())));

        result.addComponent(leftPanel);

        Panel rightPanel = new Panel();
        rightPanel.addComponent(new Label("Parts sold by " + vendorName));
        Table<String> table = new Table<>("Part", "Price");
        try {
            List<Sell> lst = new SellsDao().getSells(vendorId);
            for (Sell dvs : lst) {
                table.getTableModel().addRow(dvs.manufacturer() + dvs.manufacturerPartId(),
                        dvs.price().toString());
            }
            rightPanel.addComponent(table);
            table.setSelectAction(() -> window.setComponent(
                    new SellsView(window, textGUI, vendorId, lst.get(table.getSelectedRow()).manufacturer(),
                            lst.get(table.getSelectedRow()).manufacturerPartId(), this)
                            .getComponent()));
        } catch (Exception e) {
            MessageDialog.showMessageDialog(textGUI, "Error", e.getMessage());
        }
        rightPanel.addComponent(new Button("Sell new Part",
                () -> window.setComponent(new AddPartMenu(window, textGUI, vendorId, this).getComponent())));

        result.addComponent(rightPanel);

        return result;
    }

}
