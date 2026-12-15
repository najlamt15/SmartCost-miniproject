/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smartcost.model;

public class HasilAnalisis {
    private double hpp;
    private double harga;
    private double margin;
    private int bepUnit;
    private double bepRupiah;
    private int qMin;

    public HasilAnalisis() {
    }

    public HasilAnalisis(double hpp, double harga, double margin, int bepUnit, double bepRupiah, int qMin) {
        this.hpp = hpp;
        this.harga = harga;
        this.margin = margin;
        this.bepUnit = bepUnit;
        this.bepRupiah = bepRupiah;
        this.qMin = qMin;
    }

    public double getHpp() {
        return hpp;
    }

    public void setHpp(double hpp) {
        this.hpp = hpp;
    }

    public double getHarga() {
        return harga;
    }

    public void setHarga(double harga) {
        this.harga = harga;
    }

    public double getMargin() {
        return margin;
    }

    public void setMargin(double margin) {
        this.margin = margin;
    }

    public int getBepUnit() {
        return bepUnit;
    }

    public void setBepUnit(int bepUnit) {
        this.bepUnit = bepUnit;
    }

    public double getBepRupiah() {
        return bepRupiah;
    }

    public void setBepRupiah(double bepRupiah) {
        this.bepRupiah = bepRupiah;
    }

    public int getqMin() {
        return qMin;
    }

    public void setqMin(int qMin) {
        this.qMin = qMin;
    }
}

