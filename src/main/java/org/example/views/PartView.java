package org.example.views;

import java.util.List;
import java.util.function.BiConsumer;

import org.example.dao.PartDao;
import org.example.model.parts.CPU;
import org.example.model.parts.Cooler;
import org.example.model.parts.GPU;
import org.example.model.parts.Motherboard;
import org.example.model.parts.PSU;
import org.example.model.parts.RAM;
import org.example.model.parts.Storage;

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
    private BiConsumer<String, String> fn;

    // fn should take manufacturer, manufacturer_part_id, and quantity
    public PartView(Window window, WindowBasedTextGUI textGUI, int partTypeIdx, BiConsumer<String, String> fn,
            View parent) {
        super(window, textGUI);
        this.partTypeIdx = partTypeIdx;
        this.parent = parent;
        this.fn = fn;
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
            window.setComponent(new PartView(window, textGUI, selected, fn, parent).getComponent());
        });
        buttons.addComponent(comboBox);
        buttons.addComponent(new EmptySpace());

        buttons.addComponent(new Button("Back", () -> window.setComponent(parent.getComponent())));
        result.addComponent(buttons);

        // displayed parts
        String partType = comboBox.getSelectedItem();
        ActionListBox parts = new ActionListBox();
        try {
            if (partType.equals("CPU")) {
                List<CPU> cpus = new PartDao().getCPUs();
                for (CPU cpu : cpus) {

                    parts.addItem(cpu.partId().toString(),
                            () -> fn.accept(cpu.partId().manufacturer(), cpu.partId().partId()));
                }
            } else if (partType.equals("GPU")) {
                List<GPU> gpus = new PartDao().getGPUs();
                for (GPU gpu : gpus) {
                    parts.addItem(gpu.partId().toString(),
                            () -> fn.accept(gpu.partId().manufacturer(), gpu.partId().partId()));
                }
            } else if (partType.equals("RAM")) {
                List<RAM> rams = new PartDao().getRAMs();
                for (RAM ram : rams) {
                    parts.addItem(ram.partId().toString(),
                            () -> fn.accept(ram.partId().manufacturer(), ram.partId().partId()));
                }
            } else if (partType.equals("Motherboard")) {
                List<Motherboard> motherboards = new PartDao().getMotherboards();
                for (Motherboard motherboard : motherboards) {
                    parts.addItem(motherboard.partId().toString(),
                            () -> fn.accept(motherboard.partId().manufacturer(), motherboard.partId().partId()));
                }
            } else if (partType.equals("Cooler")) {
                List<Cooler> coolers = new PartDao().getCoolers();
                for (Cooler cooler : coolers) {
                    parts.addItem(cooler.partId().toString(),
                            () -> fn.accept(cooler.partId().manufacturer(), cooler.partId().partId()));
                }
            } else if (partType.equals("PSU")) {
                List<PSU> psus = new PartDao().getPSU();
                for (PSU psu : psus) {
                    parts.addItem(psu.partId().toString(),
                            () -> fn.accept(psu.partId().manufacturer(), psu.partId().partId()));
                }
            } else {
                // Storage
                List<Storage> storages = new PartDao().getStorages();
                for (Storage storage : storages) {
                    parts.addItem(storage.partId().toString(),
                            () -> fn.accept(storage.partId().manufacturer(), storage.partId().partId()));
                }
            }
        } catch (Exception e) {
            MessageDialog.showMessageDialog(textGUI, "Error", e.getMessage());
        }
        result.addComponent(parts);
        return result;
    }
}
