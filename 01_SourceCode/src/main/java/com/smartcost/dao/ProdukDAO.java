/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smartcost.dao;

import com.smartcost.model.Produk;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ProdukDAO {

    public int simpan(Produk produk) throws SQLException {
        String sql = "INSERT INTO produk (kode, nama, satuan, volume_bulanan) VALUES (?, ?, ?, ?)";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, produk.getKode());
            ps.setString(2, produk.getNama());
            ps.setString(3, produk.getSatuan());
            ps.setInt(4, produk.getVolumeBulanan());

            int affectedRows = ps.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        int generatedId = keys.getInt(1);
                        produk.setId(generatedId);
                        return generatedId;
                    }
                }
            }
        }
        return -1;
    }

    public List<Produk> ambilSemua() throws SQLException {
        return ambilSemuaUrut("id", true);
    }

    public List<Produk> ambilSemuaUrut(String kolomUrut, boolean ascending) throws SQLException {
        String kolomAman = validasiKolomUrut(kolomUrut);
        String arah = ascending ? "ASC" : "DESC";
        String sql = "SELECT id, kode, nama, satuan, volume_bulanan " +
                     "FROM produk ORDER BY " + kolomAman + " " + arah;

        List<Produk> hasil = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                hasil.add(mapRowToProduk(rs));
            }
        }
        return hasil;
    }

    public Produk cariById(int id) throws SQLException {
        String sql = "SELECT id, kode, nama, satuan, volume_bulanan FROM produk WHERE id = ?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToProduk(rs);
                }
            }
        }
        return null;
    }

    public Produk cariByKode(String kode) throws SQLException {
        String sql = "SELECT id, kode, nama, satuan, volume_bulanan FROM produk WHERE kode = ?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, kode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToProduk(rs);
                }
            }
        }
        return null;
    }

    public List<Produk> cari(String keyword) throws SQLException {
        String sql = "SELECT id, kode, nama, satuan, volume_bulanan " +
                     "FROM produk " +
                     "WHERE kode LIKE ? OR nama LIKE ? OR satuan LIKE ? " +
                     "ORDER BY nama ASC";
        String pattern = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        List<Produk> hasil = new ArrayList<>();

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(mapRowToProduk(rs));
                }
            }
        }
        return hasil;
    }

    public boolean update(Produk produk) throws SQLException {
        String sql = "UPDATE produk SET kode = ?, nama = ?, satuan = ?, volume_bulanan = ? " +
                     "WHERE id = ?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, produk.getKode());
            ps.setString(2, produk.getNama());
            ps.setString(3, produk.getSatuan());
            ps.setInt(4, produk.getVolumeBulanan());
            ps.setInt(5, produk.getId());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean hapus(int id) throws SQLException {
        String sql = "DELETE FROM produk WHERE id = ?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private String validasiKolomUrut(String kolom) {
        if (kolom == null) {
            return "id";
        }
        switch (kolom.toLowerCase()) {
            case "kode":
                return "kode";
            case "nama":
                return "nama";
            case "satuan":
                return "satuan";
            case "volume_bulanan":
            case "volumebulanan":
                return "volume_bulanan";
            default:
                return "id";
        }
    }

    private Produk mapRowToProduk(ResultSet rs) throws SQLException {
        Produk p = new Produk();
        p.setId(rs.getInt("id"));
        p.setKode(rs.getString("kode"));
        p.setNama(rs.getString("nama"));
        p.setSatuan(rs.getString("satuan"));
        p.setVolumeBulanan(rs.getInt("volume_bulanan"));
        return p;
    }
}

