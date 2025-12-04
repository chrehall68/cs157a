package org.example.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.example.Db;
import org.example.model.Sell;

public class SellsDao {

    // CREATE (just a Sells row; assumes Part already exists)
    public boolean create(Sell s) {
        String sql = "INSERT INTO `Sells` (vendor_id, manufacturer, manufacturer_part_id, inventory, product_link, price) "
                +
                "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = Db.get();
                PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, s.vendorId());
            ps.setString(2, s.manufacturer());
            ps.setString(3, s.manufacturerPartId());
            ps.setInt(4, s.inventory());
            ps.setString(5, s.productLink());
            ps.setBigDecimal(6, s.price());

            int rows = ps.executeUpdate();
            return rows == 1;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // READ (find row by its composite PK)
    public Sell get(int vendorId, String manufacturer, String partId) {
        String sql = "SELECT vendor_id, manufacturer, manufacturer_part_id, inventory, product_link, price " +
                "FROM `Sells` " +
                "WHERE vendor_id = ? AND manufacturer = ? AND manufacturer_part_id = ?";

        try (Connection c = Db.get();
                PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, vendorId);
            ps.setString(2, manufacturer);
            ps.setString(3, partId);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Sell s = new Sell(
                        rs.getInt("vendor_id"),
                        rs.getString("manufacturer"),
                        rs.getString("manufacturer_part_id"),
                        rs.getInt("inventory"),
                        rs.getString("product_link"),
                        rs.getBigDecimal("price"));
                return s;
            }

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // READ ALL
    public List<Sell> getAll() {
        String sql = "SELECT vendor_id, manufacturer, manufacturer_part_id, inventory, product_link, price " +
                "FROM `Sells`";

        List<Sell> result = new ArrayList<>();

        try (Connection c = Db.get();
                PreparedStatement ps = c.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Sell s = new Sell(
                        rs.getInt("vendor_id"),
                        rs.getString("manufacturer"),
                        rs.getString("manufacturer_part_id"),
                        rs.getInt("inventory"),
                        rs.getString("product_link"),
                        rs.getBigDecimal("price"));
                result.add(s);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return result;
    }

    // READ (by vendor_id)
    public List<Sell> getSells(long vendorId) throws Exception {
        try (Connection c = Db.get();
                PreparedStatement s = c.prepareStatement(
                        "SELECT vendor_id, manufacturer, manufacturer_part_id, inventory, product_link, price FROM Sells WHERE vendor_id = ?")) {
            s.setLong(1, vendorId);
            ResultSet rs = s.executeQuery();
            List<Sell> results = new ArrayList<>();
            while (rs.next()) {
                results.add(new Sell(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getInt(4), rs.getString(5),
                        rs.getBigDecimal(6)));
            }
            return results;
        }
    }

    // UPDATE (by composite PK)
    // Note: we treat vendor_id, manufacturer, manufacturer_part_id as immutable
    // and only update inventory, product_link, price.
    public boolean update(Sell s) {
        String sql = "UPDATE `Sells` " +
                "SET inventory = ?, product_link = ?, price = ? " +
                "WHERE vendor_id = ? AND manufacturer = ? AND manufacturer_part_id = ?";

        try (Connection c = Db.get();
                PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, s.inventory());
            ps.setString(2, s.productLink());
            ps.setBigDecimal(3, s.price());
            ps.setInt(4, s.vendorId());
            ps.setString(5, s.manufacturer());
            ps.setString(6, s.manufacturerPartId());

            int rows = ps.executeUpdate();
            return rows == 1;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // DELETE (by PK)
    public boolean delete(int vendorId, String manufacturer, String partId) {
        String sql = "DELETE FROM `Sells` WHERE vendor_id=? AND manufacturer=? AND manufacturer_part_id=?";
        try (Connection c = Db.get();
                PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, vendorId);
            ps.setString(2, manufacturer);
            ps.setString(3, partId);

            int rows = ps.executeUpdate();
            return rows == 1;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // TRANSACTION:
    // "vendor wants to create a new part and sell x of them"
    //
    // 1) Ensure Part(manufacturer, manufacturer_part_id) exists (insert if missing)
    // 2) Insert row into Sells for that vendor + part
    // Everything happens in ONE transaction; rollback on any failure.
    public boolean createNewPartAndSell(Sell s) {
        String checkPartSql = "SELECT 1 FROM Part WHERE manufacturer = ? AND manufacturer_part_id = ?";
        String insertPartSql = "INSERT INTO Part (manufacturer, manufacturer_part_id) VALUES (?, ?)";
        String insertSellsSql = "INSERT INTO Sells (vendor_id, manufacturer, manufacturer_part_id, inventory, product_link, price) "
                +
                "VALUES (?, ?, ?, ?, ?, ?)";

        Connection c = null;
        try {
            c = Db.get();
            // begin transaction
            c.setAutoCommit(false);

            boolean partExists = false;

            // 1) Check if the Part already exists
            try (PreparedStatement psCheck = c.prepareStatement(checkPartSql)) {
                psCheck.setString(1, s.manufacturer());
                psCheck.setString(2, s.manufacturerPartId());
                try (ResultSet rs = psCheck.executeQuery()) {
                    partExists = rs.next();
                }
            }

            // 2) If it doesn't exist, insert into Part
            if (!partExists) {
                try (PreparedStatement psInsertPart = c.prepareStatement(insertPartSql)) {
                    psInsertPart.setString(1, s.manufacturer());
                    psInsertPart.setString(2, s.manufacturerPartId());
                    int partRows = psInsertPart.executeUpdate();
                    if (partRows != 1) {
                        c.rollback();
                        return false;
                    }
                }
            }

            // 3) Insert into Sells
            try (PreparedStatement psInsertSell = c.prepareStatement(insertSellsSql)) {
                psInsertSell.setInt(1, s.vendorId());
                psInsertSell.setString(2, s.manufacturer());
                psInsertSell.setString(3, s.manufacturerPartId());
                psInsertSell.setInt(4, s.inventory());
                psInsertSell.setString(5, s.productLink());
                psInsertSell.setBigDecimal(6, s.price());

                int sellRows = psInsertSell.executeUpdate();
                if (sellRows != 1) {
                    c.rollback();
                    return false;
                }
            }

            // 4) If we got here, both inserts succeeded
            c.commit();
            return true;

        } catch (Exception e) {
            if (c != null) {
                try {
                    c.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
            return false;
        } finally {
            if (c != null) {
                try {
                    c.setAutoCommit(true);
                    c.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }
}
