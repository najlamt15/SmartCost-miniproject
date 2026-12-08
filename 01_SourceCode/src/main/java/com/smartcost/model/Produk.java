/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smartcost.model;

public class Produk {
    private int id;
    private String kode;
    private String nama;
    private String satuan;
    private int volumeBulanan;

    public Produk() {
    }

    public Produk(int id, String kode, String nama, String satuan, int volumeBulanan) {
        this.id = id;
        this.kode = kode;
        this.nama = nama;
        this.satuan = satuan;
        this.volumeBulanan = volumeBulanan;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getKode() {
        return kode;
    }

    public void setKode(String kode) {
        this.kode = kode;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getSatuan() {
        return satuan;
    }

    public void setSatuan(String satuan) {
        this.satuan = satuan;
    }

    public int getVolumeBulanan() {
        return volumeBulanan;
    }

    public void setVolumeBulanan(int volumeBulanan) {
        this.volumeBulanan = volumeBulanan;
    }

    @Override
    public String toString() {
        return kode + " - " + nama;
    }
}

