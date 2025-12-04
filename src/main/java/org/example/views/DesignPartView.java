
package org.example.views;

import java.util.regex.Pattern;

import org.example.dao.DesignDao;
import org.example.model.parts.CPU;
import org.example.model.parts.Cooler;
import org.example.model.parts.GPU;
import org.example.model.parts.Motherboard;
import org.example.model.parts.PSU;
import org.example.model.parts.PartInfo;
import org.example.model.parts.Parts;
import org.example.model.parts.RAM;
import org.example.model.parts.Storage;
import org.example.views.components.CustomListBox;
import org.example.views.components.PartPanels;

import com.googlecode.lanterna.gui2.Button;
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

// a single design's parts
class DesignPartView extends View {
    private int designId;
    private View parent;

    public DesignPartView(Window window, WindowBasedTextGUI textGUI, int designId, View parent) {
        super(window, textGUI);
        this.designId = designId;
        this.parent = parent;
    }

    public Component getComponent() {
        // fetch parts
        Parts parts = null;
        try {
            parts = new DesignDao().getParts(designId);
        } catch (Exception e) {
            MessageDialog.showMessageDialog(textGUI, "Error", e.getMessage());
            // and redirect back
            window.setComponent(parent.getComponent());
        }
        Panel result = new Panel();
        result.setLayoutManager(new LinearLayout(Direction.HORIZONTAL));

        Panel leftPanel = new Panel();
        leftPanel.addComponent(new Button("Back", () -> window.setComponent(parent.getComponent())));
        leftPanel.addComponent(
                new Button("Add Part", () -> window.setComponent(new PartView(window, textGUI, 0, (mfr, mfrPartId) -> {
                    try {
                        TextInputDialog dialog = new TextInputDialogBuilder().setTitle("Quantity")
                                .setDescription("Enter quantity:")
                                .setValidationPattern(Pattern.compile("[0-9]+"), "Please enter a number").build();
                        String quantity = dialog.showDialog(textGUI);
                        if (quantity != null && !quantity.isEmpty()) {
                            boolean success = new DesignDao().addPart(designId, mfr, mfrPartId,
                                    Integer.parseInt(quantity));
                            if (!success) {
                                MessageDialog.showMessageDialog(textGUI, "Error",
                                        "Failed to add " + quantity + " of " + mfrPartId + " " + mfr + " to design.");
                            } else {
                                MessageDialog.showMessageDialog(textGUI, "Success",
                                        "Successfully added " + quantity + " of " + mfrPartId + " " + mfr
                                                + " to design.");
                            }
                        } else if (quantity != null && quantity.isEmpty()) {
                            MessageDialog.showMessageDialog(textGUI, "Error", "Please enter a quantity.");
                        }
                    } catch (Exception e) {
                        MessageDialog.showMessageDialog(textGUI, "Error", e.getMessage());
                    }
                }, parent).getComponent())));
        Panel infoPanel = new Panel();
        leftPanel.addComponent(infoPanel);
        result.addComponent(leftPanel);

        Panel rightPanel = new Panel();
        rightPanel.addComponent(new Label("Current Components (select to edit quantity):"));
        CustomListBox actionListBox = new CustomListBox();
        for (PartInfo<CPU> cpu : parts.cpus()) {
            actionListBox.addItem(cpu.getPart().partId().toString(), () -> {
                infoPanel.removeAllComponents();
                infoPanel.addComponent(new Label("Quantity: " + cpu.getQuantity()));
                infoPanel.addComponent(new PartPanels.CPUPanel(cpu.getPart()));
            }, () -> MessageDialog.showMessageDialog(textGUI, "CPU", cpu.getPart().toString()));
        }
        // repeat for other parts
        for (PartInfo<GPU> gpu : parts.gpus()) {
            actionListBox.addItem(gpu.getPart().partId().toString(), () -> {
                infoPanel.removeAllComponents();
                infoPanel.addComponent(new Label("Quantity: " + gpu.getQuantity()));
                infoPanel.addComponent(new PartPanels.GPUPanel(gpu.getPart()));
            }, () -> MessageDialog.showMessageDialog(textGUI, "GPU", gpu.getPart().toString()));
        }
        for (PartInfo<RAM> ram : parts.rams()) {
            actionListBox.addItem(ram.getPart().partId().toString(), () -> {
                infoPanel.removeAllComponents();
                infoPanel.addComponent(new Label("Quantity: " + ram.getQuantity()));
                infoPanel.addComponent(new PartPanels.RAMPanel(ram.getPart()));
            }, () -> MessageDialog.showMessageDialog(textGUI, "RAM", ram.getPart().toString()));
        }
        for (PartInfo<Motherboard> motherboard : parts.motherboards()) {
            actionListBox.addItem(motherboard.getPart().partId().toString(), () -> {
                infoPanel.removeAllComponents();
                infoPanel.addComponent(new Label("Quantity: " + motherboard.getQuantity()));
                infoPanel.addComponent(new PartPanels.MotherboardPanel(motherboard.getPart()));
            }, () -> MessageDialog.showMessageDialog(textGUI, "Motherboard", motherboard.getPart().toString()));
        }
        for (PartInfo<Cooler> cooler : parts.coolers()) {
            actionListBox.addItem(cooler.getPart().partId().toString(), () -> {
                infoPanel.removeAllComponents();
                infoPanel.addComponent(new Label("Quantity: " + cooler.getQuantity()));
                infoPanel.addComponent(new PartPanels.CoolerPanel(cooler.getPart()));
            }, () -> MessageDialog.showMessageDialog(textGUI, "Cooler", cooler.getPart().toString()));
        }
        for (PartInfo<PSU> psu : parts.psus()) {
            actionListBox.addItem(psu.getPart().partId().toString(), () -> {
                infoPanel.removeAllComponents();
                infoPanel.addComponent(new Label("Quantity: " + psu.getQuantity()));
                infoPanel.addComponent(new PartPanels.PSUPanel(psu.getPart()));
            }, () -> MessageDialog.showMessageDialog(textGUI, "PSU", psu.getPart().toString()));
        }
        for (PartInfo<Storage> storage : parts.storage()) {
            actionListBox.addItem(storage.getPart().partId().toString(), () -> {
                infoPanel.removeAllComponents();
                infoPanel.addComponent(new Label("Quantity: " + storage.getQuantity()));
                infoPanel.addComponent(new PartPanels.StoragePanel(storage.getPart()));
            }, () -> MessageDialog.showMessageDialog(textGUI, "Storage", storage.getPart().toString()));
        }
        rightPanel.addComponent(actionListBox);
        result.addComponent(rightPanel);

        return result;
    }
}