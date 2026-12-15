/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smartcost.dao;

import com.smartcost.model.KomponenBiaya;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class KomponenBiayaDAO {

    public int simpan(KomponenBiaya komponen) throws SQLException {
        String sql = "INSERT INTO komponen_biaya (nama, jenis, keterangan) VALUES (?, ?, ?)";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, komponen.getNama());
            ps.setString(2, komponen.getJenis());
            ps.setString(3, komponen.getKeterangan());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        int generatedId = keys.getInt(1);
                        komponen.setId(generatedId);
                        return generatedId;
                    }
                }
            }
        }
        return -1;
    }

    public List<KomponenBiaya> ambilSemua() throws SQLException {
        return ambilSemuaUrut("id", true);
    }

    public List<KomponenBiaya> ambilSemuaUrut(String kolomUrut, boolean ascending) throws SQLException {
        String kolomAman = validasiKolomUrut(kolomUrut);
        String arah = ascending ? "ASC" : "DESC";
        String sql = "SELECT id, nama, jenis, keterangan " +
                     "FROM komponen_biaya ORDER BY " + kolomAman + " " + arah;

        List<KomponenBiaya> hasil = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                hasil.add(mapRowToKomponenBiaya(rs));
            }
        }
        return hasil;
    }

    public KomponenBiaya cariById(int id) throws SQLException {
        String sql = "SELECT id, nama, jenis, keterangan FROM komponen_biaya WHERE id = ?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToKomponenBiaya(rs);
                }
            }
        }
        return null;
    }

    public List<KomponenBiaya> cari(String keyword) throws SQLException {
        String sql = "SELECT id, nama, jenis, keterangan " +
                     "FROM komponen_biaya " +
                     "WHERE nama LIKE ? OR jenis LIKE ? OR keterangan LIKE ? " +
                     "ORDER BY nama ASC";
        String pattern = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        List<KomponenBiaya> hasil = new ArrayList<>();

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(mapRowToKomponenBiaya(rs));
                }
            }
        }
        return hasil;
    }

    public boolean update(KomponenBiaya komponen) throws SQLException {
        String sql = "UPDATE komponen_biaya SET nama = ?, jenis = ?, keterangan = ? " +
                     "WHERE id = ?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, komponen.getNama());
            ps.setString(2, komponen.getJenis());
            ps.setString(3, komponen.getKeterangan());
            ps.setInt(4, komponen.getId());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean hapus(int id) throws SQLException {
        String sql = "DELETE FROM komponen_biaya WHERE id = ?";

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
            case "nama":
                return "nama";
            case "jenis":
                return "jenis";
            case "keterangan":
                return "keterangan";
            default:
                return "id";
        }
    }

    private KomponenBiaya mapRowToKomponenBiaya(ResultSet rs) throws SQLException {
        KomponenBiaya kb = new KomponenBiaya();
        kb.setId(rs.getInt("id"));
        kb.setNama(rs.getString("nama"));
        kb.setJenis(rs.getString("jenis"));
        kb.setKeterangan(rs.getString("keterangan"));
        return kb;
    }
}
