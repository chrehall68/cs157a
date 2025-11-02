-- main entities
CREATE TABLE User(
    user_id INTEGER AUTO_INCREMENT PRIMARY KEY,
    display_name VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(50) UNIQUE NOT NULL,
    is_admin BOOLEAN NOT NULL DEFAULT FALSE
);
CREATE TABLE Design(
    design_id INTEGER AUTO_INCREMENT PRIMARY KEY,
    user_id INTEGER NOT NULL,
    nickname VARCHAR(50) NOT NULL,
    description TEXT NOT NULL DEFAULT (''),
    visibility VARCHAR(50) NOT NULL DEFAULT 'private' CHECK (visibility IN ('private','public')),
    status VARCHAR(50) NOT NULL DEFAULT 'planning' CHECK (status IN ('planning', 'assembling', 'built')),
    -- nullable; should get set when a design's status becomes built
    -- TODO - maybe this is a good place for a trigger later?
    creation_date DATE,
    FOREIGN KEY (user_id) REFERENCES User(user_id)
    ON UPDATE CASCADE ON DELETE CASCADE
);
CREATE TABLE Part(
    manufacturer VARCHAR(50),
    manufacturer_part_id VARCHAR(50),
    PRIMARY KEY (manufacturer, manufacturer_part_id)
);
CREATE TABLE Vendor(
    vendor_id INTEGER AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) UNIQUE NOT NULL,
    website_link VARCHAR(50) NOT NULL
);
CREATE TABLE Tag(
    tag_id INTEGER AUTO_INCREMENT PRIMARY KEY,
    tag_text VARCHAR(50) NOT NULL
);
-- weak entities
CREATE TABLE Social(
    user_id INTEGER,
    link VARCHAR(50),
    description TEXT DEFAULT (''),
    PRIMARY KEY (user_id, link),
    FOREIGN KEY (user_id) REFERENCES User(user_id)
    ON UPDATE CASCADE ON DELETE CASCADE
);
-- ISA subtypes
CREATE TABLE CPU(
    manufacturer VARCHAR(50) NOT NULL,
    manufacturer_part_id VARCHAR(50) NOT NULL,
    clock_speed_ghz INTEGER NOT NULL,
    power_draw_w INTEGER NOT NULL,
    cores INTEGER NOT NULL,
    PRIMARY KEY (manufacturer, manufacturer_part_id),
    FOREIGN KEY (manufacturer, manufacturer_part_id) REFERENCES
    Part(manufacturer, manufacturer_part_id)
    ON UPDATE CASCADE ON DELETE CASCADE
);
CREATE TABLE GPU(
    manufacturer VARCHAR(50) NOT NULL,
    manufacturer_part_id VARCHAR(50) NOT NULL,
    clock_speed_ghz INTEGER NOT NULL,
    vram_gb INTEGER NOT NULL,
    power_draw_w INTEGER NOT NULL,
    tflops INTEGER NOT NULL,
    PRIMARY KEY (manufacturer, manufacturer_part_id),
    FOREIGN KEY (manufacturer, manufacturer_part_id) REFERENCES
    Part(manufacturer, manufacturer_part_id)
    ON UPDATE CASCADE ON DELETE CASCADE
);
CREATE TABLE RAM(
    manufacturer VARCHAR(50) NOT NULL,
    manufacturer_part_id VARCHAR(50) NOT NULL,
    clock_speed_mhz INTEGER NOT NULL,
    ram_gb INTEGER NOT NULL,
    num_sticks INTEGER NOT NULL,
    PRIMARY KEY (manufacturer, manufacturer_part_id),
    FOREIGN KEY (manufacturer, manufacturer_part_id) REFERENCES
    Part(manufacturer, manufacturer_part_id)
    ON UPDATE CASCADE ON DELETE CASCADE
);
CREATE TABLE Motherboard(
    manufacturer VARCHAR(50) NOT NULL,
    manufacturer_part_id VARCHAR(50) NOT NULL,
    pcie_slots INTEGER NOT NULL,
    ram_slots INTEGER NOT NULL,
    cpu_slots INTEGER NOT NULL,
    max_memory_gb INTEGER NOT NULL,
    PRIMARY KEY (manufacturer, manufacturer_part_id),
    FOREIGN KEY (manufacturer, manufacturer_part_id) REFERENCES
    Part(manufacturer, manufacturer_part_id)
    ON UPDATE CASCADE ON DELETE CASCADE
);
CREATE TABLE Cooler(
    manufacturer VARCHAR(50) NOT NULL,
    manufacturer_part_id VARCHAR(50) NOT NULL,
    tdp_dissipated_w INTEGER NOT NULL,
    power_draw_w INTEGER NOT NULL,
    type VARCHAR(10) NOT NULL CHECK (type IN ('water', 'air')),
    PRIMARY KEY (manufacturer, manufacturer_part_id),
    FOREIGN KEY (manufacturer, manufacturer_part_id) REFERENCES
    Part(manufacturer, manufacturer_part_id)
    ON UPDATE CASCADE ON DELETE CASCADE
);
CREATE TABLE PSU(
    manufacturer VARCHAR(50) NOT NULL,
    manufacturer_part_id VARCHAR(50) NOT NULL,
    wattage_w_rating INTEGER NOT NULL,
    rating VARCHAR(20) NOT NULL CHECK (rating IN ('bronze', 'silver', 'gold', 'platinum')),
    efficiency_level INTEGER NOT NULL,  -- for instance, 80
    PRIMARY KEY (manufacturer, manufacturer_part_id),
    FOREIGN KEY (manufacturer, manufacturer_part_id) REFERENCES
    Part(manufacturer, manufacturer_part_id)
    ON UPDATE CASCADE ON DELETE CASCADE
);
CREATE TABLE Storage(
    manufacturer VARCHAR(50) NOT NULL,
    manufacturer_part_id VARCHAR(50) NOT NULL,
    size_gb INTEGER NOT NULL,
    type VARCHAR(20) NOT NULL CHECK (type IN ('ssd', 'nvme', 'hard disk')),
    sequential_read_mb_s INTEGER NOT NULL,
    sequential_write_mb_s INTEGER NOT NULL,
    PRIMARY KEY (manufacturer, manufacturer_part_id),
    FOREIGN KEY (manufacturer, manufacturer_part_id) REFERENCES
    Part(manufacturer, manufacturer_part_id)
    ON UPDATE CASCADE ON DELETE CASCADE
);
-- junction tables
CREATE TABLE DesignTag(
    design_id INTEGER,
    tag_id INTEGER,
    PRIMARY KEY (design_id, tag_id),
    FOREIGN KEY (design_id) REFERENCES Design(design_id)
    ON UPDATE CASCADE ON DELETE CASCADE,
    FOREIGN KEY (tag_id) REFERENCES Tag(tag_id)
    ON UPDATE CASCADE ON DELETE CASCADE
);
CREATE TABLE DesignPart(
    design_id INTEGER,
    manufacturer VARCHAR(50),
    manufacturer_part_id VARCHAR(50),
    quantity INTEGER NOT NULL,
    PRIMARY KEY (design_id, manufacturer, manufacturer_part_id),
    FOREIGN KEY (design_id) REFERENCES Design(design_id)
    ON UPDATE CASCADE ON DELETE CASCADE,
    FOREIGN KEY (manufacturer, manufacturer_part_id) REFERENCES
    Part(manufacturer, manufacturer_part_id)
    ON UPDATE CASCADE ON DELETE CASCADE
);
CREATE TABLE Sells(
    vendor_id INTEGER,
    manufacturer VARCHAR(50),
    manufacturer_part_id VARCHAR(50),
    inventory INTEGER NOT NULL,  -- how many of the item are available
    product_link VARCHAR(50) NOT NULL,
    price DECIMAL(9, 2) NOT NULL,  -- x,xxx,xxx.xx
    PRIMARY KEY (vendor_id, manufacturer, manufacturer_part_id),
    FOREIGN KEY (vendor_id) REFERENCES Vendor(vendor_id)
    ON UPDATE CASCADE ON DELETE CASCADE,
    FOREIGN KEY (manufacturer, manufacturer_part_id) REFERENCES
    Part(manufacturer, manufacturer_part_id)
    ON UPDATE CASCADE ON DELETE CASCADE
);
CREATE TABLE VendorManager(
    vendor_id INTEGER,
    user_id INTEGER,
    PRIMARY KEY (vendor_id, user_id),
    FOREIGN KEY (vendor_id) REFERENCES Vendor(vendor_id)
    ON UPDATE CASCADE ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES User(user_id)
    ON UPDATE CASCADE ON DELETE CASCADE
);