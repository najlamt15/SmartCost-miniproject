/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smartcost.dao;

import com.smartcost.model.PencatatanBiaya;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BiayaDAO {

    public int simpan(PencatatanBiaya biaya) throws SQLException {
        try (Connection conn = Koneksi.getConnection()) {
            return simpan(conn, biaya);
        }
    }

    /**
     * Overloaded simpan dengan Connection eksternal agar bisa dipakai
     * di dalam satu transaksi (misalnya saat menyimpan simulasi + pencatatan).
     */
    public int simpan(Connection conn, PencatatanBiaya biaya) throws SQLException {
        String sql = "INSERT INTO pencatatan_biaya " +
                     "(tanggal, periode, produk_id, komponen_id, tenaga_kerja_id, nominal, user_id) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            LocalDate tgl = biaya.getTanggal() != null ? biaya.getTanggal() : LocalDate.now();
            String periode = (biaya.getPeriode() != null && !biaya.getPeriode().isBlank())
                    ? biaya.getPeriode().trim()
                    : tgl.toString().substring(0, 7); // Format YYYY-MM

            ps.setDate(1, Date.valueOf(tgl));
            ps.setString(2, periode);
            ps.setInt(3, biaya.getProdukId());
            ps.setInt(4, biaya.getKomponenId());

            if (biaya.getTenagaKerjaId() != null) {
                ps.setInt(5, biaya.getTenagaKerjaId());
            } else {
                ps.setNull(5, Types.INTEGER);
            }

            BigDecimal nominal = biaya.getNominal() != null ? biaya.getNominal() : BigDecimal.ZERO;
            ps.setBigDecimal(6, nominal);
            ps.setInt(7, biaya.getUserId());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        int generatedId = keys.getInt(1);
                        biaya.setId(generatedId);
                        return generatedId;
                    }
                }
            }
        }
        return -1;
    }

    public List<PencatatanBiaya> ambilSemua() throws SQLException {
        String sql = "SELECT id, tanggal, periode, produk_id, komponen_id, tenaga_kerja_id, nominal, user_id " +
                     "FROM pencatatan_biaya ORDER BY tanggal DESC, id DESC";
        List<PencatatanBiaya> hasil = new ArrayList<>();

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                hasil.add(mapRowToBiaya(rs));
            }
        }
        return hasil;
    }

    public List<PencatatanBiaya> ambilByProduk(int produkId) throws SQLException {
        String sql = "SELECT id, tanggal, periode, produk_id, komponen_id, tenaga_kerja_id, nominal, user_id " +
                     "FROM pencatatan_biaya WHERE produk_id = ? ORDER BY tanggal DESC, id DESC";
        List<PencatatanBiaya> hasil = new ArrayList<>();

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, produkId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(mapRowToBiaya(rs));
                }
            }
        }
        return hasil;
    }

    public List<PencatatanBiaya> ambilByPeriode(String periode) throws SQLException {
        String sql = "SELECT id, tanggal, periode, produk_id, komponen_id, tenaga_kerja_id, nominal, user_id " +
                     "FROM pencatatan_biaya WHERE periode = ? ORDER BY tanggal DESC, id DESC";
        List<PencatatanBiaya> hasil = new ArrayList<>();

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, periode);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(mapRowToBiaya(rs));
                }
            }
        }
        return hasil;
    }

    public List<PencatatanBiaya> ambilByProdukDanPeriode(int produkId, String periode) throws SQLException {
        String sql = "SELECT id, tanggal, periode, produk_id, komponen_id, tenaga_kerja_id, nominal, user_id " +
                     "FROM pencatatan_biaya WHERE produk_id = ? AND periode = ? ORDER BY tanggal DESC, id DESC";
        List<PencatatanBiaya> hasil = new ArrayList<>();

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, produkId);
            ps.setString(2, periode);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(mapRowToBiaya(rs));
                }
            }
        }
        return hasil;
    }

    public boolean hapus(int id) throws SQLException {
        String sql = "DELETE FROM pencatatan_biaya WHERE id = ?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private PencatatanBiaya mapRowToBiaya(ResultSet rs) throws SQLException {
        PencatatanBiaya b = new PencatatanBiaya();
        b.setId(rs.getInt("id"));

        Date tglSql = rs.getDate("tanggal");
        if (tglSql != null) {
            b.setTanggal(tglSql.toLocalDate());
        }

        b.setPeriode(rs.getString("periode"));
        b.setProdukId(rs.getInt("produk_id"));
        b.setKomponenId(rs.getInt("komponen_id"));

        int tkId = rs.getInt("tenaga_kerja_id");
        b.setTenagaKerjaId(rs.wasNull() ? null : tkId);

        b.setNominal(rs.getBigDecimal("nominal"));
        b.setUserId(rs.getInt("user_id"));
        return b;
    }
}

