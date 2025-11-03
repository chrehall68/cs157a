-- setup
create schema pcparts;
use pcparts;

-- main entities
CREATE TABLE User(
    user_id INTEGER UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    display_name VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(100) UNIQUE NOT NULL,
    is_admin BOOLEAN NOT NULL DEFAULT FALSE
);
CREATE TABLE Design(
    design_id INTEGER UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    user_id INTEGER UNSIGNED NOT NULL,
    nickname VARCHAR(100) NOT NULL,
    description TEXT NOT NULL DEFAULT (''),
    visibility VARCHAR(10) NOT NULL DEFAULT 'private' CHECK (visibility IN ('private','public')),
    status VARCHAR(10) NOT NULL DEFAULT 'planning' CHECK (status IN ('planning', 'assembling', 'built')),
    -- nullable; should get set when a design's status becomes built
    -- TODO - maybe this is a good place for a trigger later?
    creation_date DATE,
    FOREIGN KEY (user_id) REFERENCES User(user_id)
    ON UPDATE CASCADE ON DELETE CASCADE
);
CREATE TABLE Part(
    manufacturer VARCHAR(100),
    manufacturer_part_id VARCHAR(100),
    PRIMARY KEY (manufacturer, manufacturer_part_id)
);
CREATE TABLE Vendor(
    vendor_id INTEGER UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) UNIQUE NOT NULL,
    website_link VARCHAR(512) NOT NULL  -- website links can be long
);
CREATE TABLE Tag(
    tag_id INTEGER UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    tag_text VARCHAR(100) NOT NULL
);
-- weak entities
CREATE TABLE Social(
    user_id INTEGER UNSIGNED,
    link VARCHAR(512),  -- links can be long
    description TEXT DEFAULT (''),
    PRIMARY KEY (user_id, link),
    FOREIGN KEY (user_id) REFERENCES User(user_id)
    ON UPDATE CASCADE ON DELETE CASCADE
);
-- ISA subtypes
CREATE TABLE CPU(
    manufacturer VARCHAR(100),
    manufacturer_part_id VARCHAR(100),
    clock_speed_ghz INTEGER UNSIGNED NOT NULL,
    power_draw_w INTEGER UNSIGNED NOT NULL,
    cores INTEGER UNSIGNED NOT NULL,
    PRIMARY KEY (manufacturer, manufacturer_part_id),
    FOREIGN KEY (manufacturer, manufacturer_part_id) REFERENCES
    Part(manufacturer, manufacturer_part_id)
    ON UPDATE CASCADE ON DELETE CASCADE
);
CREATE TABLE GPU(
    manufacturer VARCHAR(100),
    manufacturer_part_id VARCHAR(100),
    clock_speed_ghz INTEGER UNSIGNED NOT NULL,
    vram_gb INTEGER UNSIGNED NOT NULL,
    power_draw_w INTEGER UNSIGNED NOT NULL,
    tflops INTEGER UNSIGNED NOT NULL,
    PRIMARY KEY (manufacturer, manufacturer_part_id),
    FOREIGN KEY (manufacturer, manufacturer_part_id) REFERENCES
    Part(manufacturer, manufacturer_part_id)
    ON UPDATE CASCADE ON DELETE CASCADE
);
CREATE TABLE RAM(
    manufacturer VARCHAR(100),
    manufacturer_part_id VARCHAR(100),
    clock_speed_mhz INTEGER UNSIGNED NOT NULL,
    ram_gb INTEGER UNSIGNED NOT NULL,
    num_sticks INTEGER UNSIGNED NOT NULL,
    PRIMARY KEY (manufacturer, manufacturer_part_id),
    FOREIGN KEY (manufacturer, manufacturer_part_id) REFERENCES
    Part(manufacturer, manufacturer_part_id)
    ON UPDATE CASCADE ON DELETE CASCADE
);
CREATE TABLE Motherboard(
    manufacturer VARCHAR(100),
    manufacturer_part_id VARCHAR(100),
    pcie_slots INTEGER UNSIGNED NOT NULL,
    ram_slots INTEGER UNSIGNED NOT NULL,
    cpu_slots INTEGER UNSIGNED NOT NULL,
    max_memory_gb INTEGER UNSIGNED NOT NULL,
    PRIMARY KEY (manufacturer, manufacturer_part_id),
    FOREIGN KEY (manufacturer, manufacturer_part_id) REFERENCES
    Part(manufacturer, manufacturer_part_id)
    ON UPDATE CASCADE ON DELETE CASCADE
);
CREATE TABLE Cooler(
    manufacturer VARCHAR(100),
    manufacturer_part_id VARCHAR(100),
    tdp_dissipated_w INTEGER UNSIGNED NOT NULL,
    power_draw_w INTEGER UNSIGNED NOT NULL,
    type VARCHAR(10) NOT NULL CHECK (type IN ('water', 'air')),
    PRIMARY KEY (manufacturer, manufacturer_part_id),
    FOREIGN KEY (manufacturer, manufacturer_part_id) REFERENCES
    Part(manufacturer, manufacturer_part_id)
    ON UPDATE CASCADE ON DELETE CASCADE
);
CREATE TABLE PSU(
    manufacturer VARCHAR(100),
    manufacturer_part_id VARCHAR(100),
    wattage_w_rating INTEGER UNSIGNED NOT NULL,
    rating VARCHAR(10) NOT NULL CHECK (rating IN ('bronze', 'silver', 'gold', 'platinum')),
    efficiency_level SMALLINT UNSIGNED NOT NULL CHECK (efficiency_level >= 0 AND efficiency_level <= 100),
    PRIMARY KEY (manufacturer, manufacturer_part_id),
    FOREIGN KEY (manufacturer, manufacturer_part_id) REFERENCES
    Part(manufacturer, manufacturer_part_id)
    ON UPDATE CASCADE ON DELETE CASCADE
);
CREATE TABLE Storage(
    manufacturer VARCHAR(100),
    manufacturer_part_id VARCHAR(100),
    size_gb INTEGER UNSIGNED NOT NULL,
    type VARCHAR(10) NOT NULL CHECK (type IN ('ssd', 'nvme', 'hard disk')),
    sequential_read_mb_s INTEGER UNSIGNED NOT NULL,
    sequential_write_mb_s INTEGER UNSIGNED NOT NULL,
    PRIMARY KEY (manufacturer, manufacturer_part_id),
    FOREIGN KEY (manufacturer, manufacturer_part_id) REFERENCES
    Part(manufacturer, manufacturer_part_id)
    ON UPDATE CASCADE ON DELETE CASCADE
);
-- junction tables
CREATE TABLE DesignTag(
    design_id INTEGER UNSIGNED,
    tag_id INTEGER UNSIGNED,
    PRIMARY KEY (design_id, tag_id),
    FOREIGN KEY (design_id) REFERENCES Design(design_id)
    ON UPDATE CASCADE ON DELETE CASCADE,
    FOREIGN KEY (tag_id) REFERENCES Tag(tag_id)
    ON UPDATE CASCADE ON DELETE CASCADE
);
CREATE TABLE DesignPart(
    design_id INTEGER UNSIGNED,
    manufacturer VARCHAR(100),
    manufacturer_part_id VARCHAR(100),
    quantity INTEGER UNSIGNED NOT NULL CHECK (quantity > 0),
    PRIMARY KEY (design_id, manufacturer, manufacturer_part_id),
    FOREIGN KEY (design_id) REFERENCES Design(design_id)
    ON UPDATE CASCADE ON DELETE CASCADE,
    FOREIGN KEY (manufacturer, manufacturer_part_id) REFERENCES
    Part(manufacturer, manufacturer_part_id)
    ON UPDATE CASCADE ON DELETE CASCADE
);
CREATE TABLE Sells(
    vendor_id INTEGER UNSIGNED,
    manufacturer VARCHAR(100),
    manufacturer_part_id VARCHAR(100),
    inventory INTEGER UNSIGNED NOT NULL,  -- how many of the item are available
    product_link VARCHAR(512) NOT NULL,
    price DECIMAL(9, 2) NOT NULL,  -- x,xxx,xxx.xx
    PRIMARY KEY (vendor_id, manufacturer, manufacturer_part_id),
    FOREIGN KEY (vendor_id) REFERENCES Vendor(vendor_id)
    ON UPDATE CASCADE ON DELETE CASCADE,
    FOREIGN KEY (manufacturer, manufacturer_part_id) REFERENCES
    Part(manufacturer, manufacturer_part_id)
    ON UPDATE CASCADE ON DELETE CASCADE,
    -- index on price for quick lookup
    INDEX price_index (price)
);
CREATE TABLE VendorManager(
    vendor_id INTEGER UNSIGNED,
    user_id INTEGER UNSIGNED,
    PRIMARY KEY (vendor_id, user_id),
    FOREIGN KEY (vendor_id) REFERENCES Vendor(vendor_id)
    ON UPDATE CASCADE ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES User(user_id)
    ON UPDATE CASCADE ON DELETE CASCADE
);

-- TODO - add filler data here:
