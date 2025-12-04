package org.example.dao;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import org.example.Db;
import org.example.model.AnonymizedDesign;
import org.example.model.Design;
import org.example.model.DesignVendorSells;
import org.example.model.Tag;
import org.example.model.parts.CPU;
import org.example.model.parts.Cooler;
import org.example.model.parts.GPU;
import org.example.model.parts.Motherboard;
import org.example.model.parts.PSU;
import org.example.model.parts.PartId;
import org.example.model.parts.PartInfo;
import org.example.model.parts.Parts;
import org.example.model.parts.RAM;
import org.example.model.parts.Storage;

public class DesignDao {
    public List<Design> getUserDesigns(long userId) throws Exception {
        try {
            Connection c = Db.get();
            PreparedStatement s = c.prepareStatement("SELECT * FROM Design WHERE user_id=?");
            s.setLong(1, userId);
            ResultSet rs = s.executeQuery();
            List<Design> results = new ArrayList<>();
            while (rs.next()) {
                Design design = new Design(
                        rs.getInt(1),
                        rs.getInt(2),
                        rs.getString(3),
                        rs.getString(4),
                        rs.getString(5),
                        rs.getString(6),
                        rs.getDate(7));
                results.add(design);
            }
            rs.close();
            s.close();
            c.close();
            return results;
        } catch (Exception e) {
            throw e;
        }
    }

    public List<AnonymizedDesign> getAnonymizedDesigns() throws Exception {
        try (Connection c = Db.get(); PreparedStatement s = c.prepareStatement("SELECT * FROM AnonymizedDesign")) {
            ResultSet rs = s.executeQuery();
            List<AnonymizedDesign> results = new ArrayList<>();
            while (rs.next()) {
                AnonymizedDesign design = new AnonymizedDesign(
                        rs.getInt(1),
                        rs.getString(2),
                        rs.getString(3),
                        rs.getString(4),
                        rs.getDate(5));
                results.add(design);
            }
            return results;
        } catch (Exception e) {
            throw e;
        }
    }

    public AnonymizedDesign getAnonymizedDesign(int designId) throws Exception {
        try (Connection c = Db.get();
                PreparedStatement s = c.prepareStatement("SELECT * FROM AnonymizedDesign WHERE design_id=?")) {
            s.setInt(1, designId);
            ResultSet rs = s.executeQuery();
            if (rs.next()) {
                return new AnonymizedDesign(
                        rs.getInt(1),
                        rs.getString(2),
                        rs.getString(3),
                        rs.getString(4),
                        rs.getDate(5));
            } else {
                return null;
            }
        }
    }

    public boolean createDesign(long userId, String nickname, String description, String visibility, String status,
            Date creationDate) throws Exception {
        try (Connection c = Db.get();
                PreparedStatement s = c.prepareStatement(
                        "INSERT INTO Design(user_id, nickname, description, visibility, status, creation_date) VALUES (?, ?, ?, ?, ?, ?)")) {
            s.setLong(1, userId);
            s.setString(2, nickname);
            s.setString(3, description);
            s.setString(4, visibility);
            s.setString(5, status);
            s.setDate(6, creationDate);
            return s.executeUpdate() > 0;
        }
    }

    public Design getDesign(int designId) throws Exception {
        try (Connection c = Db.get();
                PreparedStatement s = c.prepareStatement("SELECT * FROM Design WHERE design_id=?")) {
            s.setInt(1, designId);
            ResultSet rs = s.executeQuery();
            if (rs.next()) {
                return new Design(
                        rs.getInt(1),
                        rs.getInt(2),
                        rs.getString(3),
                        rs.getString(4),
                        rs.getString(5),
                        rs.getString(6),
                        rs.getDate(7));
            } else {
                return null;
            }
        }
    }

    public boolean updateDesign(int designId, String nickname, String description, String visibility, String status,
            Date creationDate) throws Exception {
        try (Connection c = Db.get();
                PreparedStatement s = c.prepareStatement(
                        "UPDATE Design SET nickname=?, description=?, visibility=?, status=?, creation_date=? WHERE design_id=?")) {
            s.setString(1, nickname);
            s.setString(2, description);
            s.setString(3, visibility);
            s.setString(4, status);
            s.setDate(5, creationDate);
            s.setInt(6, designId);
            return s.executeUpdate() > 0;
        }
    }

    public boolean addPart(int designId, String manufacturer, String manufacturerPartId, int quantity)
            throws Exception {
        try (Connection c = Db.get();
                PreparedStatement s = c.prepareStatement("INSERT INTO DesignPart VALUES (?, ?, ?, ?)")) {
            s.setInt(1, designId);
            s.setString(2, manufacturer);
            s.setString(3, manufacturerPartId);
            s.setInt(4, quantity);
            return s.executeUpdate() > 0;
        }
    }

    public boolean updateQuantity(int designId, String manufacturer, String manufacturerPartId, int quantity)
            throws Exception {
        try (Connection c = Db.get(); CallableStatement s = c.prepareCall("CALL update_quantity(?, ?, ?, ?)")) {
            s.setInt(1, designId);
            s.setString(2, manufacturer);
            s.setString(3, manufacturerPartId);
            s.setInt(4, quantity);
            s.execute();
            return s.getUpdateCount() > 0;
        }
    }

    public boolean deleteDesign(int designId) throws Exception {
        try (Connection c = Db.get();
                PreparedStatement s = c.prepareStatement("DELETE FROM Design WHERE design_id=?")) {
            s.setInt(1, designId);
            return s.executeUpdate() > 0;
        }
    }

    public Parts getParts(int designId) throws Exception {
        try {
            Connection c = Db.get();
            // first, select CPUs
            PreparedStatement s = c.prepareStatement(
                    "SELECT c.*, p.quantity FROM CPU c INNER JOIN DesignPart p ON c.manufacturer = p.manufacturer AND c.manufacturer_part_id = p.manufacturer_part_id WHERE p.design_id = ?");
            s.setInt(1, designId);
            List<PartInfo<CPU>> cpus = new ArrayList<>();
            ResultSet rs = s.executeQuery();
            while (rs.next()) {
                CPU cpu = new CPU(new PartId(rs.getString(1), rs.getString(2)), rs.getInt(3),
                        rs.getInt(4), rs.getInt(5));
                cpus.add(new PartInfo<CPU>(cpu, rs.getInt(6)));
            }
            rs.close();
            s.close();

            // next, select GPUs
            s = c.prepareStatement(
                    "SELECT g.*, p.quantity FROM GPU g INNER JOIN DesignPart p ON g.manufacturer = p.manufacturer AND g.manufacturer_part_id = p.manufacturer_part_id WHERE p.design_id = ?");
            s.setInt(1, designId);
            List<PartInfo<GPU>> gpus = new ArrayList<>();
            rs = s.executeQuery();
            while (rs.next()) {
                GPU gpu = new GPU(new PartId(rs.getString(1), rs.getString(2)), rs.getInt(3),
                        rs.getInt(4), rs.getInt(5), rs.getInt(6));
                gpus.add(new PartInfo<GPU>(gpu, rs.getInt(7)));
            }
            rs.close();
            s.close();

            // RAM
            s = c.prepareStatement(
                    "SELECT r.*, p.quantity FROM RAM r INNER JOIN DesignPart p ON r.manufacturer = p.manufacturer AND r.manufacturer_part_id = p.manufacturer_part_id WHERE p.design_id = ?");
            s.setInt(1, designId);
            List<PartInfo<RAM>> rams = new ArrayList<>();
            rs = s.executeQuery();
            while (rs.next()) {
                RAM ram = new RAM(new PartId(rs.getString(1), rs.getString(2)), rs.getInt(3),
                        rs.getInt(4), rs.getInt(5));
                rams.add(new PartInfo<RAM>(ram, rs.getInt(6)));
            }
            rs.close();
            s.close();

            // Motherboard
            s = c.prepareStatement(
                    "SELECT m.*, p.quantity FROM Motherboard m INNER JOIN DesignPart p ON m.manufacturer = p.manufacturer AND m.manufacturer_part_id = p.manufacturer_part_id WHERE p.design_id = ?");
            s.setInt(1, designId);
            List<PartInfo<Motherboard>> motherboards = new ArrayList<>();
            rs = s.executeQuery();
            while (rs.next()) {
                Motherboard motherboard = new Motherboard(new PartId(rs.getString(1), rs.getString(2)), rs.getInt(3),
                        rs.getInt(4), rs.getInt(5), rs.getInt(6));
                motherboards.add(new PartInfo<Motherboard>(motherboard, rs.getInt(7)));
            }
            rs.close();
            s.close();

            // Cooler
            s = c.prepareStatement(
                    "SELECT c.*, p.quantity FROM Cooler c INNER JOIN DesignPart p ON c.manufacturer = p.manufacturer AND c.manufacturer_part_id = p.manufacturer_part_id WHERE p.design_id = ?");
            s.setInt(1, designId);
            List<PartInfo<Cooler>> coolers = new ArrayList<>();
            rs = s.executeQuery();
            while (rs.next()) {
                Cooler cooler = new Cooler(new PartId(rs.getString(1), rs.getString(2)), rs.getInt(3),
                        rs.getInt(4), rs.getString(5));
                coolers.add(new PartInfo<Cooler>(cooler, rs.getInt(6)));
            }
            rs.close();
            s.close();

            // PSU
            s = c.prepareStatement(
                    "SELECT psu.*, p.quantity FROM PSU psu INNER JOIN DesignPart p ON psu.manufacturer = p.manufacturer AND psu.manufacturer_part_id = p.manufacturer_part_id WHERE p.design_id = ?");
            s.setInt(1, designId);
            List<PartInfo<PSU>> psus = new ArrayList<>();
            rs = s.executeQuery();
            while (rs.next()) {
                PSU psu = new PSU(new PartId(rs.getString(1), rs.getString(2)), rs.getInt(3),
                        rs.getString(4), rs.getInt(5));
                psus.add(new PartInfo<PSU>(psu, rs.getInt(6)));
            }
            rs.close();
            s.close();

            // Storage
            s = c.prepareStatement(
                    "SELECT s.*, p.quantity FROM Storage s INNER JOIN DesignPart p ON s.manufacturer = p.manufacturer AND s.manufacturer_part_id = p.manufacturer_part_id WHERE p.design_id = ?");
            s.setInt(1, designId);
            List<PartInfo<Storage>> storages = new ArrayList<>();
            rs = s.executeQuery();
            while (rs.next()) {
                Storage storage = new Storage(new PartId(rs.getString(1), rs.getString(2)), rs.getInt(3),
                        rs.getString(4), rs.getInt(5), rs.getInt(6));
                storages.add(new PartInfo<Storage>(storage, rs.getInt(7)));
            }
            rs.close();
            s.close();

            // cleanup
            c.close();
            return new Parts(cpus, gpus, rams, motherboards, coolers, psus, storages);
        } catch (Exception exception) {
            throw exception;
        }
    }

    public List<DesignVendorSells> getDesignVendorSells(int designId) throws Exception {
        try (
                Connection c = Db.get();
                PreparedStatement s = c.prepareStatement(
                        """
                                SELECT dp.manufacturer, dp.manufacturer_part_id,
                                       v.name AS vendor, v.website_link, s.inventory,
                                       s.product_link, s.price
                                FROM DesignPart dp
                                INNER JOIN Sells s ON s.manufacturer = dp.manufacturer
                                AND s.manufacturer_part_id = dp.manufacturer_part_id
                                INNER JOIN Vendor v ON v.vendor_id = s.vendor_id
                                WHERE dp.design_id = ?
                                ORDER BY dp.manufacturer, dp.manufacturer_part_id, s.price;
                                """)) {
            s.setInt(1, designId);
            ResultSet rs = s.executeQuery();
            List<DesignVendorSells> designVendorSells = new ArrayList<>();
            while (rs.next()) {
                designVendorSells.add(new DesignVendorSells(rs.getString(1), rs.getString(2), rs.getString(3),
                        rs.getString(4), rs.getInt(5), rs.getString(6), rs.getBigDecimal(7)));
            }
            return designVendorSells;
        }
    }

    public List<Tag> getDesignTags(int designId) throws Exception {
        try (
                Connection c = Db.get();
                PreparedStatement s = c.prepareStatement(
                        "SELECT t.tag_id, t.tag_text FROM Tag t INNER JOIN DesignTag dt ON t.tag_id = dt.tag_id WHERE dt.design_id = ?");) {
            s.setInt(1, designId);
            ResultSet rs = s.executeQuery();
            List<Tag> tags = new ArrayList<>();
            while (rs.next()) {
                tags.add(new Tag(rs.getInt(1), rs.getString(2)));
            }
            return tags;
        }
    }

    public boolean deleteTag(int designId, int tagId) throws Exception {
        try (
                Connection c = Db.get();
                PreparedStatement s = c.prepareStatement(
                        "DELETE FROM DesignTag WHERE design_id = ? AND tag_id = ?");) {
            s.setInt(1, designId);
            s.setInt(2, tagId);
            return s.executeUpdate() > 0;
        }
    }

    public boolean addTag(int designId, int tagId) throws Exception {
        try (
                Connection c = Db.get();
                PreparedStatement s = c.prepareStatement("INSERT INTO DesignTag VALUES (?, ?)");) {
            s.setInt(1, designId);
            s.setInt(2, tagId);
            return s.executeUpdate() > 0;
        }

    }
}
