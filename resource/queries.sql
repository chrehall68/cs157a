-- index example
-- uses the fact that there's an index on price
-- so we just use the index rather than doing a full table search
SELECT * FROM Sells WHERE price > ? AND price < ?;

-- 2-table joins
-- "find most commonly used parts sold by a vendor"
-- useful for vendors who want to figure out which of their products are popular
SELECT dp.manufacturer, dp.manufacturer_part_id, SUM(dp.quantity) AS times_used
FROM DesignPart dp INNER JOIN Sells s
ON dp.manufacturer = s.manufacturer
AND dp.manufacturer_part_id = s.manufacturer_part_id
WHERE s.vendor_id = ?
GROUP BY dp.manufacturer, dp.manufacturer_part_id
ORDER BY times_used;

-- subquery
-- get minimum cost to buy all parts in a specific design
SELECT SUM(sub.cheaper_price_sum + sub.price * (dp.quantity - sub.cheaper_inventory))
FROM (
    -- subquery to find the cumulative cost to buy
    -- some amount of a part
     SELECT SUM(other.inventory) AS cheaper_inventory,
     SUM(other.inventory * other.price) AS cheaper_price_sum,
     s.price,
     s.inventory,
     s.manufacturer,
     s.manufacturer_part_id
     FROM Sells s LEFT JOIN Sells other
     ON other.manufacturer = s.manufacturer
     AND other.manufacturer_part_id = s.manufacturer_part_id
     -- enforce some ordering if there are ties for price
     AND (other.price < s.price OR (other.price = s.price AND other.vendor_id < s.vendor_id))
     GROUP BY s.manufacturer, s.manufacturer_part_id, s.vendor_id
) sub INNER JOIN DesignPart dp
ON sub.manufacturer = dp.manufacturer
AND sub.manufacturer_part_id = dp.manufacturer_part_id
-- "where this is the first row such that we have enough inventory
-- to satisfy the requested quantity"
WHERE dp.quantity - sub.cheaper_inventory <= sub.inventory
AND dp.quantity - sub.cheaper_inventory > 0
AND dp.design_id = ?;

-- update
-- set a design to built to fire the trigger
UPDATE Design SET status = 'built' WHERE design_id = ?;

-- show the trigger effect
SELECT design_id, status, creation_date FROM Design
WHERE design_id = ?;

-- 3 table join
-- get the vendors/prices/stock for the parts used in the design
-- in alphabetical order by vendor, then part
SELECT dp.design_id,
       dp.manufacturer, dp.manufacturer_part_id,
       v.name AS vendor, s.price, s.inventory
FROM DesignPart dp
INNER JOIN Sells s ON s.manufacturer = dp.manufacturer
AND s.manufacturer_part_id = dp.manufacturer_part_id
INNER JOIN Vendor v ON v.vendor_id = s.vendor_id
WHERE dp.design_id = ?
ORDER BY vendor, dp.manufacturer, dp.manufacturer_part_id;

-- idea for transactions later:
-- "vendor wants to create a new part and sell x of them"