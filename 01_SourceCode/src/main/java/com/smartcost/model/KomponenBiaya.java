/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smartcost.model;

public class KomponenBiaya {
    private int id;
    private String nama;
    private String jenis; // 'TETAP' atau 'VARIABEL'
    private String keterangan;

    public KomponenBiaya() {
    }

    public KomponenBiaya(int id, String nama, String jenis, String keterangan) {
        this.id = id;
        this.nama = nama;
        this.jenis = jenis;
        this.keterangan = keterangan;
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

    public String getJenis() {
        return jenis;
    }

    public void setJenis(String jenis) {
        this.jenis = jenis;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }

    @Override
    public String toString() {
        return nama + " (" + jenis + ")";
    }
}

