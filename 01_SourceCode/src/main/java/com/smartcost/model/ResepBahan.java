/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smartcost.model;

public class ResepBahan {
    private int id;
    private Produk produk;
    private BahanBaku bahan;
    private double jumlahPerUnit;

    public ResepBahan() {
    }

    public ResepBahan(Produk produk, BahanBaku bahan, double jumlahPerUnit) {
        this.produk = produk;
        this.bahan = bahan;
        this.jumlahPerUnit = jumlahPerUnit;
    }

    public ResepBahan(int id, Produk produk, BahanBaku bahan, double jumlahPerUnit) {
        this.id = id;
        this.produk = produk;
        this.bahan = bahan;
        this.jumlahPerUnit = jumlahPerUnit;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Produk getProduk() {
        return produk;
    }

    public void setProduk(Produk produk) {
        this.produk = produk;
    }

    public BahanBaku getBahan() {
        return bahan;
    }

    public void setBahan(BahanBaku bahan) {
        this.bahan = bahan;
    }

    public double getJumlahPerUnit() {
        return jumlahPerUnit;
    }

    public void setJumlahPerUnit(double jumlahPerUnit) {
        this.jumlahPerUnit = jumlahPerUnit;
    }
}

