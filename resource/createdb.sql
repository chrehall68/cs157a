-- setup
drop schema if exists pcparts;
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
    tag_text VARCHAR(100) UNIQUE NOT NULL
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

-- Triggers
-- trigger to set the creation date when something becomes "built"
DELIMITER //
CREATE TRIGGER creation_date_trigger
BEFORE UPDATE ON Design
FOR EACH ROW
BEGIN
    IF NEW.status = 'built' AND OLD.status != 'built' THEN
        SET NEW.creation_date = CURRENT_DATE();
    ELSE IF NEW.status != 'built' AND OLD.status = 'built' THEN
        SET NEW.creation_date = NULL;
    END IF; 
END //
DELIMITER ;

-- View for anonymized public designs
CREATE VIEW AnonymizedDesign AS (
  SELECT d.design_id, d.nickname,
    d.description, d.status, d.creation_date
  FROM Design d
  WHERE d.visibility = 'public'
);

-- Procedure for updating part quantity
-- and maybe removing part from design if quantity = 0
DELIMITER //
CREATE PROCEDURE update_quantity(IN design_id INTEGER UNSIGNED, IN manufacturer VARCHAR(100), IN manufacturer_part_id VARCHAR(100), IN quantity INTEGER UNSIGNED)
BEGIN
  IF quantity=0 THEN
    DELETE FROM DesignPart dp WHERE dp.design_id = design_id AND dp.manufacturer = manufacturer AND dp.manufacturer_part_id = manufacturer_part_id; 
  ELSE 
    UPDATE DesignPart dp SET dp.quantity=quantity WHERE dp.design_id = design_id AND dp.manufacturer = manufacturer AND dp.manufacturer_part_id = manufacturer_part_id;
  END IF;
END //
DELIMITER ;

-- Filler Data
INSERT INTO User (display_name, password, is_admin) VALUES
  ('Alice',   'hash_alice_1', TRUE),
  ('Bob',     'hash_bob_2',   FALSE),
  ('Charlie', 'hash_charlie', FALSE),
  ('Diana',   'hash_diana',   TRUE);

INSERT INTO Social (user_id, link, description) VALUES
  (1,'https://twitter.com/alice','PC builds & tips'),
  (1,'https://github.com/alice','Personal projects'),
  (2,'https://www.linkedin.com/in/bob','Budget builder'),
  (3,'https://example.com/charlie','Workstation notes');

INSERT INTO Vendor (name, website_link) VALUES
  ('Newegg','https://www.newegg.com'),
  ('Micro Center','https://www.microcenter.com'),
  ('Amazon','https://www.amazon.com'),
  ('Best Buy','https://www.bestbuy.com');

INSERT INTO Design (user_id, nickname, description, visibility, status, creation_date) VALUES
  (1,'Alice Gaming Rig','1440p high-FPS gaming','public','built','2024-09-20'),
  (2,'Bob Budget Build','Solid 1080p value','public','planning',NULL),
  (3,'Charlie Workstation','Content & ML workloads','private','assembling',NULL);

INSERT INTO Tag (tag_text) VALUES
  ('gaming'),('budget'),('workstation'),('silent'),('RGB');

-- Design 1: gaming + RGB
INSERT INTO DesignTag (design_id, tag_id) VALUES
  (1,1),(1,5);
-- Design 2: budget
INSERT INTO DesignTag (design_id, tag_id) VALUES
  (2,2);
-- Design 3: workstation
INSERT INTO DesignTag (design_id, tag_id) VALUES
  (3,3),(3,4);

INSERT INTO Part (manufacturer, manufacturer_part_id) VALUES
  ('Intel','i7-13700K'),
  ('AMD','Ryzen 5 5600X'),
  ('NVIDIA','RTX 4070'),
  ('AMD','RX 6800'),
  ('Corsair','Vengeance-16-3200'),
  ('G.Skill','Ripjaws-32-3600'),
  ('ASUS','ROG-B550-F'),
  ('MSI','MAG-Z690-TOMAHAWK'),
  ('Noctua','NH-D15'),
  ('Corsair','H100i'),
  ('Corsair','RM850x'),
  ('EVGA','750G5'),
  ('Samsung','970-EVO-Plus-1TB'),
  ('Seagate','Barracuda-2TB'),
  ('Crucial','MX500-1TB');


INSERT INTO CPU (manufacturer, manufacturer_part_id, clock_speed_ghz, power_draw_w, cores) VALUES
  ('Intel','i7-13700K', 4, 125, 16),
  ('AMD','Ryzen 5 5600X', 4,  65,  6);

INSERT INTO GPU (manufacturer, manufacturer_part_id, clock_speed_ghz, vram_gb, power_draw_w, tflops) VALUES
  ('NVIDIA','RTX 4070', 2, 12, 200, 29),
  ('AMD','RX 6800',    2, 16, 250, 20);

INSERT INTO RAM (manufacturer, manufacturer_part_id, clock_speed_mhz, ram_gb, num_sticks) VALUES
  ('Corsair','Vengeance-16-3200', 3200, 16, 2),
  ('G.Skill','Ripjaws-32-3600',   3600, 32, 2);

INSERT INTO Motherboard (manufacturer, manufacturer_part_id, pcie_slots, ram_slots, cpu_slots, max_memory_gb) VALUES
  ('ASUS','ROG-B550-F',         3, 4, 1, 128),
  ('MSI','MAG-Z690-TOMAHAWK',   4, 4, 1, 128);

INSERT INTO Cooler (manufacturer, manufacturer_part_id, tdp_dissipated_w, power_draw_w, type) VALUES
  ('Noctua','NH-D15', 220, 5, 'air'),
  ('Corsair','H100i', 250, 6, 'water');

INSERT INTO PSU (manufacturer, manufacturer_part_id, wattage_w_rating, rating, efficiency_level) VALUES
  ('Corsair','RM850x', 850, 'gold', 80),
  ('EVGA','750G5',     750, 'gold', 80);

INSERT INTO Storage (manufacturer, manufacturer_part_id, size_gb, type, sequential_read_mb_s, sequential_write_mb_s) VALUES
  ('Samsung','970-EVO-Plus-1TB', 1000, 'nvme',      3500, 3300),
  ('Seagate','Barracuda-2TB',    2000, 'hard disk',  220,  200),
  ('Crucial','MX500-1TB',        1000, 'ssd',        560,  510);

INSERT INTO DesignPart (design_id, manufacturer, manufacturer_part_id, quantity) VALUES
  (1,'Intel','i7-13700K',1),
  (1,'NVIDIA','RTX 4070',1),
  (1,'MSI','MAG-Z690-TOMAHAWK',1),
  (1,'Corsair','Vengeance-16-3200',2),
  (1,'Noctua','NH-D15',1),
  (1,'Corsair','RM850x',1),
  (1,'Samsung','970-EVO-Plus-1TB',1);

INSERT INTO DesignPart (design_id, manufacturer, manufacturer_part_id, quantity) VALUES
  (2,'AMD','Ryzen 5 5600X',1),
  (2,'AMD','RX 6800',1),
  (2,'ASUS','ROG-B550-F',1),
  (2,'G.Skill','Ripjaws-32-3600',1),
  (2,'Corsair','H100i',1),
  (2,'EVGA','750G5',1),
  (2,'Crucial','MX500-1TB',1);

INSERT INTO DesignPart (design_id, manufacturer, manufacturer_part_id, quantity) VALUES
  (3,'Intel','i7-13700K',1),
  (3,'NVIDIA','RTX 4070',1),
  (3,'MSI','MAG-Z690-TOMAHAWK',1),
  (3,'G.Skill','Ripjaws-32-3600',2),
  (3,'Samsung','970-EVO-Plus-1TB',1),
  (3,'Seagate','Barracuda-2TB',2),
  (3,'Corsair','RM850x',1),
  (3,'Noctua','NH-D15',1);

INSERT INTO VendorManager (vendor_id, user_id) VALUES
  (1,1),
  (2,3),
  (3,2);

INSERT INTO Sells (vendor_id, manufacturer, manufacturer_part_id, inventory, product_link, price) VALUES
  -- Newegg
  (1,'Intel','i7-13700K',25,'https://www.newegg.com/p/N82E16819118414',399.99),
  (1,'NVIDIA','RTX 4070',15,'https://www.newegg.com/p/N82E16814932675',1399.99),
  (1,'Corsair','RM850x',30,'https://www.newegg.com/p/N82E16817139258',139.99),
  (1,'Samsung','970-EVO-Plus-1TB',40,'https://www.newegg.com/p/N82E16820147742',149.99),
  (1,'Corsair','Vengeance-16-3200',1,'https://www.newegg.com/p/N82E16820236687',54.99),
  (1,'G.Skill','Ripjaws-32-3600',18,'https://www.newegg.com/p/N82E16820374024',72.99),

  -- Micro Center
  (2,'Corsair','Vengeance-16-3200',45,'https://www.newegg.com/p/N82E16820236687',99.99),
  (2,'AMD','Ryzen 5 5600X',20,'https://www.microcenter.com/product/630283',199.99),
  (2,'ASUS','ROG-B550-F',18,'https://www.microcenter.com/product/626221',149.99),
  (2,'AMD','RX 6800',10,'https://www.microcenter.com/product/629019',469.99),
  (2,'Crucial','MX500-1TB',35,'https://www.microcenter.com/product/492927',74.99),
  (2,'Samsung','970-EVO-Plus-1TB',28,'https://www.microcenter.com/product/508168',139.99),
  (2,'G.Skill','Ripjaws-32-3600',22,'https://www.microcenter.com/product/621003',65.99),

  -- Amazon
  (3,'Noctua','NH-D15',50,'https://www.amazon.com/dp/B00L7UZMAK',129.95),
  (3,'Seagate','Barracuda-2TB',60,'https://www.amazon.com/dp/B07H2RR55Q',54.99),
  (3,'G.Skill','Ripjaws-32-3600',25,'https://www.amazon.com/dp/B08B45V7P1',68.99),
  (3,'EVGA','750G5',22,'https://www.amazon.com/dp/B07WFNQ5YT',119.99),
  (3,'Corsair','H100i',33,'https://www.amazon.com/dp/B07YLMKB75',119.99),
  (3,'Samsung','970-EVO-Plus-1TB',55,'https://www.amazon.com/dp/B07MFZY2F2',129.99),
  (3,'Corsair','RM850x',27,'https://www.amazon.com/dp/B079H5WNXN',129.99),

  -- best buy
  (4,'MSI','MAG-Z690-TOMAHAWK',12,'https://www.bestbuy.com/site/sku-z690-tomahawk',249.99),
  (4,'Samsung','970-EVO-Plus-1TB',20,'https://www.bestbuy.com/site/some-sku-970-evo-plus-1tb',134.99),
  (4,'Corsair','RM850x',16,'https://www.bestbuy.com/site/some-sku-rm850x',119.99);

-- extra inserts to show off the other queries
-- new designs
INSERT INTO Design (user_id, nickname, description, visibility, status, creation_date) VALUES
  (4,'Diana Silent SFF','Whisper-quiet mini-ITX build','public','planning',NULL),
  (1,'Alice NAS Box','Home NAS with multiple drives','private','assembling',NULL);

-- Tags for the new designs
-- Silent SFF: silent
INSERT INTO DesignTag (design_id, tag_id) VALUES
  (4,4);
-- NAS Box: workstation (ish) + silent to keep it quiet
INSERT INTO DesignTag (design_id, tag_id) VALUES
  (5,3),(5,4);

-- Parts for Design 4 (Diana Silent SFF)
INSERT INTO DesignPart (design_id, manufacturer, manufacturer_part_id, quantity) VALUES
  (4,'AMD','Ryzen 5 5600X',1),
  (4,'ASUS','ROG-B550-F',1),
  (4,'G.Skill','Ripjaws-32-3600',2),
  (4,'Noctua','NH-D15',1),
  (4,'EVGA','750G5',1),
  (4,'Crucial','MX500-1TB',1);

-- Parts for Design 5 (Alice NAS Box)
INSERT INTO DesignPart (design_id, manufacturer, manufacturer_part_id, quantity) VALUES
  (5,'Intel','i7-13700K',1),
  (5,'MSI','MAG-Z690-TOMAHAWK',1),
  (5,'G.Skill','Ripjaws-32-3600',1),
  (5,'Noctua','NH-D15',1),
  (5,'Corsair','RM850x',1),
  (5,'Samsung','970-EVO-Plus-1TB',1),
  (5,'Seagate','Barracuda-2TB',4);    -- four drives

