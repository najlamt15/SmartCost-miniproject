package com.smartcost.strategi;

import com.smartcost.exception.HargaTidakValidException;

public class TargetMarginStrategi implements StrategiHarga {
    @Override
    public double hitungHarga(double hpp, double persen) {
        if (persen >= 100) {
            throw new HargaTidakValidException("Target margin harus kurang dari 100%");
        }
        return hpp / (1 - persen / 100.0);
    }
    @Override
    public String nama() { return "Target Margin"; }
}
