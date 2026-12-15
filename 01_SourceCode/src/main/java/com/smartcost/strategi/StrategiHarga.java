package com.smartcost.strategi;

/** Interface untuk dua alternatif penetapan harga jual. */
public interface StrategiHarga {
    /** @param persen 20 berarti markup 20% atau target margin 20%, tergantung implementasi */
    double hitungHarga(double hpp, double persen);
    String nama();
}
