/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smartcost.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class PencatatanBiaya {
    private int id;
    private LocalDate tanggal;
    private String periode; // Format YYYY-MM
    private int produkId;
    private int komponenId;
    private Integer tenagaKerjaId; // Nullable di database
    private BigDecimal nominal;
    private int userId;

    public PencatatanBiaya() {
    }

    public PencatatanBiaya(int id, LocalDate tanggal, String periode, int produkId,
                           int komponenId, Integer tenagaKerjaId, BigDecimal nominal, int userId) {
        this.id = id;
        this.tanggal = tanggal;
        this.periode = periode;
        this.produkId = produkId;
        this.komponenId = komponenId;
        this.tenagaKerjaId = tenagaKerjaId;
        this.nominal = nominal;
        this.userId = userId;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDate tanggal) {
        this.tanggal = tanggal;
    }

    public String getPeriode() {
        return periode;
    }

    public void setPeriode(String periode) {
        this.periode = periode;
    }

    public int getProdukId() {
        return produkId;
    }

    public void setProdukId(int produkId) {
        this.produkId = produkId;
    }

    public int getKomponenId() {
        return komponenId;
    }

    public void setKomponenId(int komponenId) {
        this.komponenId = komponenId;
    }

    public Integer getTenagaKerjaId() {
        return tenagaKerjaId;
    }

    public void setTenagaKerjaId(Integer tenagaKerjaId) {
        this.tenagaKerjaId = tenagaKerjaId;
    }

    public BigDecimal getNominal() {
        return nominal;
    }

    public void setNominal(BigDecimal nominal) {
        this.nominal = nominal;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }
}

