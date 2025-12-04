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

    public Tag getTag(String tagText) throws Exception {
        try (Connection c = Db.get();
                PreparedStatement s = c.prepareStatement("SELECT * FROM Tag WHERE tag_text = ?")) {
            s.setString(1, tagText);
            ResultSet rs = s.executeQuery();
            if (rs.next()) {
                return new Tag(rs.getInt(1), rs.getString(2));
            } else {
                return null;
            }
        }
    }
}
