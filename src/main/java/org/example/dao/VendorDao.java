package org.example.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import org.example.Db;
import org.example.model.Vendor;

public class VendorDao {

    public List<Vendor> getVendors(long userId) throws Exception {
        try (Connection c = Db.get();
                PreparedStatement s = c.prepareStatement(
                        "SELECT v.* FROM VendorManager m INNER JOIN Vendor v ON m.vendor_id = v.vendor_id WHERE m.user_id = ?")) {
            s.setLong(1, userId);
            ResultSet rs = s.executeQuery();
            List<Vendor> results = new ArrayList<>();
            while (rs.next()) {
                results.add(new Vendor(rs.getInt(1), rs.getString(2), rs.getString(3)));
            }
            return results;
        }
    }

    public Vendor getVendor(int vendorId) throws Exception {
        try (Connection c = Db.get();
                PreparedStatement s = c.prepareStatement("SELECT * FROM Vendor WHERE vendor_id = ?")) {
            s.setInt(1, vendorId);
            ResultSet rs = s.executeQuery();
            if (!rs.next()) {
                return null;
            }
            return new Vendor(rs.getInt(1), rs.getString(2), rs.getString(3));
        }
    }

    public boolean update(int vendorId, String websiteLink) throws Exception {
        try (Connection c = Db.get();
                PreparedStatement s = c.prepareStatement("UPDATE Vendor SET website_link = ? WHERE vendor_id = ?")) {
            s.setString(1, websiteLink);
            s.setInt(2, vendorId);
            return s.executeUpdate() == 1;
        }
    }
}
