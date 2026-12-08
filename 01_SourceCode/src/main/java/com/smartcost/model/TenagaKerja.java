/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smartcost.model;

import java.math.BigDecimal;

public class TenagaKerja {
    private int id;
    private String nama;
    private String posisi;
    private String jenis; // 'LANGSUNG' atau 'TIDAK_LANGSUNG'
    private BigDecimal upahPerBulan;

    public TenagaKerja() {
    }

    public TenagaKerja(int id, String nama, String posisi, String jenis, BigDecimal upahPerBulan) {
        this.id = id;
        this.nama = nama;
        this.posisi = posisi;
        this.jenis = jenis;
        this.upahPerBulan = upahPerBulan;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getPosisi() {
        return posisi;
    }

    public void setPosisi(String posisi) {
        this.posisi = posisi;
    }

    public String getJenis() {
        return jenis;
    }

    public void setJenis(String jenis) {
        this.jenis = jenis;
    }

    public BigDecimal getUpahPerBulan() {
        return upahPerBulan;
    }

    public void setUpahPerBulan(BigDecimal upahPerBulan) {
        this.upahPerBulan = upahPerBulan;
    }

    @Override
    public String toString() {
        return nama + " - " + posisi;
    }
}

