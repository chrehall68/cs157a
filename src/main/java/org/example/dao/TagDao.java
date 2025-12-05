package org.example.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import org.example.Db;
import org.example.model.Tag;

public class TagDao {
    public List<Tag> getTags() throws Exception {
        try (Connection c = Db.get(); PreparedStatement s = c.prepareStatement("SELECT * FROM Tag")) {
            ResultSet rs = s.executeQuery();
            List<Tag> results = new ArrayList<>();
            while (rs.next()) {
                results.add(new Tag(rs.getInt(1), rs.getString(2)));
            }
            return results;
        }
    }

    public boolean createTag(String tagText) throws Exception {
        try (Connection c = Db.get();
                PreparedStatement s = c.prepareStatement("INSERT INTO Tag (tag_text) VALUES (?)")) {
            s.setString(1, tagText);
            int rows = s.executeUpdate();
            return rows == 1; // true iff exactly one row was inserted
        }
    }

    public boolean createAndAddTag(String tagText, int designId) throws Exception {
        // uses a transaction. Rollback if the transaction fails.
        Connection c = null;
        try {
            c = Db.get();
            PreparedStatement s1 = c.prepareStatement("INSERT INTO Tag (tag_text) VALUES (?)");
            PreparedStatement s2 = c.prepareStatement("SELECT tag_id FROM Tag WHERE tag_text = ?");
            PreparedStatement s3 = c.prepareStatement("INSERT INTO DesignTag (design_id, tag_id) VALUES (?, ?)");
            c.setAutoCommit(false);
            s1.setString(1, tagText);
            s2.setString(1, tagText);

            // if this doesn't error, it succeeded
            s1.executeUpdate();
            ResultSet rs = s2.executeQuery();
            rs.next();
            int tagId = rs.getInt(1);
            s3.setInt(1, designId);
            s3.setInt(2, tagId);
            int rows = s3.executeUpdate();
            c.commit();
            return rows == 1; // true iff exactly one row was inserted
        } catch (Exception e) {
            // transaction failed
            // (ie could be bc a concurrent transaction already inserted the tag)
            if (c != null) {
                c.rollback();
            }
            throw new Exception("Rolled back transaction because could not insert tag (already exists).");
        }
    }
}
