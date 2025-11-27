package org.example.dao;

import org.example.Db;
import org.example.model.Sell;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;

public class SellsDao {

    // CREATE
    public boolean create(Sell s) {
        String sql = "INSERT INTO `Sells` (vendor_id, manufacturer, manufacturer_part_id, inventory, product_link, price) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, s.vendorId);
            ps.setString(2, s.manufacturer);
            ps.setString(3, s.manufacturerPartId);
            ps.setInt(4, s.inventory);
            ps.setString(5, s.productLink);
            ps.setBigDecimal(6, s.price);
            int rows = ps.executeUpdate();
            return rows == 1;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }


    // READ (find row with its PK)
    public Sell get(int vendorId, String manufacturer, String partId) {
        String sql = "SELECT vendor_id, manufacturer, manufacturer_part_id, inventory, product_link, price " +
                "FROM `Sells` WHERE vendor_id=? AND manufacturer=? AND manufacturer_part_id=?";
        try (java.sql.Connection c = org.example.Db.get();
             java.sql.PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, vendorId);
            ps.setString(2, manufacturer);
            ps.setString(3, partId);

            try (java.sql.ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    org.example.model.Sell s = new org.example.model.Sell();
                    s.vendorId = rs.getInt("vendor_id");
                    s.manufacturer = rs.getString("manufacturer");
                    s.manufacturerPartId = rs.getString("manufacturer_part_id");
                    s.inventory = rs.getInt("inventory");
                    s.productLink = rs.getString("product_link");
                    s.price = rs.getBigDecimal("price");
                    return s;
                } else {
                    return null;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }


    // READ (all sells for a vendor)
    public List<Sell> listByVendor(int vendorId) {
        String sql = "SELECT vendor_id, manufacturer, manufacturer_part_id, inventory, product_link, price " +
                "FROM `Sells` WHERE vendor_id=? ORDER BY manufacturer, manufacturer_part_id";
        List<Sell> out = new ArrayList<>();
        try (java.sql.Connection c = org.example.Db.get();
             java.sql.PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, vendorId);

            try (java.sql.ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    org.example.model.Sell s = new org.example.model.Sell();
                    s.vendorId = rs.getInt("vendor_id");
                    s.manufacturer = rs.getString("manufacturer");
                    s.manufacturerPartId = rs.getString("manufacturer_part_id");
                    s.inventory = rs.getInt("inventory");
                    s.productLink = rs.getString("product_link");
                    s.price = rs.getBigDecimal("price");
                    out.add(s);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return out;
    }


    // UPDATE (change inventory/link/price)
    public boolean update(Sell s) {
        String sql = "UPDATE `Sells` SET inventory=?, product_link=?, price=? " +
                "WHERE vendor_id=? AND manufacturer=? AND manufacturer_part_id=?";
        try (java.sql.Connection c = org.example.Db.get();
             java.sql.PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, s.inventory);
            ps.setString(2, s.productLink);
            ps.setBigDecimal(3, s.price);

            ps.setInt(4, s.vendorId);
            ps.setString(5, s.manufacturer);
            ps.setString(6, s.manufacturerPartId);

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
        try (java.sql.Connection c = org.example.Db.get();
             java.sql.PreparedStatement ps = c.prepareStatement(sql)) {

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

}
