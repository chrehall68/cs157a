package org.example.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import org.example.Db;
import org.example.model.Social;

public class SocialDao {
    public List<Social> getSocials(long userId) throws Exception {
        try (Connection c = Db.get();
                PreparedStatement s = c.prepareStatement("SELECT * FROM Social WHERE user_id = ?")) {
            s.setLong(1, userId);
            ResultSet rs = s.executeQuery();
            List<Social> results = new ArrayList<>();
            while (rs.next()) {
                results.add(new Social(rs.getLong(1), rs.getString(2), rs.getString(3)));
            }
            return results;
        }
    }

    public Social getSocial(long userId, String link) throws Exception {
        try (Connection c = Db.get();
                PreparedStatement s = c.prepareStatement("SELECT * FROM Social WHERE user_id = ? AND link = ?")) {
            s.setLong(1, userId);
            s.setString(2, link);
            ResultSet rs = s.executeQuery();
            if (rs.next()) {
                return new Social(rs.getLong(1), rs.getString(2), rs.getString(3));
            }
            return null;
        }
    }

    public boolean addSocial(long userId, String link, String description) throws Exception {
        try (Connection c = Db.get();
                PreparedStatement s = c
                        .prepareStatement("INSERT INTO Social(user_id, link, description) VALUES (?, ?, ?)")) {
            s.setLong(1, userId);
            s.setString(2, link);
            s.setString(3, description);
            return s.executeUpdate() > 0;
        }
    }

    public boolean updateSocial(long userId, String linkPrev, String linkNew, String description) throws Exception {
        try (Connection c = Db.get();
                PreparedStatement s = c
                        .prepareStatement("UPDATE Social SET link=?, description=? WHERE user_id = ? AND link=?")) {
            s.setString(1, linkNew);
            s.setString(2, description);
            s.setLong(3, userId);
            s.setString(4, linkPrev);
            return s.executeUpdate() > 0;
        }
    }

    public boolean deleteSocial(long userId, String link) throws Exception {
        try (Connection c = Db.get();
                PreparedStatement s = c.prepareStatement("DELETE FROM Social WHERE user_id=? AND link=?")) {
            s.setLong(1, userId);
            s.setString(2, link);
            return s.executeUpdate() > 0;
        }
    }
}
