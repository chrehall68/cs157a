package org.example.views;

import java.util.List;

import org.example.dao.DesignDao;
import org.example.model.Design;
import org.example.model.parts.CPU;
import org.example.model.parts.Cooler;
import org.example.model.parts.GPU;
import org.example.model.parts.Motherboard;
import org.example.model.parts.PSU;
import org.example.model.parts.PartInfo;
import org.example.model.parts.Parts;
import org.example.model.parts.RAM;
import org.example.model.parts.Storage;

import com.googlecode.lanterna.gui2.Button;
import com.googlecode.lanterna.gui2.Component;
import com.googlecode.lanterna.gui2.Direction;
import com.googlecode.lanterna.gui2.EmptySpace;
import com.googlecode.lanterna.gui2.Label;
import com.googlecode.lanterna.gui2.LinearLayout;
import com.googlecode.lanterna.gui2.Panel;
import com.googlecode.lanterna.gui2.Window;
import com.googlecode.lanterna.gui2.WindowBasedTextGUI;
import com.googlecode.lanterna.gui2.dialogs.MessageDialog;
import com.googlecode.lanterna.gui2.table.Table;

// a single design's parts
class PartView extends View {
    private Parts parts;
    private UserDesigns parent;

    public PartView(Window window, WindowBasedTextGUI textGUI, Parts parts, UserDesigns parent) {
        super(window, textGUI);
        this.parts = parts;
        this.parent = parent;
    }

    public Component getComponent() {
        // table for each thing
        // CPUs
        // ------
        // manufacturer + manufacturer_part_id, quantity, clock_speed_ghz, power_draw_w,
        // cores
        Panel result = new Panel();
        result.setLayoutManager(new LinearLayout(Direction.VERTICAL));
        result.addComponent(new Label("CPUs"));
        Table<String> table = new Table<>("Part", "Amt", "Clock Speed (GHz)",
                "Power (W)", "Cores");
        for (PartInfo<CPU> cpu : parts.cpus()) {
            table.getTableModel().addRow("" + cpu.getPart().partId().manufacturer() + cpu.getPart().partId().partId(),
                    "" + cpu.getQuantity(), "" + cpu.getPart().clockSpeedGhz(),
                    "" + cpu.getPart().powerDrawW(), "" + cpu.getPart().cores());
        }
        result.addComponent(table);
        // GPUs
        // ------
        // manufacturer + manufacturer_part_id, quantity, clock_speed_ghz, vram_gb,
        // power_draw_w, tflops
        result.addComponent(new EmptySpace());
        result.addComponent(new Label("GPUs"));
        table = new Table<>("Part", "Amt", "Clock Speed (GHz)", "VRAM (GB)", "Power (W)", "TFlops");
        for (PartInfo<GPU> gpu : parts.gpus()) {
            table.getTableModel().addRow("" + gpu.getPart().partId().manufacturer() + gpu.getPart().partId().partId(),
                    "" + gpu.getQuantity(), "" + gpu.getPart().clockSpeedGhz(),
                    "" + gpu.getPart().vramGb(), "" + gpu.getPart().powerDrawW(),
                    "" + gpu.getPart().tflops());
        }
        result.addComponent(table);

        // RAM
        // ------
        // manufacturer + manufacturer_part_id, quantity, clock_speed_mhz, ram_gb,
        // num_sticks
        result.addComponent(new EmptySpace());
        result.addComponent(new Label("RAM"));
        table = new Table<>("Part", "Amt", "Clock Speed (MHz)", "RAM (GB)", "Sticks");
        for (PartInfo<RAM> ram : parts.rams()) {
            table.getTableModel().addRow("" + ram.getPart().partId().manufacturer() + ram.getPart().partId().partId(),
                    "" + ram.getQuantity(), "" + ram.getPart().clockSpeedMhz(),
                    "" + ram.getPart().ramGb(), "" + ram.getPart().numSticks());
        }
        result.addComponent(table);

        // Motherboard
        // ------
        // manufacturer + manufacturer_part_id, quantity, pcie_slots, ram_slots,
        // cpu_slots, max_memory_gb
        result.addComponent(new EmptySpace());
        result.addComponent(new Label("Motherboards"));
        table = new Table<>("Part", "Amt", "PCIE Slots", "RAM Slots", "CPU Slots", "Max Memory (GB)");
        for (PartInfo<Motherboard> motherboard : parts.motherboards()) {
            table.getTableModel().addRow(
                    "" + motherboard.getPart().partId().manufacturer() + motherboard.getPart().partId().partId(),
                    "" + motherboard.getQuantity(), "" + motherboard.getPart().pcieSlots(),
                    "" + motherboard.getPart().ramSlots(), "" + motherboard.getPart().cpuSlots(),
                    "" + motherboard.getPart().maxMemoryGb());
        }
        result.addComponent(table);

        // Cooler
        // ------
        // manufacturer + manufacturer_part_id, quantity, tdp_dissipated_w,
        // power_draw_w, type
        result.addComponent(new EmptySpace());
        result.addComponent(new Label("Cooler"));
        table = new Table<>("Part", "Amt", "TDP (W)", "Power (W)", "Type");
        for (PartInfo<Cooler> cooler : parts.coolers()) {
            table.getTableModel().addRow(
                    "" + cooler.getPart().partId().manufacturer() + cooler.getPart().partId().partId(),
                    "" + cooler.getQuantity(), "" + cooler.getPart().tdpDissipatedW(),
                    "" + cooler.getPart().powerDrawW(), "" + cooler.getPart().type());
        }
        result.addComponent(table);

        // PSU
        // -----
        // manufacturer + manufacturer_part_id, quantity, wattage_w_rating, rating,
        // efficiency_level
        result.addComponent(new EmptySpace());
        result.addComponent(new Label("PSU"));
        table = new Table<>("Part", "Amt", "Wattage (W)", "Rating", "Efficiency");
        for (PartInfo<PSU> psu : parts.psus()) {
            table.getTableModel().addRow("" + psu.getPart().partId().manufacturer() + psu.getPart().partId().partId(),
                    "" + psu.getQuantity(), "" + psu.getPart().wattageWRating(),
                    "" + psu.getPart().rating(), "" + psu.getPart().efficiencyLevel());
        }
        result.addComponent(table);

        // Storage
        // ------
        // manufacturer + manufacturer_part_id, quantity, size_gb, type,
        // sequential_read_mb_s, sequential_write_mb_s
        result.addComponent(new EmptySpace());
        result.addComponent(new Label("Storage"));
        table = new Table<>("Part", "Amt", "Size (GB)", "Type", "Sequential Read (MB/s)", "Sequential Write (MB/s)");
        for (PartInfo<Storage> storage : parts.storage()) {
            table.getTableModel().addRow(
                    "" + storage.getPart().partId().manufacturer() + storage.getPart().partId().partId(),
                    "" + storage.getQuantity(), "" + storage.getPart().sizeGb(),
                    "" + storage.getPart().type(), "" + storage.getPart().sequentialReadSpeedMbs(),
                    "" + storage.getPart().sequentialWriteSpeedMbs());
        }
        result.addComponent(table);

        // Back button
        result.addComponent(new Button("Back", () -> window.setComponent(parent.getComponent())));
        return result;
    }
}

// displays a list of the user's designs
public class UserDesigns extends View {
    private final int userId;

    public UserDesigns(Window window, WindowBasedTextGUI textGUI, int userId) {
        super(window, textGUI);
        this.userId = userId;
    }

    public Component getComponent() {
        try {
            Panel result = new Panel();
            List<Design> designs = new DesignDao().getUserDesigns(userId);
            for (Design design : designs) {
                result.addComponent(new Button(design.nickname(), () -> {
                    try {
                        window.setComponent(
                                new PartView(window, textGUI, new DesignDao().getParts(design.designId()), this)
                                        .getComponent());
                    } catch (Exception e) {
                        MessageDialog.showMessageDialog(textGUI, "Error", e.getMessage());
                    }
                }));
            }
            result.addComponent(
                    new Button("Back", () -> window.setComponent(new Home(window, textGUI).getComponent())));

            return result;
        } catch (Exception e) {
            MessageDialog.showMessageDialog(textGUI, "Error", e.getMessage());
            // and redirect back
            window.setComponent(new Home(window, textGUI).getComponent());
        }
        return null;
    }
}
