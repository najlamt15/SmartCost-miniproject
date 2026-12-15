package com.smartcost.model;

public class BiayaVariabel extends Biaya {
    /** nominalPerUnit = biaya untuk satu unit produk. */
    public BiayaVariabel(String nama, double nominalPerUnit) { super(nama, nominalPerUnit); }

    @Override
    public double hitungTotal(int volume) { return getNominal() * volume; }

    @Override
    public String jenis() { return "Variabel"; }
}
