package org.example.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import org.example.Db;
import org.example.model.parts.CPU;
import org.example.model.parts.Cooler;
import org.example.model.parts.GPU;
import org.example.model.parts.Motherboard;
import org.example.model.parts.PSU;
import org.example.model.parts.PartId;
import org.example.model.parts.RAM;
import org.example.model.parts.Storage;

public class PartDao {

    public List<CPU> getCPUs() throws Exception {
        try (Connection c = Db.get();
                PreparedStatement s = c.prepareStatement("SELECT * FROM CPU");
                ResultSet rs = s.executeQuery();) {

            List<CPU> cpus = new ArrayList<>();
            while (rs.next()) {
                cpus.add(new CPU(new PartId(rs.getString(1), rs.getString(2)), rs.getInt(3), rs.getInt(4),
                        rs.getInt(5)));
            }
            return cpus;
        }
    }

    public List<GPU> getGPUs() throws Exception {
        try (Connection c = Db.get();
                PreparedStatement s = c.prepareStatement("SELECT * FROM GPU");
                ResultSet rs = s.executeQuery();) {

            List<GPU> gpus = new ArrayList<>();
            while (rs.next()) {
                gpus.add(new GPU(new PartId(rs.getString(1), rs.getString(2)), rs.getInt(3), rs.getInt(4),
                        rs.getInt(5), rs.getInt(6)));
            }
            return gpus;
        }
    }

    public List<RAM> getRAMs() throws Exception {
        try (Connection c = Db.get();
                PreparedStatement s = c.prepareStatement("SELECT * FROM RAM");
                ResultSet rs = s.executeQuery();) {

            List<RAM> rams = new ArrayList<>();
            while (rs.next()) {
                rams.add(new RAM(new PartId(rs.getString(1), rs.getString(2)), rs.getInt(3), rs.getInt(4),
                        rs.getInt(5)));
            }
            return rams;
        }
    }

    public List<Motherboard> getMotherboards() throws Exception {
        try (Connection c = Db.get();
                PreparedStatement s = c.prepareStatement("SELECT * FROM Motherboard");
                ResultSet rs = s.executeQuery();) {

            List<Motherboard> motherboards = new ArrayList<>();
            while (rs.next()) {
                motherboards.add(new Motherboard(new PartId(rs.getString(1), rs.getString(2)), rs.getInt(3),
                        rs.getInt(4), rs.getInt(5), rs.getInt(6)));
            }
            return motherboards;
        }
    }

    public List<Cooler> getCoolers() throws Exception {
        try (Connection c = Db.get();
                PreparedStatement s = c.prepareStatement("SELECT * FROM Cooler");
                ResultSet rs = s.executeQuery();) {

            List<Cooler> coolers = new ArrayList<>();
            while (rs.next()) {
                coolers.add(new Cooler(new PartId(rs.getString(1), rs.getString(2)), rs.getInt(3), rs.getInt(4),
                        rs.getString(5)));
            }
            return coolers;
        }
    }

    public List<PSU> getPSU() throws Exception {
        try (Connection c = Db.get();
                PreparedStatement s = c.prepareStatement("SELECT * FROM PSU");
                ResultSet rs = s.executeQuery();) {

            List<PSU> psus = new ArrayList<>();
            while (rs.next()) {
                psus.add(new PSU(new PartId(rs.getString(1), rs.getString(2)), rs.getInt(3), rs.getString(4),
                        rs.getInt(5)));
            }
            return psus;
        }
    }

    public List<Storage> getStorages() throws Exception {
        try (Connection c = Db.get();
                PreparedStatement s = c.prepareStatement("SELECT * FROM Storage");
                ResultSet rs = s.executeQuery();) {

            List<Storage> storages = new ArrayList<>();
            while (rs.next()) {
                storages.add(new Storage(new PartId(rs.getString(1), rs.getString(2)), rs.getInt(3), rs.getString(4),
                        rs.getInt(5), rs.getInt(6)));
            }
            return storages;
        }
    }
}
