/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smartcost.dao;

import com.smartcost.model.PencatatanBiaya;
import com.smartcost.model.SimulasiHarga;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class SimulasiDAO {

    public int simpan(SimulasiHarga simulasi) throws SQLException {
        try (Connection conn = Koneksi.getConnection()) {
            return simpan(conn, simulasi);
        }
    }

    public int simpan(Connection conn, SimulasiHarga simulasi) throws SQLException {
        String sql = "INSERT INTO simulasi_harga (" +
                     "tanggal, produk_id, volume, biaya_variabel_per_unit, biaya_tetap, hpp, " +
                     "strategi, parameter_persen, harga_jual, margin_persen, " +
                     "bep_unit, bep_rupiah, target_penjualan_min, user_id" +
                     ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            LocalDateTime tgl = simulasi.getTanggal() != null ? simulasi.getTanggal() : LocalDateTime.now();

            ps.setTimestamp(1, Timestamp.valueOf(tgl));
            ps.setInt(2, simulasi.getProdukId());
            ps.setInt(3, simulasi.getVolume());
            ps.setBigDecimal(4, defaultZero(simulasi.getBiayaVariabelPerUnit()));
            ps.setBigDecimal(5, defaultZero(simulasi.getBiayaTetap()));
            ps.setBigDecimal(6, defaultZero(simulasi.getHpp()));
            ps.setString(7, simulasi.getStrategi());
            ps.setBigDecimal(8, defaultZero(simulasi.getParameterPersen()));
            ps.setBigDecimal(9, defaultZero(simulasi.getHargaJual()));
            ps.setBigDecimal(10, defaultZero(simulasi.getMarginPersen()));
            ps.setInt(11, simulasi.getBepUnit());
            ps.setBigDecimal(12, defaultZero(simulasi.getBepRupiah()));
            ps.setInt(13, simulasi.getTargetPenjualanMin());
            ps.setInt(14, simulasi.getUserId());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        int generatedId = keys.getInt(1);
                        simulasi.setId(generatedId);
                        return generatedId;
                    }
                }
            }
        }
        return -1;
    }

    /**
     * Menyimpan simulasi harga dan pencatatan biaya terkait dalam satu transaksi atomik.
     * Jika salah satu gagal, seluruh perubahan di-rollback.
     */
    public int simpanDenganPencatatan(SimulasiHarga simulasi, PencatatanBiaya biayaTerkait, BiayaDAO biayaDAO)
            throws SQLException {
        Connection conn = null;
        try {
            conn = Koneksi.getTransactionConnection();

            int idSimulasi = simpan(conn, simulasi);
            if (idSimulasi <= 0) {
                throw new SQLException("Gagal menyimpan data simulasi harga.");
            }

            if (biayaTerkait != null && biayaDAO != null) {
                int idBiaya = biayaDAO.simpan(conn, biayaTerkait);
                if (idBiaya <= 0) {
                    throw new SQLException("Gagal menyimpan pencatatan biaya terkait simulasi.");
                }
            }

            conn.commit();
            return idSimulasi;
        } catch (SQLException ex) {
            Koneksi.rollbackQuietly(conn);
            throw ex;
        } finally {
            Koneksi.closeQuietly(conn);
        }
    }

    public List<SimulasiHarga> ambilRiwayat() throws SQLException {
        String sql = "SELECT id, tanggal, produk_id, volume, biaya_variabel_per_unit, biaya_tetap, hpp, " +
                     "strategi, parameter_persen, harga_jual, margin_persen, " +
                     "bep_unit, bep_rupiah, target_penjualan_min, user_id " +
                     "FROM simulasi_harga ORDER BY tanggal DESC, id DESC";
        List<SimulasiHarga> hasil = new ArrayList<>();

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                hasil.add(mapRowToSimulasi(rs));
            }
        }
        return hasil;
    }

    public List<SimulasiHarga> ambilRiwayatByProduk(int produkId) throws SQLException {
        String sql = "SELECT id, tanggal, produk_id, volume, biaya_variabel_per_unit, biaya_tetap, hpp, " +
                     "strategi, parameter_persen, harga_jual, margin_persen, " +
                     "bep_unit, bep_rupiah, target_penjualan_min, user_id " +
                     "FROM simulasi_harga WHERE produk_id = ? ORDER BY tanggal DESC, id DESC";
        List<SimulasiHarga> hasil = new ArrayList<>();

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, produkId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(mapRowToSimulasi(rs));
                }
            }
        }
        return hasil;
    }

    private BigDecimal defaultZero(BigDecimal val) {
        return val != null ? val : BigDecimal.ZERO;
    }

    private SimulasiHarga mapRowToSimulasi(ResultSet rs) throws SQLException {
        SimulasiHarga s = new SimulasiHarga();
        s.setId(rs.getInt("id"));

        Timestamp ts = rs.getTimestamp("tanggal");
        if (ts != null) {
            s.setTanggal(ts.toLocalDateTime());
        }

        s.setProdukId(rs.getInt("produk_id"));
        s.setVolume(rs.getInt("volume"));
        s.setBiayaVariabelPerUnit(rs.getBigDecimal("biaya_variabel_per_unit"));
        s.setBiayaTetap(rs.getBigDecimal("biaya_tetap"));
        s.setHpp(rs.getBigDecimal("hpp"));
        s.setStrategi(rs.getString("strategi"));
        s.setParameterPersen(rs.getBigDecimal("parameter_persen"));
        s.setHargaJual(rs.getBigDecimal("harga_jual"));
        s.setMarginPersen(rs.getBigDecimal("margin_persen"));
        s.setBepUnit(rs.getInt("bep_unit"));
        s.setBepRupiah(rs.getBigDecimal("bep_rupiah"));
        s.setTargetPenjualanMin(rs.getInt("target_penjualan_min"));
        s.setUserId(rs.getInt("user_id"));
        return s;
    }
}
