/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smartcost.dao;

import com.smartcost.model.TenagaKerja;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class TenagaKerjaDAO {

    public int simpan(TenagaKerja tk) throws SQLException {
        String sql = "INSERT INTO tenaga_kerja (nama, posisi, jenis, upah_per_bulan) VALUES (?, ?, ?, ?)";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, tk.getNama());
            ps.setString(2, tk.getPosisi());
            ps.setString(3, tk.getJenis());
            BigDecimal upah = tk.getUpahPerBulan() != null ? tk.getUpahPerBulan() : BigDecimal.ZERO;
            ps.setBigDecimal(4, upah);

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        int generatedId = keys.getInt(1);
                        tk.setId(generatedId);
                        return generatedId;
                    }
                }
            }
        }
        return -1;
    }

    public List<TenagaKerja> ambilSemua() throws SQLException {
        return ambilSemuaUrut("id", true);
    }

    public List<TenagaKerja> ambilSemuaUrut(String kolomUrut, boolean ascending) throws SQLException {
        String kolomAman = validasiKolomUrut(kolomUrut);
        String arah = ascending ? "ASC" : "DESC";
        String sql = "SELECT id, nama, posisi, jenis, upah_per_bulan " +
                     "FROM tenaga_kerja ORDER BY " + kolomAman + " " + arah;

        List<TenagaKerja> hasil = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                hasil.add(mapRowToTenagaKerja(rs));
            }
        }
        return hasil;
    }

    public TenagaKerja cariById(int id) throws SQLException {
        String sql = "SELECT id, nama, posisi, jenis, upah_per_bulan FROM tenaga_kerja WHERE id = ?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToTenagaKerja(rs);
                }
            }
        }
        return null;
    }

    public List<TenagaKerja> cari(String keyword) throws SQLException {
        String sql = "SELECT id, nama, posisi, jenis, upah_per_bulan " +
                     "FROM tenaga_kerja " +
                     "WHERE nama LIKE ? OR posisi LIKE ? OR jenis LIKE ? " +
                     "ORDER BY nama ASC";
        String pattern = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        List<TenagaKerja> hasil = new ArrayList<>();

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(mapRowToTenagaKerja(rs));
                }
            }
        }
        return hasil;
    }

    public boolean update(TenagaKerja tk) throws SQLException {
        String sql = "UPDATE tenaga_kerja SET nama = ?, posisi = ?, jenis = ?, upah_per_bulan = ? " +
                     "WHERE id = ?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, tk.getNama());
            ps.setString(2, tk.getPosisi());
            ps.setString(3, tk.getJenis());
            BigDecimal upah = tk.getUpahPerBulan() != null ? tk.getUpahPerBulan() : BigDecimal.ZERO;
            ps.setBigDecimal(4, upah);
            ps.setInt(5, tk.getId());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean hapus(int id) throws SQLException {
        String sql = "DELETE FROM tenaga_kerja WHERE id = ?";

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
            case "posisi":
                return "posisi";
            case "jenis":
                return "jenis";
            case "upah_per_bulan":
            case "upahperbulan":
                return "upah_per_bulan";
            default:
                return "id";
        }
    }

    private TenagaKerja mapRowToTenagaKerja(ResultSet rs) throws SQLException {
        TenagaKerja tk = new TenagaKerja();
        tk.setId(rs.getInt("id"));
        tk.setNama(rs.getString("nama"));
        tk.setPosisi(rs.getString("posisi"));
        tk.setJenis(rs.getString("jenis"));
        tk.setUpahPerBulan(rs.getBigDecimal("upah_per_bulan"));
        return tk;
    }
}

