package org.example.model.parts;

import java.util.List;

// represents the parts for a design
public record Parts(
        List<PartInfo<CPU>> cpus,
        List<PartInfo<GPU>> gpus,
        List<PartInfo<RAM>> rams,
        List<PartInfo<Motherboard>> motherboards,
        List<PartInfo<Cooler>> coolers,
        List<PartInfo<PSU>> psus,
        List<PartInfo<Storage>> storage) {
}
