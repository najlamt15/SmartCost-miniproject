package com.smartcost.model;

public class BiayaTetap extends Biaya {
    public BiayaTetap(String nama, double nominal) { super(nama, nominal); }

    @Override
    public double hitungTotal(int volume) { return getNominal(); } // tidak ikut volume

    @Override
    public String jenis() { return "Tetap"; }
}
