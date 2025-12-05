package org.example;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.function.BiFunction;
import java.util.function.IntConsumer;

import org.example.dao.DesignDao;
import org.example.dao.PartDao;
import org.example.dao.SellsDao;
import org.example.dao.SocialDao;
import org.example.dao.TagDao;
import org.example.dao.UserDao;
import org.example.dao.VendorDao;
import org.example.model.AnonymizedDesign;
import org.example.model.Design;
import org.example.model.Sell;
import org.example.model.Social;
import org.example.model.Tag;
import org.example.model.Vendor;
import org.example.model.VendorSells;
import org.example.model.parts.CPU;
import org.example.model.parts.Cooler;
import org.example.model.parts.GPU;
import org.example.model.parts.Motherboard;
import org.example.model.parts.PSU;
import org.example.model.parts.PartInfo;
import org.example.model.parts.Parts;
import org.example.model.parts.RAM;
import org.example.model.parts.Storage;

class PartViews {
    public static void CPUView(CPU cpu) {
        System.out.println("CPU:");
        System.out.println("  Manufacturer: " + cpu.partId().manufacturer());
        System.out.println("  Manufacturer Part ID: " + cpu.partId().partId());
        System.out.println("  Clock Speed (GHz): " + cpu.clockSpeedGhz());
        System.out.println("  Power Draw (W): " + cpu.powerDrawW());
        System.out.println("  Cores: " + cpu.cores());
    }

    public static void GPUView(GPU gpu) {

        System.out.println("GPU:");
        System.out.println("  Manufacturer: " + gpu.partId().manufacturer());
        System.out.println("  Manufacturer Part ID: " + gpu.partId().partId());
        System.out.println("  Clock Speed (GHz): " + gpu.clockSpeedGhz());
        System.out.println("  Power Draw (W): " + gpu.powerDrawW());
        System.out.println("  VRAM (GB): " + gpu.vramGb());
        System.out.println("  TFLOPS: " + gpu.tflops());
    }

    public static void RAMView(RAM ram) {

        System.out.println("RAM:");
        System.out.println("  Manufacturer: " + ram.partId().manufacturer());
        System.out.println("  Manufacturer Part ID: " + ram.partId().partId());
        System.out.println("  Clock Speed (MHz): " + ram.clockSpeedMhz());
        System.out.println("  Memory (GB): " + ram.ramGb());
        System.out.println("  Number of Sticks: " + ram.numSticks());
    }

    public static void MotherboardView(Motherboard motherboard) {

        System.out.println("Motherboard:");
        System.out.println("  Manufacturer: " + motherboard.partId().manufacturer());
        System.out.println("  Manufacturer Part ID: " + motherboard.partId().partId());
        System.out.println("  RAM Slots: " + motherboard.ramSlots());
        System.out.println("  CPU Slots: " + motherboard.cpuSlots());
        System.out.println("  PCIE Slots: " + motherboard.pcieSlots());
        System.out.println("  Max Memory (GB): " + motherboard.maxMemoryGb());
    }

    public static void CoolerView(Cooler cooler) {

        System.out.println("Cooler:");
        System.out.println("  Manufacturer: " + cooler.partId().manufacturer());
        System.out.println("  Manufacturer Part ID: " + cooler.partId().partId());
        System.out.println("  Power Draw (W): " + cooler.powerDrawW());
        System.out.println("  TDP (W): " + cooler.tdpDissipatedW());
        System.out.println("  Type: " + cooler.type());
    }

    public static void PSUView(PSU psu) {

        System.out.println("PSU:");
        System.out.println("  Manufacturer: " + psu.partId().manufacturer());
        System.out.println("  Manufacturer Part ID: " + psu.partId().partId());
        System.out.println("  Wattage (W): " + psu.wattageWRating());
        System.out.println("  Rating: " + psu.rating());
        System.out.println("  Efficiency Level: " + psu.efficiencyLevel());
    }

    public static void StorageView(Storage storage) {
        System.out.println("Storage:");
        System.out.println("  Manufacturer: " + storage.partId().manufacturer());
        System.out.println("  Manufacturer Part ID: " + storage.partId().partId());
        System.out.println("  Size (GB): " + storage.sizeGb());
        System.out.println("  Type: " + storage.type());
        System.out.println("  Sequential Read Speed (MB/s): " + storage.sequentialReadSpeedMbs());
        System.out.println("  Sequential Write Speed (MB/s): " + storage.sequentialWriteSpeedMbs());
    }
}

class ScannerPartMenu implements Runnable {
    private final Scanner scanner;

    public ScannerPartMenu(Scanner scanner) {
        this.scanner = scanner;
    }

    @Override
    public void run() {
        int choice = -1;
        while (choice != 8) {
            System.out.println("\n--- Browse Parts ---");
            System.out.println("1. View all CPUs");
            System.out.println("2. View all GPUs");
            System.out.println("3. View all RAM");
            System.out.println("4. View all Motherboards");
            System.out.println("5. View all Coolers");
            System.out.println("6. View all PSUs");
            System.out.println("7. View all Storage");
            System.out.println("0. Back to Home Menu");
            System.out.print("Enter your choice: ");

            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
                continue;
            }
            try {
                if (choice == 1) {
                    List<CPU> cpus = new PartDao().getCPUs();
                    cpus.forEach(cpu -> PartViews.CPUView(cpu));
                } else if (choice == 2) {
                    List<GPU> gpus = new PartDao().getGPUs();
                    gpus.forEach(gpu -> PartViews.GPUView(gpu));
                } else if (choice == 3) {
                    List<RAM> rams = new PartDao().getRAMs();
                    rams.forEach(ram -> PartViews.RAMView(ram));
                } else if (choice == 4) {
                    List<Motherboard> motherboards = new PartDao().getMotherboards();
                    motherboards.forEach(mb -> PartViews.MotherboardView(mb));
                } else if (choice == 5) {
                    List<Cooler> coolers = new PartDao().getCoolers();
                    coolers.forEach(cooler -> PartViews.CoolerView(cooler));
                } else if (choice == 6) {
                    List<PSU> psus = new PartDao().getPSU();
                    psus.forEach(psu -> PartViews.PSUView(psu));
                } else if (choice == 7) {
                    List<Storage> storages = new PartDao().getStorages();
                    storages.forEach(storage -> PartViews.StorageView(storage));
                } else if (choice != 8) {
                    System.out.println("Invalid choice. Please try again");
                }
            } catch (Exception e) {
                System.out.println("Error fetching parts: " + e.getMessage());
            }
        }
    }
}

class ScannerDesignPartView implements Runnable {
    private final Scanner scanner;
    private final int designId;
    private final boolean readonly;

    public ScannerDesignPartView(Scanner scanner, int designId, boolean readonly) {
        this.scanner = scanner;
        this.designId = designId;
        this.readonly = readonly;
    }

    public void run() {
        int choice = -1;
        while (choice != 5) {
            if (!readonly) {
                System.out.println("\n--- Manage Design Parts (Design ID: " + designId + ") ---");
            } else {
                System.out.println("\n--- View Design Parts (Design ID: " + designId + ") ---");
            }

            Parts parts = null;
            try {
                parts = new DesignDao().getParts(designId);
            } catch (Exception e) {
                System.out.println("error fetching parts: " + e.getMessage());
                return;
            }

            // display parts
            List<Runnable> infoRunnables = new ArrayList<>();
            List<IntConsumer> updateConsumers = new ArrayList<>();
            BiFunction<String, String, IntConsumer> updateConsumer = (manufacturer, partId) -> qty -> {
                try {
                    new DesignDao().updateQuantity(designId, manufacturer, partId, qty);
                } catch (Exception e) {
                    System.out.println("error updating part quantity: " + e.getMessage());
                }
            };
            if (parts.cpus().isEmpty() && parts.gpus().isEmpty() && parts.rams().isEmpty()
                    && parts.motherboards().isEmpty()
                    && parts.coolers().isEmpty() && parts.psus().isEmpty() && parts.storage().isEmpty()) {
                System.out.println("No parts in this design.");
            } else {
                System.out.println("Current Parts:");
                int i = 0;
                for (PartInfo<CPU> part : parts.cpus()) {
                    System.out
                            .println("    " + i++ + ". " + part.getPart().partId() + " (Qty: " + part.getQuantity()
                                    + ")");
                    infoRunnables.add(() -> PartViews.CPUView(part.getPart()));
                    updateConsumers.add(updateConsumer.apply(part.getPart().partId().manufacturer(),
                            part.getPart().partId().partId()));
                }
                for (PartInfo<GPU> part : parts.gpus()) {
                    System.out
                            .println("    " + i++ + ". " + part.getPart().partId() + " (Qty: " + part.getQuantity()
                                    + ")");
                    infoRunnables.add(() -> PartViews.GPUView(part.getPart()));
                    updateConsumers.add(updateConsumer.apply(part.getPart().partId().manufacturer(),
                            part.getPart().partId().partId()));
                }
                for (PartInfo<RAM> part : parts.rams()) {
                    System.out
                            .println("    " + i++ + ". " + part.getPart().partId() + " (Qty: " + part.getQuantity()
                                    + ")");
                    infoRunnables.add(() -> PartViews.RAMView(part.getPart()));
                    updateConsumers.add(updateConsumer.apply(part.getPart().partId().manufacturer(),
                            part.getPart().partId().partId()));
                }
                for (PartInfo<Motherboard> part : parts.motherboards()) {
                    System.out
                            .println("    " + i++ + ". " + part.getPart().partId() + " (Qty: " + part.getQuantity()
                                    + ")");
                    infoRunnables.add(() -> PartViews.MotherboardView(part.getPart()));
                    updateConsumers.add(updateConsumer.apply(part.getPart().partId().manufacturer(),
                            part.getPart().partId().partId()));
                }
                for (PartInfo<Cooler> part : parts.coolers()) {
                    System.out
                            .println("    " + i++ + ". " + part.getPart().partId() + " (Qty: " + part.getQuantity()
                                    + ")");
                    infoRunnables.add(() -> PartViews.CoolerView(part.getPart()));
                    updateConsumers.add(updateConsumer.apply(part.getPart().partId().manufacturer(),
                            part.getPart().partId().partId()));
                }
                for (PartInfo<PSU> part : parts.psus()) {
                    System.out
                            .println("    " + i++ + ". " + part.getPart().partId() + " (Qty: " + part.getQuantity()
                                    + ")");
                    infoRunnables.add(() -> PartViews.PSUView(part.getPart()));
                    updateConsumers.add(updateConsumer.apply(part.getPart().partId().manufacturer(),
                            part.getPart().partId().partId()));
                }
                for (PartInfo<Storage> part : parts.storage()) {
                    System.out
                            .println("    " + i++ + ". " + part.getPart().partId() + " (Qty: " + part.getQuantity()
                                    + ")");
                    infoRunnables.add(() -> PartViews.StorageView(part.getPart()));
                    updateConsumers.add(updateConsumer.apply(part.getPart().partId().manufacturer(),
                            part.getPart().partId().partId()));
                }
            }

            System.out.println("\nActions:");
            if (!readonly) {
                System.out.println("1. Add Part");
                System.out.println("2. View Part Info");
                System.out.println("3. Update Part Quantity");
                System.out.println("4. View Part Vendors");
                System.out.println("5. Back");
            } else {
                System.out.println("1: View Part Info");
                System.out.println("2: View Part Vendors");
                System.out.println("3: Back");
            }
            System.out.print("Enter your choice: ");
            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (Exception e) {
                System.out.println("Please enter a valid number.");
                continue;
            }
            if (readonly) {
                // adjust choice to match non-readonly
                if (choice == 1) {
                    choice = 2;
                } else if (choice == 2) {
                    choice = 4;
                } else if (choice == 3) {
                    choice = 5;
                } else {
                    choice = -1;
                }
            }

            if (choice == 1) {
                // add part
                System.out.print("Enter part manufacturer: ");
                String manufacturer = scanner.nextLine();
                System.out.print("Enter manufacturer part ID: ");
                String manufacturerPartId = scanner.nextLine();
                System.out.print("Enter quantity: ");
                int quantity = Integer.parseInt(scanner.nextLine());
                try {
                    new DesignDao().addPart(designId, manufacturer, manufacturerPartId, quantity);
                    System.out.println("Part added to design.");
                } catch (Exception e) {
                    System.out.println("Error adding part to design: " + e.getMessage());
                }
            } else if (choice == 2) {
                // view part
                System.out.println("Enter the number of the part to view:");
                int partNum = -1;
                try {
                    partNum = Integer.parseInt(scanner.nextLine());
                } catch (NumberFormatException e) {
                    System.out.println("Please enter a valid number.");
                    continue;
                }
                if (partNum < 0 || partNum >= infoRunnables.size()) {
                    System.out.println("Invalid part number. Please try again.");
                } else {
                    infoRunnables.get(partNum).run();
                }
            } else if (choice == 3) {
                // update quantity
                System.out.println("Enter the number of the part to update:");
                int partNum = -1;
                try {
                    partNum = Integer.parseInt(scanner.nextLine());
                } catch (NumberFormatException e) {
                    System.out.println("Please enter a valid number.");
                    continue;
                }
                if (partNum < 0 || partNum >= infoRunnables.size()) {
                    System.out.println("Invalid part number. Please try again.");
                } else {
                    int newQuantity = -1;
                    System.out.println("Enter the new quantity:");
                    try {
                        newQuantity = Integer.parseInt(scanner.nextLine());
                    } catch (NumberFormatException e) {
                        System.out.println("Please enter a valid number.");
                        continue;
                    }
                    if (newQuantity < 0) {
                        System.out.println("Invalid quantity. Please use a nonnegative number.");
                        continue;
                    }
                    updateConsumers.get(partNum).accept(newQuantity);
                }
            } else if (choice == 4) {
                // view vendors
                List<VendorSells> vendorSells = new ArrayList<>();
                try {
                    vendorSells = new DesignDao().getDesignVendorSells(designId);
                } catch (Exception e) {
                    System.out.println("Error getting vendor sells: " + e.getMessage());
                    continue;
                }
                if (vendorSells.isEmpty()) {
                    System.out.println("No vendors found for this design.");
                }
                for (VendorSells vendorSell : vendorSells) {
                    System.out.println(
                            "Vendor: " + vendorSell.vendor() + " selling " + vendorSell.manufacturer() + " "
                                    + vendorSell.manufacturerPartId() + " for $" + vendorSell.price());
                    System.out.println("  Inventory: " + vendorSell.inventory());
                    System.out.println("  Product Link: " + vendorSell.productLink());
                    System.out.println("  Vendor Website Link: " + vendorSell.websiteLink());
                }
            } else if (choice == 5) {
            } else {
                System.out.println("Invalid choice. Please try again.");
            }
        }
    }
}

class ScannerSocialView implements Runnable {
    private final Scanner scanner;
    private final long userId;

    public ScannerSocialView(Scanner scanner, long userId) {
        this.scanner = scanner;
        this.userId = userId;
    }

    public void run() {
        int choice = -1;
        while (choice != 4) {
            System.out.println("\n--- Socials ---");
            List<Social> socials = new ArrayList<>();
            try {
                socials = new SocialDao().getSocials(userId);
                if (socials.isEmpty()) {
                    System.out.println("No socials found for your user.");
                } else {
                    for (int i = 0; i < socials.size(); i++) {
                        Social social = socials.get(i);
                        System.out.println(
                                "  " + i + ". Link: " + social.link() + ", Description: " + social.description());
                    }
                }
            } catch (Exception e) {
                System.out.println("Error fetching socials: " + e.getMessage());
                return;
            }

            System.out.println("\nActions:");
            System.out.println("1. Add Social");
            System.out.println("2. Delete Social");
            System.out.println("3. Update Social");
            System.out.println("4. Back");
            System.out.print("Enter your choice: ");
            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
                continue;
            }

            if (choice == 1) {
                System.out.print("Enter link: ");
                String link = scanner.nextLine();
                System.out.print("Enter description: ");
                String description = scanner.nextLine();
                try {
                    new SocialDao().addSocial(userId, link, description);
                    System.out.println("Social added.");
                } catch (Exception e) {
                    System.out.println("Error adding social: " + e.getMessage());
                }
            } else if (choice == 2) {
                try {
                    if (socials.isEmpty()) {
                        System.out.println("No socials to delete.");
                    } else {
                        System.out.print("Enter the number of the social to delete: ");
                        int socialIndex = Integer.parseInt(scanner.nextLine());
                        if (socialIndex >= 0 && socialIndex < socials.size()) {
                            Social socialToDelete = socials.get(socialIndex);
                            new SocialDao().deleteSocial(userId, socialToDelete.link());
                            System.out.println("Social deleted.");
                        } else {
                            System.out.println("Invalid social number.");
                        }
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Invalid number. Please input a valid number.");
                } catch (Exception e) {
                    System.out.println("Error deleting social: " + e.getMessage());
                }
            } else if (choice == 3) {
                try {
                    if (socials.isEmpty()) {
                        System.out.println("No socials to update.");
                    } else {
                        System.out.print("Enter the number of the social to update: ");
                        int socialIndex = Integer.parseInt(scanner.nextLine());
                        if (socialIndex >= 0 && socialIndex < socials.size()) {
                            Social socialToUpdate = socials.get(socialIndex);
                            System.out.print("Enter new link: ");
                            String newLink = scanner.nextLine();
                            System.out.print("Enter new description: ");
                            String newDescription = scanner.nextLine();
                            new SocialDao().updateSocial(userId, socialToUpdate.link(), newLink, newDescription);
                            System.out.println("Social updated.");
                        } else {
                            System.out.println("Invalid social number.");
                        }
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Invalid number. Please input a valid number.");
                } catch (Exception e) {
                    System.out.println("Error updating social: " + e.getMessage());
                }
            } else if (choice == 4) {
            } else {
                System.out.println("Invalid choice. Please try again.");
            }
        }
    }
}

class ScannerTagView implements Runnable {
    private final Scanner scanner;
    private final int designId;
    private final boolean readonly;

    public ScannerTagView(Scanner scanner, int designId, boolean readonly) {
        this.scanner = scanner;
        this.designId = designId;
        this.readonly = readonly;
    }

    @Override
    public void run() {
        int choice = -1;
        while (choice != 3) {
            System.out.println("\n--- Tags ---");

            List<Tag> designTags = new ArrayList<>();
            try {
                designTags = new DesignDao().getDesignTags(designId);
            } catch (Exception e) {
                System.out.println("Error fetching design tags: " + e.getMessage());
                continue;
            }
            System.out.println("Current Tags for this design:");
            if (designTags.isEmpty()) {
                System.out.println("No tags found for this design.");
            } else {
                for (int i = 0; i < designTags.size(); i++) {
                    System.out.println(i + ". " + designTags.get(i).tagText());
                }
            }

            System.out.println("Actions:");
            if (!readonly) {
                System.out.println("1. Add Tag");
                System.out.println("2. Delete Tag");
                System.out.println("3. Back");
            } else {
                System.out.println("1. Back");
            }
            System.out.print("Enter your choice: ");

            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
                continue;
            }

            // adjust choice if in readonly mode
            if (readonly) {
                if (choice == 1) {
                    choice = 3;
                } else {
                    choice = -1;
                }
            }

            List<Tag> allTags = new ArrayList<>();
            try {
                allTags = new TagDao().getTags();
            } catch (Exception e) {
                System.out.println("Error fetching all tags: " + e.getMessage());
                continue;
            }

            if (choice == 1) {
                int option = -1;
                try {
                    System.out.print("Enter 1 to add an existing tag or 2 to create a new tag:");
                    option = Integer.parseInt(scanner.nextLine());
                } catch (NumberFormatException e) {
                    System.out.println("Invalid input. Please enter a number.");
                    continue;
                }
                if (option == 1) {
                    if (allTags.isEmpty()) {
                        System.out.println("No tags available. Please create a new tag instead.");
                        continue;
                    }
                    System.out.println("All Existing Tags:");
                    for (int i = 0; i < allTags.size(); i++) {
                        System.out.println(i + ". " + allTags.get(i).tagText());
                    }
                    System.out.print("Enter the number of the tag to add:");
                    int tagIndex = -1;
                    try {
                        tagIndex = Integer.parseInt(scanner.nextLine());
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid input. Please enter a number.");
                        continue;
                    }
                    if (tagIndex >= 0 && tagIndex < allTags.size()) {
                        Tag tagToAdd = allTags.get(tagIndex);
                        try {
                            new DesignDao().addTag(designId, tagToAdd.tagId());
                        } catch (Exception e) {
                            System.out.println("Error adding tag to design: " + e.getMessage());
                            continue;
                        }
                        System.out.println("Tag '" + tagToAdd.tagText() + "' added to design.");
                    } else {
                        System.out.println("Invalid tag number.");
                    }
                } else if (option == 2) {
                    System.out.print("Enter the text of the tag to create: ");
                    String tagText = scanner.nextLine();
                    try {
                        boolean success = new TagDao().createTag(tagText);
                        if (success) {
                            System.out.println("Tag '" + tagText + "' created successfully.");
                        } else {
                            System.out.println("Failed to create tag.");
                        }
                    } catch (Exception e) {
                        System.out.println("Error creating tag: " + e.getMessage());
                    }

                    // then add the tag to the design
                    try {
                        Tag createdTag = new TagDao().getTag(tagText);
                        new DesignDao().addTag(designId, createdTag.tagId());
                        System.out.println("Tag '" + createdTag.tagText() + "' added to design.");
                    } catch (Exception e) {
                        System.out.println("Error adding tag to design: " + e.getMessage());
                    }
                }
            } else if (choice == 2) {
                if (designTags.isEmpty()) {
                    System.out.println("No tags.");
                    continue;
                }
                for (int i = 0; i < designTags.size(); i++) {
                    System.out.println(i + ". " + designTags.get(i).tagText());
                }
                System.out.print("Enter the number of the tag to delete: ");
                int tagIndex = -1;
                try {
                    tagIndex = Integer.parseInt(scanner.nextLine());
                } catch (NumberFormatException e) {
                    System.out.println("Invalid input. Please enter a number.");
                    continue;
                }
                if (tagIndex >= 0 && tagIndex < designTags.size()) {
                    Tag tagToRemove = designTags.get(tagIndex);
                    try {
                        new DesignDao().deleteTag(designId, tagToRemove.tagId());
                    } catch (Exception e) {
                        System.out.println("Error deleting tag: " + e.getMessage());
                    }
                    System.out.println("Tag '" + tagToRemove.tagText() + "' removed from design.");
                } else {
                    System.out.println("Invalid tag number.");
                }
            } else if (choice == 3) {
            } else {
                System.out.println("Invalid choice. Please try again.");
            }
        }
    }
}

class ScannerDesignView implements Runnable {
    private final Scanner scanner;
    private final int designId;
    private final boolean readonly;

    public ScannerDesignView(Scanner scanner, int designId, boolean readonly) {
        this.scanner = scanner;
        this.designId = designId;
        this.readonly = readonly;
    }

    public void run() {
        int choice = -1;
        while (choice != 5) {
            System.out.println("\n--- Design Details (ID: " + designId + ") ---");
            Design design;
            try {

                design = new DesignDao().getDesign(designId);
            } catch (Exception e) {
                System.out.println("Error getting design: " + e.getMessage());
                return;
            }
            System.out.println("Nickname: " + design.nickname());
            System.out.println("Description: " + design.description());
            System.out.println("Visibility: " + design.visibility());
            System.out.println("Status: " + design.status());
            if (design.status().equals("built")) {
                System.out.println("Built date: " + design.creationDate());
            }

            System.out.println("\nActions:");
            if (!readonly) {
                System.out.println("1. Edit");
                System.out.println("2. Delete");
                System.out.println("3. View Tags");
                System.out.println("4. View Parts");
                System.out.println("5. Back");
            } else {
                System.out.println("1. View Tags");
                System.out.println("2. View Parts");
                System.out.println("3. Back");
            }

            System.out.print("Enter your choice: ");
            choice = Integer.parseInt(scanner.nextLine());

            // adjust choice to account for readonly
            if (readonly) {
                if (choice == 1) {
                    choice = 3;
                } else if (choice == 2) {
                    choice = 4;
                } else if (choice == 3) {
                    choice = 5;
                } else {
                    choice = -1;
                }
            }

            if (choice == 1) {
                System.out.println("Enter the new nickname: ");
                String newNickname = scanner.nextLine();
                System.out.println("Enter the new description: ");
                String newDescription = scanner.nextLine();
                System.out.println("Enter the new visibility (public/private): ");
                String newVisibility = scanner.nextLine();
                System.out.println("Enter the new status (planning/assembling/built): ");
                String newStatus = scanner.nextLine();
                try {
                    boolean success = new DesignDao().updateDesign(designId, newNickname, newDescription,
                            newVisibility, newStatus, design.creationDate());
                    if (success) {
                        System.out.println("Design updated.");
                    } else {
                        System.out.println("Failed to update design.");
                    }
                } catch (Exception e) {
                    System.out.println("Error updating design: " + e.getMessage());
                }
            } else if (choice == 2) {
                try {
                    boolean success = new DesignDao().deleteDesign(designId);
                    if (success) {
                        System.out.println("Design deleted.");
                        break;
                    } else {
                        System.out.println("Failed to delete design.");
                    }
                } catch (Exception e) {
                    System.out.println("Error deleting design: " + e.getMessage());
                }
            } else if (choice == 3) {
                new ScannerTagView(scanner, designId, readonly).run();
            } else if (choice == 4) {
                new ScannerDesignPartView(scanner, designId, readonly).run();
            } else {
                break; // go back to previous
            }
        }
    }
}

class ScannerPublicDesignsMenu implements Runnable {
    private final Scanner scanner;

    public ScannerPublicDesignsMenu(Scanner scanner) {
        this.scanner = scanner;
    }

    public void run() {
        int choice = -2;
        while (choice != -1) {
            System.out.println("\n--- Public Designs ---");

            List<AnonymizedDesign> designs = new ArrayList<>();
            try {
                designs = new DesignDao().getAnonymizedDesigns();
            } catch (Exception e) {
                System.out.println("Error getting designs: " + e.getMessage());
                return;
            }
            for (int i = 0; i < designs.size(); i++) {
                System.out.println(i + ". " + designs.get(i).nickname());
            }

            System.out.println("Enter the number to view a design.");
            System.out.println("Or, enter -1 to go back to home menu.");
            System.out.print("Enter design number: ");
            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
                continue;
            }
            if (choice < -1 || choice >= designs.size()) {
                System.out.println("Invalid design number. Please try again.");
            } else if (choice != -1) {
                // otherwise, run design view
                new ScannerDesignView(scanner, designs.get(choice).designId(), true).run();
            }
        }
    }
}

class ScannerUserDesignsMenu implements Runnable {
    private final Scanner scanner;
    private final long userId;

    public ScannerUserDesignsMenu(Scanner scanner, long userId) {
        this.scanner = scanner;
        this.userId = userId;
    }

    public void run() {
        int choice = -2;
        while (choice != -1) {
            System.out.println("\n--- My Designs ---");

            List<Design> designs;
            try {
                designs = new DesignDao().getUserDesigns(userId);
            } catch (Exception e) {
                System.out.println("Error getting designs: " + e.getMessage());
                return;
            }
            for (int i = 0; i < designs.size(); i++) {
                System.out.println(i + ". " + designs.get(i).nickname());
            }

            System.out.println("Enter the number to view/edit/delete a design.");
            System.out.println("Or, enter -1 to go back to home menu.");
            System.out.print("Enter design number: ");
            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
                continue;
            }
            if (choice < -1 || choice >= designs.size()) {
                System.out.println("Invalid design number. Please try again.");
            } else if (choice != -1) {
                // otherwise, run design view
                new ScannerDesignView(scanner, designs.get(choice).designId(), false).run();
            }
        }
    }
}

class ScannerCreateDesignMenu implements Runnable {
    private final Scanner scanner;
    private final long userId;

    public ScannerCreateDesignMenu(Scanner scanner, long userId) {
        this.scanner = scanner;
        this.userId = userId;
    }

    public void run() {
        System.out.println("\n--- Create New Design ---");
        System.out.print("Enter design nickname: ");
        String nickname = scanner.nextLine();
        System.out.print("Enter design description: ");
        String description = scanner.nextLine();
        String visibility = "";
        while (!visibility.equals("public") && !visibility.equals("private")) {
            System.out.print("Enter visibility (public/private): ");
            visibility = scanner.nextLine();
        }
        String status = "";
        while (!status.equals("planning") && !status.equals("assembling") && !status.equals("built")) {
            System.out.print("Enter status (planning/assembling/built): ");
            status = scanner.nextLine();
        }
        Date creationDate = new Date(System.currentTimeMillis());

        try {
            boolean success = new DesignDao().createDesign(userId, nickname, description, visibility, status,
                    creationDate);
            if (success) {
                System.out.println("Design '" + nickname + "' created successfully!");
            } else {
                System.out.println("Failed to create design.");
            }
        } catch (Exception e) {
            System.out.println("Error creating design: " + e.getMessage());
        }
    }
}

class ScannerHomeMenu implements Runnable {
    private final Scanner scanner;
    private long userId = -1;

    public ScannerHomeMenu(Scanner scanner, long userId) {
        this.scanner = scanner;
        this.userId = userId;
    }

    public void run() {
        boolean running = true;
        while (running) {
            System.out.println("\n--- Home Menu (User ID: " + userId + ") ---");
            System.out.println("1. View/Edit Your Designs");
            System.out.println("2. Browse Public Designs");
            System.out.println("3. New Design");
            System.out.println("4. Browse Parts");
            System.out.println("5. Manage Vendors/Parts");
            System.out.println("6. Socials");
            System.out.println("7. Quit");
            System.out.print("Enter your choice: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    new ScannerUserDesignsMenu(scanner, userId).run();
                    break;
                case "2":
                    new ScannerPublicDesignsMenu(scanner).run();

                    break;
                case "3":
                    new ScannerCreateDesignMenu(scanner, userId).run();
                    break;
                case "4":
                    new ScannerPartMenu(scanner).run();
                    break;
                case "5":
                    new ScannerVendorMenu(scanner, userId).run();
                    break;
                case "6":
                    new ScannerSocialView(scanner, userId).run();
                    break;
                case "7":
                    System.out.println("Exiting application.");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }
}

class ScannerVendorView implements Runnable {
    private final Scanner scanner;
    private final long vendorId;

    public ScannerVendorView(Scanner scanner, long vendorId) {
        this.scanner = scanner;
        this.vendorId = vendorId;
    }

    @Override
    public void run() {
        int choice = -1;
        while (choice != 5) {
            Vendor vendor;
            try {
                vendor = new VendorDao().getVendor((int) vendorId);
            } catch (Exception e) {
                System.out.println("Error getting vendor: " + e.getMessage());
                return;
            }
            if (vendor == null) {
                System.out.println("Vendor not found.");
                return;
            }
            System.out.println("\n--- Vendor ---");
            System.out.println("Name: " + vendor.name());
            System.out.println("Website: " + vendor.websiteLink());
            System.out.println("Products: ");

            List<Sell> sells;
            try {
                sells = new SellsDao().getSells(vendorId);
            } catch (Exception e) {
                System.out.println("Error getting sells: " + e.getMessage());
                return;
            }
            System.out.println("Sells: ");
            for (int i = 0; i < sells.size(); i++) {
                Sell sell = sells.get(i);
                System.out.println("  " + i + ". Part: " + sell.manufacturer() + " " + sell.manufacturerPartId());
                System.out.println("    Inventory: " + sell.inventory());
                System.out.println("    Price: $" + sell.price());
                System.out.println("    Product Link: " + sell.productLink());
            }

            System.out.println("\nActions:");
            System.out.println("1. Edit Vendor Website");
            System.out.println("2. Sell New Part");
            System.out.println("3. Edit Existing Sale");
            System.out.println("4. Delete Existing Sale");
            System.out.println("5. Back");

            System.out.println("Enter your choice: ");

            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid choice. Please try again.");
                continue;
            }
            if (choice == 1) {
                System.out.println("Enter new website link: ");
                String link = scanner.nextLine();
                try {
                    boolean success = new VendorDao().update((int) vendorId, link);
                    if (success) {
                        System.out.println("Website link updated successfully!");
                    } else {
                        System.out.println("Failed to update website link.");
                    }
                } catch (Exception e) {
                    System.out.println("Error updating website link: " + e.getMessage());
                }
            } else if (choice == 2) {
                System.out.println("Enter manufacturer: ");
                String manufacturer = scanner.nextLine();
                System.out.println("Enter manufacturer part ID: ");
                String manufacturerPartId = scanner.nextLine();

                System.out.println("Enter inventory: ");
                int inventory;
                try {
                    inventory = Integer.parseInt(scanner.nextLine());
                } catch (NumberFormatException e) {
                    System.out.println("Invalid inventory. Please try again.");
                    continue;
                }
                if (inventory < 0) { // negative inventory disallowed
                    System.out.println(
                            "Invalid inventory. Please enter a nonnegative number.");
                    continue;
                }

                System.out.println("Enter price: ");
                double price;
                try {
                    price = Double.parseDouble(scanner.nextLine());
                } catch (NumberFormatException e) {
                    System.out.println("Invalid price. Please try again.");
                    continue;
                }
                BigDecimal priceBigDecimal = BigDecimal.valueOf(price);
                if (price < 0 || price > 1e8) { // either negative or too many digits before decimal point
                    System.out.println(
                            "Invalid price. Please enter a nonnegative number with up to 7 digits before the decimal point.");
                }

                System.out.println("Enter product link: ");
                String productLink = scanner.nextLine();

                try {
                    boolean success = new SellsDao().createNewPartAndSell(
                            new Sell((int) vendorId, manufacturer, manufacturerPartId, inventory, productLink,
                                    priceBigDecimal));
                    if (success) {
                        System.out.println("Successfully added sale.");
                    } else {
                        System.out.println("Failed to sell part.");
                    }
                } catch (Exception e) {
                    System.out.println("Error selling part: " + e.getMessage());
                }
            } else if (choice == 3) {
                System.out.println("Enter number of part to edit: ");
                int sellNum;
                try {
                    sellNum = Integer.parseInt(scanner.nextLine());
                } catch (NumberFormatException e) {
                    System.out.println("Invalid number. Please try again.");
                    continue;
                }
                if (sellNum < 0 || sellNum >= sells.size()) {
                    System.out.println(
                            "Invalid selection. Please enter a number between 0 and " + (sells.size() - 1) + ".");
                    continue;
                }
                // otherwise, edit the sell (ask for new inventory, price, and product link)
                Sell sell = sells.get(sellNum);
                System.out.println("Enter new product link: ");
                String productLink = scanner.nextLine();

                System.out.println("Enter new inventory: ");
                int inventory;
                try {
                    inventory = Integer.parseInt(scanner.nextLine());
                } catch (NumberFormatException e) {
                    System.out.println("Invalid inventory. Please try again.");
                    continue;
                }
                if (inventory < 0) { // negative inventory disallowed
                    System.out.println(
                            "Invalid inventory. Please enter a nonnegative number.");
                    continue;
                }

                System.out.println("Enter new price: ");
                double price;
                try {
                    price = Double.parseDouble(scanner.nextLine());
                } catch (NumberFormatException e) {
                    System.out.println("Invalid price. Please try again.");
                    continue;
                }
                BigDecimal priceBigDecimal = BigDecimal.valueOf(price);
                if (price < 0 || price > 1e8) { // either negative or too many digits before decimal point
                    System.out.println(
                            "Invalid price. Please enter a nonnegative number with up to 7 digits before the decimal point.");
                    continue;
                }

                try {
                    Sell toUpdate = new Sell(sell.vendorId(), sell.manufacturer(), sell.manufacturerPartId(), inventory,
                            productLink, priceBigDecimal);
                    boolean success = new SellsDao().update(toUpdate);
                    if (success) {
                        System.out.println("Successfully updated sell.");
                    } else {
                        System.out.println("Failed to update sell.");
                    }
                } catch (Exception e) {
                    System.out.println("Error updating sell: " + e.getMessage());
                }
            } else if (choice == 4) {
                System.out.println("Enter number of part to delete: ");
                int sellNum;
                try {
                    sellNum = Integer.parseInt(scanner.nextLine());
                } catch (NumberFormatException e) {
                    System.out.println("Invalid number. Please try again.");
                    continue;
                }
                if (sellNum < 0 || sellNum >= sells.size()) {
                    System.out.println(
                            "Invalid selection. Please enter a number between 0 and " + (sells.size() - 1) + ".");
                    continue;
                }
                try {
                    Sell toDelete = sells.get(sellNum);
                    boolean success = new SellsDao().delete(toDelete.vendorId(), toDelete.manufacturer(),
                            toDelete.manufacturerPartId());
                    if (success) {
                        System.out.println("Successfully deleted sell.");
                    } else {
                        System.out.println("Failed to delete sell.");
                    }
                } catch (Exception e) {
                    System.out.println("Error deleting sell: " + e.getMessage());
                }
            } else if (choice != 5) {
                System.out.println("Invalid selection. Please try again.");
            }
        }
    }
}

class ScannerVendorMenu implements Runnable {
    private final Scanner scanner;
    private final long userId;

    public ScannerVendorMenu(Scanner scanner, long userId) {
        this.scanner = scanner;
        this.userId = userId;
    }

    @Override
    public void run() {
        int choice = -2;
        while (choice != -1) {
            List<Vendor> vendors;
            try {
                vendors = new VendorDao().getVendors(userId);
            } catch (Exception e) {
                System.out.println("Error getting vendors: " + e.getMessage());
                return;
            }
            if (vendors.size() == 0) {
                System.out.println("You are not a vendor manager.");
                return;
            }
            // otherwise, the user is a vendor manager
            System.out.println("\n--- Your Vendors ---");
            for (int i = 0; i < vendors.size(); i++) {
                System.out.println(i + ". " + vendors.get(i).name());
            }
            System.out.println("Enter the number of a vendor to manage it");
            System.out.println("Or, enter -1 to go back to home menu.");
            System.out.print("Enter vendor number: ");
            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
                continue;
            }
            if (choice < -1 || choice >= vendors.size()) {
                System.out.println("Invalid vendor number. Please try again.");
            } else if (choice != -1) {
                new ScannerVendorView(scanner, vendors.get(choice).vendorId()).run();
            }
        }
    }
}

class ScannerLoginMenu implements Runnable {

    private final Scanner scanner;
    private long currentUserId = -1;

    public ScannerLoginMenu(Scanner scanner) {
        this.scanner = scanner;
    }

    @Override
    public void run() {
        while (currentUserId == -1) {
            System.out.println("\n--- Login Menu ---");
            System.out.println("1. Login");
            System.out.println("2. Create User");
            System.out.println("3. Quit");
            System.out.print("Enter your choice: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    handleLogin();
                    break;
                case "2":
                    handleCreateUser();
                    break;
                case "3":
                    System.out.println("Exiting application.");
                    System.exit(0);
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
        new ScannerHomeMenu(scanner, currentUserId).run();
    }

    private void handleLogin() {
        System.out.print("Username: ");
        String username = scanner.nextLine();
        System.out.print("Password: ");
        String password = scanner.nextLine();

        try {
            long userId = new UserDao().login(username, password);
            if (userId != -1) {
                currentUserId = userId;
                System.out.println("Login successful! Welcome, " + username + ".");
            } else {
                System.out.println("Invalid credentials. Username/password combination not found.");
            }
        } catch (Exception e) {
            System.out.println("Database error during login: " + e.getMessage());
        }
    }

    private void handleCreateUser() {
        System.out.print("New Username: ");
        String username = scanner.nextLine();
        System.out.print("New Password: ");
        String password = scanner.nextLine();

        try {
            long userId = new UserDao().createUser(username, password, false); // Assuming not admin for console app
            currentUserId = userId;
            System.out.println("User '" + username + "' created successfully and logged in.");
        } catch (Exception e) {
            System.out.println("Error creating user: " + e.getMessage());
        }
    }
}

public class ScannerApp implements Runnable {
    private final Scanner scanner;

    public ScannerApp(Scanner scanner) {
        this.scanner = scanner;
    }

    public void run() {
        new ScannerLoginMenu(scanner).run();
    }
}