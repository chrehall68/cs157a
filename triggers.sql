-- ============================================
-- triggers.sql  (MySQL 8.0+)
-- ============================================
-- Contents:
-- 1) BEFORE UPDATE on Design: set creation_date when status becomes 'built'
-- 2) Price & Inventory audit trails (history tables + triggers on Sells)
-- 3) Guard: ensure a Part is classified into only ONE subtype (CPU/GPU/RAM/Motherboard/Cooler/PSU/Storage)
--    via a helper SQL function + BEFORE INSERT triggers per subtype
-- ============================================

-- 1) When a design is marked built, set creation_date if missing
DROP TRIGGER IF EXISTS trg_design_set_creation_date;
DELIMITER //
CREATE TRIGGER trg_design_set_creation_date
BEFORE UPDATE ON Design
FOR EACH ROW
BEGIN
  IF NEW.status = 'built'
     AND (OLD.status <> 'built' OR OLD.status IS NULL)
     AND NEW.creation_date IS NULL THEN
    SET NEW.creation_date = CURRENT_DATE();
  END IF;
END//
DELIMITER ;

-- 2) Price & inventory audit
CREATE TABLE IF NOT EXISTS PriceHistory (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  vendor_id INT UNSIGNED NOT NULL,
  manufacturer VARCHAR(100) NOT NULL,
  manufacturer_part_id VARCHAR(100) NOT NULL,
  old_price DECIMAL(9,2) NOT NULL,
  new_price DECIMAL(9,2) NOT NULL,
  changed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX (vendor_id, manufacturer, manufacturer_part_id, changed_at)
);

CREATE TABLE IF NOT EXISTS InventoryHistory (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  vendor_id INT UNSIGNED NOT NULL,
  manufacturer VARCHAR(100) NOT NULL,
  manufacturer_part_id VARCHAR(100) NOT NULL,
  old_inventory INT UNSIGNED NOT NULL,
  new_inventory INT UNSIGNED NOT NULL,
  changed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX (vendor_id, manufacturer, manufacturer_part_id, changed_at)
);

DROP TRIGGER IF EXISTS trg_sells_log_price_change;
DELIMITER //
CREATE TRIGGER trg_sells_log_price_change
AFTER UPDATE ON Sells
FOR EACH ROW
BEGIN
  IF NEW.price <> OLD.price THEN
    INSERT INTO PriceHistory (vendor_id, manufacturer, manufacturer_part_id, old_price, new_price)
    VALUES (OLD.vendor_id, OLD.manufacturer, OLD.manufacturer_part_id, OLD.price, NEW.price);
  END IF;
END//
DELIMITER ;

DROP TRIGGER IF EXISTS trg_sells_log_inventory_change;
DELIMITER //
CREATE TRIGGER trg_sells_log_inventory_change
AFTER UPDATE ON Sells
FOR EACH ROW
BEGIN
  IF NEW.inventory <> OLD.inventory THEN
    INSERT INTO InventoryHistory (vendor_id, manufacturer, manufacturer_part_id, old_inventory, new_inventory)
    VALUES (OLD.vendor_id, OLD.manufacturer, OLD.manufacturer_part_id, OLD.inventory, NEW.inventory);
  END IF;
END//
DELIMITER ;

-- 3) Guard against multi-subtype classification
DROP FUNCTION IF EXISTS part_in_other_subtype;
DELIMITER //
CREATE FUNCTION part_in_other_subtype(m VARCHAR(100), mpn VARCHAR(100), self VARCHAR(20))
RETURNS TINYINT DETERMINISTIC
BEGIN
  -- returns 1 if (m, mpn) already exists in some other subtype than 'self'
  IF self <> 'CPU'        AND EXISTS (SELECT 1 FROM CPU         WHERE manufacturer=m AND manufacturer_part_id=mpn) THEN RETURN 1; END IF;
  IF self <> 'GPU'        AND EXISTS (SELECT 1 FROM GPU         WHERE manufacturer=m AND manufacturer_part_id=mpn) THEN RETURN 1; END IF;
  IF self <> 'RAM'        AND EXISTS (SELECT 1 FROM RAM         WHERE manufacturer=m AND manufacturer_part_id=mpn) THEN RETURN 1; END IF;
  IF self <> 'Motherboard'AND EXISTS (SELECT 1 FROM Motherboard WHERE manufacturer=m AND manufacturer_part_id=mpn) THEN RETURN 1; END IF;
  IF self <> 'Cooler'     AND EXISTS (SELECT 1 FROM Cooler      WHERE manufacturer=m AND manufacturer_part_id=mpn) THEN RETURN 1; END IF;
  IF self <> 'PSU'        AND EXISTS (SELECT 1 FROM PSU         WHERE manufacturer=m AND manufacturer_part_id=mpn) THEN RETURN 1; END IF;
  IF self <> 'Storage'    AND EXISTS (SELECT 1 FROM Storage     WHERE manufacturer=m AND manufacturer_part_id=mpn) THEN RETURN 1; END IF;
  RETURN 0;
END//
DELIMITER ;

-- helper to DRY trigger bodies
DROP TRIGGER IF EXISTS trg_cpu_single_subtype;
DELIMITER //
CREATE TRIGGER trg_cpu_single_subtype
BEFORE INSERT ON CPU
FOR EACH ROW
BEGIN
  IF part_in_other_subtype(NEW.manufacturer, NEW.manufacturer_part_id, 'CPU') = 1 THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Part already belongs to a different subtype';
  END IF;
END//
DELIMITER ;

DROP TRIGGER IF EXISTS trg_gpu_single_subtype;
DELIMITER //
CREATE TRIGGER trg_gpu_single_subtype
BEFORE INSERT ON GPU
FOR EACH ROW
BEGIN
  IF part_in_other_subtype(NEW.manufacturer, NEW.manufacturer_part_id, 'GPU') = 1 THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Part already belongs to a different subtype';
  END IF;
END//
DELIMITER ;

DROP TRIGGER IF EXISTS trg_ram_single_subtype;
DELIMITER //
CREATE TRIGGER trg_ram_single_subtype
BEFORE INSERT ON RAM
FOR EACH ROW
BEGIN
  IF part_in_other_subtype(NEW.manufacturer, NEW.manufacturer_part_id, 'RAM') = 1 THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Part already belongs to a different subtype';
  END IF;
END//
DELIMITER ;

DROP TRIGGER IF EXISTS trg_mb_single_subtype;
DELIMITER //
CREATE TRIGGER trg_mb_single_subtype
BEFORE INSERT ON Motherboard
FOR EACH ROW
BEGIN
  IF part_in_other_subtype(NEW.manufacturer, NEW.manufacturer_part_id, 'Motherboard') = 1 THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Part already belongs to a different subtype';
  END IF;
END//
DELIMITER ;

DROP TRIGGER IF EXISTS trg_cooler_single_subtype;
DELIMITER //
CREATE TRIGGER trg_cooler_single_subtype
BEFORE INSERT ON Cooler
FOR EACH ROW
BEGIN
  IF part_in_other_subtype(NEW.manufacturer, NEW.manufacturer_part_id, 'Cooler') = 1 THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Part already belongs to a different subtype';
  END IF;
END//
DELIMITER ;

DROP TRIGGER IF EXISTS trg_psu_single_subtype;
DELIMITER //
CREATE TRIGGER trg_psu_single_subtype
BEFORE INSERT ON PSU
FOR EACH ROW
BEGIN
  IF part_in_other_subtype(NEW.manufacturer, NEW.manufacturer_part_id, 'PSU') = 1 THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Part already belongs to a different subtype';
  END IF;
END//
DELIMITER ;

DROP TRIGGER IF EXISTS trg_storage_single_subtype;
DELIMITER //
CREATE TRIGGER trg_storage_single_subtype
BEFORE INSERT ON Storage
FOR EACH ROW
BEGIN
  IF part_in_other_subtype(NEW.manufacturer, NEW.manufacturer_part_id, 'Storage') = 1 THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Part already belongs to a different subtype';
  END IF;
END//
DELIMITER ;