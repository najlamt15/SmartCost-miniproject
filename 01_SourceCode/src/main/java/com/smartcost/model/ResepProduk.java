/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smartcost.model;

import java.math.BigDecimal;

public class ResepProduk {
    private int id;
    private int produkId;
    private int bahanId;
    private BigDecimal jumlahPerUnit;

    public ResepProduk() {
    }

    public ResepProduk(int id, int produkId, int bahanId, BigDecimal jumlahPerUnit) {
        this.id = id;
        this.produkId = produkId;
        this.bahanId = bahanId;
        this.jumlahPerUnit = jumlahPerUnit;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getProdukId() {
        return produkId;
    }

    public void setProdukId(int produkId) {
        this.produkId = produkId;
    }

    public int getBahanId() {
        return bahanId;
    }

    public void setBahanId(int bahanId) {
        this.bahanId = bahanId;
    }

    public BigDecimal getJumlahPerUnit() {
        return jumlahPerUnit;
    }

    public void setJumlahPerUnit(BigDecimal jumlahPerUnit) {
        this.jumlahPerUnit = jumlahPerUnit;
    }
}

