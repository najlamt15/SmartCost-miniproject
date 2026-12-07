package com.smartcost.strategi;

public class MarkupStrategi implements StrategiHarga {
    @Override
    public double hitungHarga(double hpp, double persen) { return hpp * (1 + persen / 100.0); }
    @Override
    public String nama() { return "Markup"; }
}
