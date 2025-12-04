package org.example.views.components;

import org.example.model.parts.CPU;
import org.example.model.parts.Cooler;
import org.example.model.parts.GPU;
import org.example.model.parts.Motherboard;
import org.example.model.parts.PSU;
import org.example.model.parts.RAM;
import org.example.model.parts.Storage;

import com.googlecode.lanterna.gui2.Direction;
import com.googlecode.lanterna.gui2.LinearLayout;
import com.googlecode.lanterna.gui2.Panel;
import com.googlecode.lanterna.gui2.table.Table;

public class PartPanels {

    public static class CPUPanel extends Panel {
        public CPUPanel(CPU cpu) {
            setLayoutManager(new LinearLayout(Direction.VERTICAL));
            Table<String> table = new Table<>("CPU Info", "");
            table.getTableModel().addRow("Manufacturer", cpu.partId().manufacturer());
            table.getTableModel().addRow("Part ID", cpu.partId().partId());
            table.getTableModel().addRow("Clock Speed (GHz)", "" + cpu.clockSpeedGhz());
            table.getTableModel().addRow("Power Draw (W)", "" + cpu.powerDrawW());
            table.getTableModel().addRow("Cores", "" + cpu.cores());
            addComponent(table);
        }
    }

    public static class GPUPanel extends Panel {
        public GPUPanel(GPU gpu) {
            setLayoutManager(new LinearLayout(Direction.VERTICAL));
            Table<String> table = new Table<>("GPU Info", "");
            table.getTableModel().addRow("Manufacturer", gpu.partId().manufacturer());
            table.getTableModel().addRow("Part ID", gpu.partId().partId());
            table.getTableModel().addRow("Clock Speed (GHz)", "" + gpu.clockSpeedGhz());
            table.getTableModel().addRow("VRAM (GB)", "" + gpu.vramGb());
            table.getTableModel().addRow("Power Draw (W)", "" + gpu.powerDrawW());
            table.getTableModel().addRow("TFLOPS", "" + gpu.tflops());
            addComponent(table);
        }
    }

    public static class RAMPanel extends Panel {
        public RAMPanel(RAM ram) {
            setLayoutManager(new LinearLayout(Direction.VERTICAL));
            Table<String> table = new Table<>("RAM Info", "");
            table.getTableModel().addRow("Manufacturer", ram.partId().manufacturer());
            table.getTableModel().addRow("Part ID", ram.partId().partId());
            table.getTableModel().addRow("Clock Speed (MHz)", "" + ram.clockSpeedMhz());
            table.getTableModel().addRow("RAM (GB)", "" + ram.ramGb());
            table.getTableModel().addRow("Number of Sticks", "" + ram.numSticks());
            addComponent(table);
        }
    }

    public static class MotherboardPanel extends Panel {
        public MotherboardPanel(Motherboard motherboard) {
            setLayoutManager(new LinearLayout(Direction.VERTICAL));
            Table<String> table = new Table<>("Motherboard Info", "");
            table.getTableModel().addRow("Manufacturer", motherboard.partId().manufacturer());
            table.getTableModel().addRow("Part ID", motherboard.partId().partId());
            table.getTableModel().addRow("PCIE Slots", "" + motherboard.pcieSlots());
            table.getTableModel().addRow("RAM Slots", "" + motherboard.ramSlots());
            table.getTableModel().addRow("CPU Slots", "" + motherboard.cpuSlots());
            table.getTableModel().addRow("Max Memory (GB)", "" + motherboard.maxMemoryGb());
            addComponent(table);
        }
    }

    public static class CoolerPanel extends Panel {
        public CoolerPanel(Cooler cooler) {
            setLayoutManager(new LinearLayout(Direction.VERTICAL));
            Table<String> table = new Table<>("Cooler Info", "");
            table.getTableModel().addRow("Manufacturer", cooler.partId().manufacturer());
            table.getTableModel().addRow("Part ID", cooler.partId().partId());
            table.getTableModel().addRow("TDP Dissipated (W)", "" + cooler.tdpDissipatedW());
            table.getTableModel().addRow("Power Draw (W)", "" + cooler.powerDrawW());
            table.getTableModel().addRow("Type", "" + cooler.type());
            addComponent(table);
        }
    }

    public static class PSUPanel extends Panel {
        public PSUPanel(PSU psu) {
            setLayoutManager(new LinearLayout(Direction.VERTICAL));
            Table<String> table = new Table<>("PSU Info", "");
            table.getTableModel().addRow("Manufacturer", psu.partId().manufacturer());
            table.getTableModel().addRow("Part ID", psu.partId().partId());
            table.getTableModel().addRow("Wattage (W)", "" + psu.wattageWRating());
            table.getTableModel().addRow("Rating", "" + psu.rating());
            table.getTableModel().addRow("Efficiency Level", "" + psu.efficiencyLevel());
            addComponent(table);
        }
    }

    public static class StoragePanel extends Panel {
        public StoragePanel(Storage storage) {
            setLayoutManager(new LinearLayout(Direction.VERTICAL));
            Table<String> table = new Table<>("Storage Info", "");
            table.getTableModel().addRow("Manufacturer", storage.partId().manufacturer());
            table.getTableModel().addRow("Part ID", storage.partId().partId());
            table.getTableModel().addRow("Size (GB)", "" + storage.sizeGb());
            table.getTableModel().addRow("Type", "" + storage.type());
            table.getTableModel().addRow("Sequential Read Speed (MB/s)", "" + storage.sequentialReadSpeedMbs());
            table.getTableModel().addRow("Sequential Write Speed (MB/s)", "" + storage.sequentialWriteSpeedMbs());
            addComponent(table);
        }
    }
}