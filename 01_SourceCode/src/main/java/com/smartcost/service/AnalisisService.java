/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smartcost.service;

/**
 *
 * @author asus
 */


import com.smartcost.dao.BiayaDAO;
import com.smartcost.dao.SimulasiDAO;
import com.smartcost.exception.HargaTidakValidException;
import com.smartcost.exception.InputTidakValidException;
import com.smartcost.model.Biaya;
import com.smartcost.model.BiayaTetap;
import com.smartcost.model.BiayaVariabel;
import com.smartcost.model.HasilAnalisis;
import com.smartcost.model.PencatatanBiaya;
import com.smartcost.model.SimulasiHarga;
import com.smartcost.strategi.StrategiHarga;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AnalisisService {
    private final HitungService hitungService;
    private final SimulasiDAO simulasiDAO;
    private final BiayaDAO biayaDAO;

    public AnalisisService() {
        this.hitungService = new HitungService();
        this.simulasiDAO = new SimulasiDAO();
        this.biayaDAO = new BiayaDAO();
    }

    /**
     * Menghitung persentase margin keuntungan = ((Harga - HPP) / Harga) * 100
     */
    public double hitungMarginPersen(double hpp, double hargaJual) {
        if (hargaJual <= 0) {
            throw new HargaTidakValidException("Harga jual harus lebih dari 0.");
        }
        return ((hargaJual - hpp) / hargaJual) * 100.0;
    }

    /**
     * Menghitung BEP Unit = Biaya Tetap / (Harga Jual - Biaya Variabel per Unit)
     */
    public int hitungBEPUnit(double totalBiayaTetap, double hargaJual, double biayaVariabelPerUnit) {
        double kontribusiMargin = hargaJual - biayaVariabelPerUnit;
        if (kontribusiMargin <= 0) {
            throw new HargaTidakValidException(
                "Harga jual (" + hargaJual + ") harus lebih besar dari biaya variabel per unit (" + biayaVariabelPerUnit + ") agar mencapai BEP."
            );
        }
        return (int) Math.ceil(totalBiayaTetap / kontribusiMargin);
    }

    /**
     * Menghitung BEP Rupiah = BEP Unit * Harga Jual
     */
    public double hitungBEPRupiah(int bepUnit, double hargaJual) {
        return bepUnit * hargaJual;
    }

    /**
     * Menghitung Target Penjualan Minimal untuk mencapai laba target tertentu.
     */
    public int hitungTargetPenjualanMin(double totalBiayaTetap, double targetLaba, double hargaJual, double biayaVariabelPerUnit) {
        double kontribusiMargin = hargaJual - biayaVariabelPerUnit;
        if (kontribusiMargin <= 0) {
            throw new HargaTidakValidException("Harga jual tidak menutup biaya variabel per unit.");
        }
        return (int) Math.ceil((totalBiayaTetap + Math.max(0, targetLaba)) / kontribusiMargin);
    }

    /**
     * Menjalankan analisis lengkap HPP, Harga, Margin, BEP, dan Q_min.
     */
    public HasilAnalisis analisisLengkap(List<Biaya> daftarBiaya, int volume, StrategiHarga strategi, double persen, double targetLaba) {
        double hpp = hitungService.hitungHPP(daftarBiaya, volume);
        double hargaJual = hitungService.hitungHargaJual(hpp, strategi, persen);
        double margin = hitungMarginPersen(hpp, hargaJual);

        double totalTetap = hitungService.hitungTotalBiayaTetap(daftarBiaya, volume);
        double varPerUnit = hitungService.hitungBiayaVariabelPerUnit(daftarBiaya);

        int bepUnit = hitungBEPUnit(totalTetap, hargaJual, varPerUnit);
        double bepRupiah = hitungBEPRupiah(bepUnit, hargaJual);
        int qMin = hitungTargetPenjualanMin(totalTetap, targetLaba, hargaJual, varPerUnit);

        return new HasilAnalisis(hpp, hargaJual, margin, bepUnit, bepRupiah, qMin);
    }

    /**
     * Simulasi What-If: Jika seluruh biaya naik 15% (atau persentase tertentu).
     */
    public HasilAnalisis simulasiKenaikanBiaya(List<Biaya> daftarBiaya, int volume, StrategiHarga strategi, double persenStrategi, double targetLaba, double persenKenaikanBiaya) {
        if (daftarBiaya == null || daftarBiaya.isEmpty()) {
            throw new InputTidakValidException("Daftar biaya kosong untuk disimulasikan.");
        }
        double faktor = 1.0 + (persenKenaikanBiaya / 100.0);
        List<Biaya> biayaNaik = new ArrayList<>();

        for (Biaya b : daftarBiaya) {
            if (b instanceof BiayaTetap) {
                biayaNaik.add(new BiayaTetap(b.getNama(), b.getNominal() * faktor));
            } else if (b instanceof BiayaVariabel) {
                biayaNaik.add(new BiayaVariabel(b.getNama(), b.getNominal() * faktor));
            }
        }
        return analisisLengkap(biayaNaik, volume, strategi, persenStrategi, targetLaba);
    }

    /**
     * Menyimpan hasil simulasi ke database (mendukung transaksi atomik jika ada pencatatan biaya).
     */
    public int simpanHasilSimulasi(int produkId, int volume, List<Biaya> daftarBiaya,
                                   String namaStrategi, double parameterPersen,
                                   HasilAnalisis hasil, PencatatanBiaya biayaTerkait, int userId) throws SQLException {
        double varUnit = hitungService.hitungBiayaVariabelPerUnit(daftarBiaya);
        double totalTetap = hitungService.hitungTotalBiayaTetap(daftarBiaya, volume);

        SimulasiHarga sim = new SimulasiHarga();
        sim.setTanggal(LocalDateTime.now());
        sim.setProdukId(produkId);
        sim.setVolume(volume);
        sim.setBiayaVariabelPerUnit(toBD(varUnit));
        sim.setBiayaTetap(toBD(totalTetap));
        sim.setHpp(toBD(hasil.getHpp()));
        sim.setStrategi(namaStrategi);
        sim.setParameterPersen(toBD(parameterPersen));
        sim.setHargaJual(toBD(hasil.getHarga()));
        sim.setMarginPersen(toBD(hasil.getMargin()));
        sim.setBepUnit(hasil.getBepUnit());
        sim.setBepRupiah(toBD(hasil.getBepRupiah()));
        sim.setTargetPenjualanMin(hasil.getqMin());
        sim.setUserId(userId);

        if (biayaTerkait != null) {
            return simulasiDAO.simpanDenganPencatatan(sim, biayaTerkait, biayaDAO);
        } else {
            return simulasiDAO.simpan(sim);
        }
    }

    private BigDecimal toBD(double val) {
        return BigDecimal.valueOf(val).setScale(2, RoundingMode.HALF_UP);
    }
}