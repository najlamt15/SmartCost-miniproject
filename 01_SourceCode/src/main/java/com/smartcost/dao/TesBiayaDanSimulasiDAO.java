/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smartcost.dao;

import com.smartcost.model.PencatatanBiaya;
import com.smartcost.model.SimulasiHarga;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class TesBiayaDanSimulasiDAO {
    public static void main(String[] args) {
        BiayaDAO biayaDAO = new BiayaDAO();
        SimulasiDAO simulasiDAO = new SimulasiDAO();
         // Sesuaikan ID ini dengan data yang benar-benar ada di tabel produk, komponen_biaya, dan users

        int produkIdValid = 1;
        int komponenIdValid = 1;
        int userIdValid = 1;

        try {
            System.out.println("=== 1. CEK DATA AWAL ===");
            List<PencatatanBiaya> daftarBiaya = biayaDAO.ambilSemua();
            System.out.println("Jumlah pencatatan_biaya: " + daftarBiaya.size());
            List<SimulasiHarga> riwayatSimulasi = simulasiDAO.ambilRiwayat();
            System.out.println("Jumlah simulasi_harga: " + riwayatSimulasi.size());
            System.out.println("\n=== 2. UJI SIMPAN & HAPUS BIAYA ===");

            PencatatanBiaya biayaUji = new PencatatanBiaya();

            biayaUji.setTanggal(LocalDate.now());
            biayaUji.setPeriode("2026-12");
            biayaUji.setProdukId(produkIdValid);
            biayaUji.setKomponenId(komponenIdValid);
            biayaUji.setTenagaKerjaId(null);
            biayaUji.setNominal(new BigDecimal("250000.00"));
            biayaUji.setUserId(userIdValid);

            int idBiayaBaru = biayaDAO.simpan(biayaUji);

            System.out.println("Berhasil simpan pencatatan_biaya dengan ID: " + idBiayaBaru);
            boolean terhapus = biayaDAO.hapus(idBiayaBaru);
            
            System.out.println("Pembersihan data uji biaya (ID " + idBiayaBaru + "): " + terhapus);
            System.out.println("\n=== 3. UJI TRANSAKSI SIMULASI + PENCATATAN (SUKSES) ===");
            
            SimulasiHarga simulasiUji = new SimulasiHarga();
            simulasiUji.setTanggal(LocalDateTime.now());
            simulasiUji.setProdukId(produkIdValid);
            simulasiUji.setVolume(100);
            simulasiUji.setBiayaVariabelPerUnit(new BigDecimal("8000.00"));
            simulasiUji.setBiayaTetap(new BigDecimal("1500000.00"));
            simulasiUji.setHpp(new BigDecimal("23000.00"));
            simulasiUji.setStrategi("COST_PLUS");
            simulasiUji.setParameterPersen(new BigDecimal("30.00"));
            simulasiUji.setHargaJual(new BigDecimal("29900.00"));

            simulasiUji.setMarginPersen(new BigDecimal("23.08"));
            simulasiUji.setBepUnit(69);
            simulasiUji.setBepRupiah(new BigDecimal("2063100.00"));
            simulasiUji.setTargetPenjualanMin(80);
            simulasiUji.setUserId(userIdValid);

            PencatatanBiaya biayaTerkait = new PencatatanBiaya();
            biayaTerkait.setTanggal(LocalDate.now());
            biayaTerkait.setPeriode("2026-12");
            biayaTerkait.setProdukId(produkIdValid);
            biayaTerkait.setKomponenId(komponenIdValid);
            biayaTerkait.setNominal(new BigDecimal("1500000.00"));
            biayaTerkait.setUserId(userIdValid);

            int idSimulasiBaru = simulasiDAO.simpanDenganPencatatan(simulasiUji, biayaTerkait, biayaDAO);

            System.out.println("Berhasil commit transaksi simulasi dengan ID: " + idSimulasiBaru);
            System.out.println("\n=== 4. UJI ROLLBACK TRANSAKSI (SENGAJA GAGAL) ===");

            SimulasiHarga simulasiGagal = new SimulasiHarga();
            simulasiGagal.setTanggal(LocalDateTime.now());
            simulasiGagal.setProdukId(999999); // ID tidak ada -> memicu SQLException & rollback
            simulasiGagal.setVolume(50);
            simulasiGagal.setBiayaVariabelPerUnit(new BigDecimal("5000.00"));
            simulasiGagal.setBiayaTetap(new BigDecimal("500000.00"));
            simulasiGagal.setHpp(new BigDecimal("15000.00"));
            simulasiGagal.setStrategi("COST_PLUS");
            simulasiGagal.setParameterPersen(new BigDecimal("20.00"));
            simulasiGagal.setHargaJual(new BigDecimal("18000.00"));
            simulasiGagal.setMarginPersen(new BigDecimal("16.67"));
            simulasiGagal.setBepUnit(167);
            simulasiGagal.setBepRupiah(new BigDecimal("3006000.00"));
            simulasiGagal.setTargetPenjualanMin(200);
            simulasiGagal.setUserId(userIdValid);

            try {
                simulasiDAO.simpanDenganPencatatan(simulasiGagal, biayaTerkait, biayaDAO);
            } catch (SQLException ex) {
                System.out.println("Rollback berjalan sesuai harapan, error ditangkap: " + ex.getMessage());
            }

        } catch (SQLException e) {
            System.err.println("Terjadi SQLException saat pengujian: " + e.getMessage());
            e.printStackTrace();
        }
    }
}