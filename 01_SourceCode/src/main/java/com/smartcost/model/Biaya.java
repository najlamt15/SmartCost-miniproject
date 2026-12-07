package com.smartcost.model;

/** Superclass abstrak untuk semua jenis biaya. */
public abstract class Biaya {
    private String nama;
    private double nominal;

    protected Biaya(String nama, double nominal) {
        this.nama = nama;
        this.nominal = nominal;
    }

    public String getNama() { return nama; }
    public double getNominal() { return nominal; }

    /** Total biaya untuk volume tertentu; perilaku ditentukan subclass. */
    public abstract double hitungTotal(int volume);

    public String jenis() { return "Biaya"; }
}
