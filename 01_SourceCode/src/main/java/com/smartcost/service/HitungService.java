/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smartcost.service;

/**
 *
 * @author asus
 */


import com.smartcost.exception.HargaTidakValidException;
import com.smartcost.exception.InputTidakValidException;
import com.smartcost.model.Biaya;
import com.smartcost.model.BiayaTetap;
import com.smartcost.model.BiayaVariabel;
import com.smartcost.strategi.StrategiHarga;
import java.util.List;

public class HitungService {

    /**
     * Menghitung total seluruh biaya secara polimorfik untuk volume tertentu.
     */
    public double hitungTotalBiaya(List<Biaya> daftarBiaya, int volume) {
        if (volume <= 0) {
            throw new InputTidakValidException("Volume produksi harus lebih dari 0.");
        }
        double total = 0.0;
        if (daftarBiaya != null) {
            for (Biaya b : daftarBiaya) {
                total += b.hitungTotal(volume);
            }
        }
        return total;
    }

    /**
     * Memisahkan dan menjumlahkan total Biaya Tetap saja.
     */
    public double hitungTotalBiayaTetap(List<Biaya> daftarBiaya, int volume) {
        double totalTetap = 0.0;
        if (daftarBiaya != null) {
            for (Biaya b : daftarBiaya) {
                if (b instanceof BiayaTetap) {
                    totalTetap += b.hitungTotal(volume);
                }
            }
        }
        return totalTetap;
    }

    /**
     * Menghitung Biaya Variabel per unit.
     */
    public double hitungBiayaVariabelPerUnit(List<Biaya> daftarBiaya) {
        double totalVarUnit = 0.0;
        if (daftarBiaya != null) {
            for (Biaya b : daftarBiaya) {
                if (b instanceof BiayaVariabel) {
                    totalVarUnit += b.getNominal();
                }
            }
        }
        return totalVarUnit;
    }

    /**
     * Menghitung HPP per unit = Total Biaya / Volume.
     */
    public double hitungHPP(List<Biaya> daftarBiaya, int volume) {
        double totalBiaya = hitungTotalBiaya(daftarBiaya, volume);
        return totalBiaya / volume;
    }

    /**
     * Menghitung Harga Jual menggunakan strategi yang dipilih (Polymorphism StrategiHarga).
     */
    public double hitungHargaJual(double hpp, StrategiHarga strategi, double persen) {
        if (hpp <= 0) {
            throw new HargaTidakValidException("HPP harus lebih dari 0.");
        }
        if (strategi == null) {
            throw new InputTidakValidException("Strategi penetapan harga belum dipilih.");
        }
        return strategi.hitungHarga(hpp, persen);
    }
}
