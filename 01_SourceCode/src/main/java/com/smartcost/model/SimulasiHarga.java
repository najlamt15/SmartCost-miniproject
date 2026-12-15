/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smartcost.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class SimulasiHarga {
    private int id;
    private LocalDateTime tanggal;
    private int produkId;
    private int volume;
    private BigDecimal biayaVariabelPerUnit;
    private BigDecimal biayaTetap;
    private BigDecimal hpp;
    private String strategi; // 'MARKUP' atau 'TARGET_MARGIN'
    private BigDecimal parameterPersen;
    private BigDecimal hargaJual;
    private BigDecimal marginPersen;
    private int bepUnit;
    private BigDecimal bepRupiah;
    private int targetPenjualanMin;
    private int userId;

    public SimulasiHarga() {
    }

    public SimulasiHarga(int id, LocalDateTime tanggal, int produkId, int volume,
                         BigDecimal biayaVariabelPerUnit, BigDecimal biayaTetap, BigDecimal hpp,
                         String strategi, BigDecimal parameterPersen, BigDecimal hargaJual,
                         BigDecimal marginPersen, int bepUnit, BigDecimal bepRupiah,
                         int targetPenjualanMin, int userId) {
        this.id = id;
        this.tanggal = tanggal;
        this.produkId = produkId;
        this.volume = volume;
        this.biayaVariabelPerUnit = biayaVariabelPerUnit;
        this.biayaTetap = biayaTetap;
        this.hpp = hpp;
        this.strategi = strategi;
        this.parameterPersen = parameterPersen;
        this.hargaJual = hargaJual;
        this.marginPersen = marginPersen;
        this.bepUnit = bepUnit;
        this.bepRupiah = bepRupiah;
        this.targetPenjualanMin = targetPenjualanMin;
        this.userId = userId;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public LocalDateTime getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDateTime tanggal) {
        this.tanggal = tanggal;
    }

    public int getProdukId() {
        return produkId;
    }

    public void setProdukId(int produkId) {
        this.produkId = produkId;
    }

    public int getVolume() {
        return volume;
    }

    public void setVolume(int volume) {
        this.volume = volume;
    }

    public BigDecimal getBiayaVariabelPerUnit() {
        return biayaVariabelPerUnit;
    }

    public void setBiayaVariabelPerUnit(BigDecimal biayaVariabelPerUnit) {
        this.biayaVariabelPerUnit = biayaVariabelPerUnit;
    }

    public BigDecimal getBiayaTetap() {
        return biayaTetap;
    }

    public void setBiayaTetap(BigDecimal biayaTetap) {
        this.biayaTetap = biayaTetap;
    }

    public BigDecimal getHpp() {
        return hpp;
    }

    public void setHpp(BigDecimal hpp) {
        this.hpp = hpp;
    }

    public String getStrategi() {
        return strategi;
    }

    public void setStrategi(String strategi) {
        this.strategi = strategi;
    }

    public BigDecimal getParameterPersen() {
        return parameterPersen;
    }

    public void setParameterPersen(BigDecimal parameterPersen) {
        this.parameterPersen = parameterPersen;
    }

    public BigDecimal getHargaJual() {
        return hargaJual;
    }

    public void setHargaJual(BigDecimal hargaJual) {
        this.hargaJual = hargaJual;
    }

    public BigDecimal getMarginPersen() {
        return marginPersen;
    }

    public void setMarginPersen(BigDecimal marginPersen) {
        this.marginPersen = marginPersen;
    }

    public int getBepUnit() {
        return bepUnit;
    }

    public void setBepUnit(int bepUnit) {
        this.bepUnit = bepUnit;
    }

    public BigDecimal getBepRupiah() {
        return bepRupiah;
    }

    public void setBepRupiah(BigDecimal bepRupiah) {
        this.bepRupiah = bepRupiah;
    }

    public int getTargetPenjualanMin() {
        return targetPenjualanMin;
    }

    public void setTargetPenjualanMin(int targetPenjualanMin) {
        this.targetPenjualanMin = targetPenjualanMin;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }
}

