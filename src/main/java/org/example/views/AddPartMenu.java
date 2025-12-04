package org.example.views;

import java.math.BigDecimal;
import java.util.regex.Pattern;

import org.example.dao.SellsDao;
import org.example.model.Sell;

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

public class AddPartMenu extends View {
    private View parent;
    private long vendorId;

    public AddPartMenu(Window window, WindowBasedTextGUI textGUI, long vendorId, View parent) {
        super(window, textGUI);
        this.parent = parent;
        this.vendorId = vendorId;
    }

    @Override
    public Component getComponent() {
        Panel result = new Panel();

        Panel manufacturerPanel = new Panel();
        manufacturerPanel.setLayoutManager(new LinearLayout(Direction.HORIZONTAL));
        manufacturerPanel.addComponent(new Label("Manufacturer:"));
        TextBox manufacturerBox = new TextBox(new TerminalSize(50, 1));
        manufacturerPanel.addComponent(manufacturerBox);
        result.addComponent(manufacturerPanel);

        Panel manufacturerPartIdPanel = new Panel();
        manufacturerPartIdPanel.setLayoutManager(new LinearLayout(Direction.HORIZONTAL));
        manufacturerPartIdPanel.addComponent(new Label("Manufacturer Part Id:"));
        TextBox manufacturerPartIdBox = new TextBox(new TerminalSize(50, 1));
        manufacturerPartIdPanel.addComponent(manufacturerPartIdBox);
        result.addComponent(manufacturerPartIdPanel);

        Panel inventoryPanel = new Panel();
        inventoryPanel.setLayoutManager(new LinearLayout(Direction.HORIZONTAL));
        inventoryPanel.addComponent(new Label("Inventory:"));
        TextBox inventoryBox = new TextBox(new TerminalSize(50, 1));
        inventoryBox.setValidationPattern(Pattern.compile("[0-9]{1,8}"));
        inventoryPanel.addComponent(inventoryBox);
        result.addComponent(inventoryPanel);

        Panel productLinkPanel = new Panel();
        productLinkPanel.setLayoutManager(new LinearLayout(Direction.HORIZONTAL));
        productLinkPanel.addComponent(new Label("Product Link:"));
        TextBox productLinkBox = new TextBox(new TerminalSize(50, 1));
        productLinkPanel.addComponent(productLinkBox);
        result.addComponent(productLinkPanel);

        Panel pricePanel = new Panel();
        pricePanel.setLayoutManager(new LinearLayout(Direction.HORIZONTAL));
        pricePanel.addComponent(new Label("Price:"));
        TextBox priceBox = new TextBox(new TerminalSize(50, 1));
        priceBox.setValidationPattern(Pattern.compile("[0-9]{1,7}(\\.([0-9]+)?)?"));
        pricePanel.addComponent(priceBox);
        result.addComponent(pricePanel);

        Panel actionPanel = new Panel();
        actionPanel.setLayoutManager(new LinearLayout(Direction.HORIZONTAL));
        actionPanel.addComponent(new Button("Back", () -> window.setComponent(parent.getComponent())));
        actionPanel.addComponent(new Button("Sell Part", () -> {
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
                Sell newSell = new Sell((int) vendorId, manufacturerBox.getText(), manufacturerPartIdBox.getText(),
                        inventory, productLinkBox.getText(),
                        price);
                boolean success = new SellsDao().createNewPartAndSell(newSell);
                if (success) {
                    MessageDialog.showMessageDialog(textGUI, "Success", "Successfully added sell");
                    // redirect to parent
                    window.setComponent(parent.getComponent());
                } else {
                    MessageDialog.showMessageDialog(textGUI, "Error", "Failed to add sell");
                }
            } catch (Exception e) {
                MessageDialog.showMessageDialog(textGUI, "Error", e.getMessage());
            }
        }));
        result.addComponent(actionPanel);

        return result;
    }

}
