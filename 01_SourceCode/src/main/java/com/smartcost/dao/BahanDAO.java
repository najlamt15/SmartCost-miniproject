/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smartcost.dao;

import com.smartcost.model.BahanBaku;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;


public class BahanDAO {

    public int simpan(BahanBaku bahan) throws SQLException {
        String sql = "INSERT INTO bahan_baku (kode, nama, satuan, harga_satuan) VALUES (?, ?, ?, ?)";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, bahan.getKode());
            ps.setString(2, bahan.getNama());
            ps.setString(3, bahan.getSatuan());
            BigDecimal harga = bahan.getHargaSatuan() != null ? bahan.getHargaSatuan() : BigDecimal.ZERO;
            ps.setBigDecimal(4, harga);

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        int generatedId = keys.getInt(1);
                        bahan.setId(generatedId);
                        return generatedId;
                    }
                }
            }
        }
        return -1;
    }

    public List<BahanBaku> ambilSemua() throws SQLException {
        return ambilSemuaUrut("id", true);
    }

    public List<BahanBaku> ambilSemuaUrut(String kolomUrut, boolean ascending) throws SQLException {
        String kolomAman = validasiKolomUrut(kolomUrut);
        String arah = ascending ? "ASC" : "DESC";
        String sql = "SELECT id, kode, nama, satuan, harga_satuan " +
                     "FROM bahan_baku ORDER BY " + kolomAman + " " + arah;

        List<BahanBaku> hasil = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                hasil.add(mapRowToBahan(rs));
            }
        }
        return hasil;
    }

    public BahanBaku cariById(int id) throws SQLException {
        String sql = "SELECT id, kode, nama, satuan, harga_satuan FROM bahan_baku WHERE id = ?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToBahan(rs);
                }
            }
        }
        return null;
    }

    public BahanBaku cariByKode(String kode) throws SQLException {
        String sql = "SELECT id, kode, nama, satuan, harga_satuan FROM bahan_baku WHERE kode = ?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, kode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToBahan(rs);
                }
            }
        }
        return null;
    }

    public List<BahanBaku> cari(String keyword) throws SQLException {
        String sql = "SELECT id, kode, nama, satuan, harga_satuan " +
                     "FROM bahan_baku " +
                     "WHERE kode LIKE ? OR nama LIKE ? OR satuan LIKE ? " +
                     "ORDER BY nama ASC";
        String pattern = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        List<BahanBaku> hasil = new ArrayList<>();

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(mapRowToBahan(rs));
                }
            }
        }
        return hasil;
    }

    public boolean update(BahanBaku bahan) throws SQLException {
        String sql = "UPDATE bahan_baku SET kode = ?, nama = ?, satuan = ?, harga_satuan = ? " +
                     "WHERE id = ?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, bahan.getKode());
            ps.setString(2, bahan.getNama());
            ps.setString(3, bahan.getSatuan());
            BigDecimal harga = bahan.getHargaSatuan() != null ? bahan.getHargaSatuan() : BigDecimal.ZERO;
            ps.setBigDecimal(4, harga);
            ps.setInt(5, bahan.getId());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean hapus(int id) throws SQLException {
        String sql = "DELETE FROM bahan_baku WHERE id = ?";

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
            case "harga_satuan":
            case "hargasatuan":
                return "harga_satuan";
            default:
                return "id";
        }
    }

    private BahanBaku mapRowToBahan(ResultSet rs) throws SQLException {
        BahanBaku b = new BahanBaku();
        b.setId(rs.getInt("id"));
        b.setKode(rs.getString("kode"));
        b.setNama(rs.getString("nama"));
        b.setSatuan(rs.getString("satuan"));
        b.setHargaSatuan(rs.getBigDecimal("harga_satuan"));
        return b;
    }
}

