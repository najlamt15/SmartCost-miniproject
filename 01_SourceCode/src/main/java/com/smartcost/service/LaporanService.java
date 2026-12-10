/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smartcost.service;

/**
 *
 * @author asus
 */


import com.smartcost.dao.BiayaDAO;
import com.smartcost.dao.ProdukDAO;
import com.smartcost.dao.SimulasiDAO;
import com.smartcost.model.PencatatanBiaya;
import com.smartcost.model.Produk;
import com.smartcost.model.SimulasiHarga;
import java.sql.SQLException;
import java.util.List;

public class LaporanService {
    private final SimulasiDAO simulasiDAO;
    private final BiayaDAO biayaDAO;
    private final ProdukDAO produkDAO;

    public LaporanService() {
        this.simulasiDAO = new SimulasiDAO();
        this.biayaDAO = new BiayaDAO();
        this.produkDAO = new ProdukDAO();
    }

    public List<SimulasiHarga> getSemuaRiwayatSimulasi() throws SQLException {
        return simulasiDAO.ambilRiwayat();
    }

    public List<SimulasiHarga> getRiwayatSimulasiByProduk(int produkId) throws SQLException {
        return simulasiDAO.ambilRiwayatByProduk(produkId);
    }

    public List<PencatatanBiaya> getSemuaPencatatanBiaya() throws SQLException {
        return biayaDAO.ambilSemua();
    }

    public List<PencatatanBiaya> getPencatatanByProdukDanPeriode(int produkId, String periode) throws SQLException {
        return biayaDAO.ambilByProdukDanPeriode(produkId, periode);
    }

    public List<Produk> getSemuaProduk() throws SQLException {
        return produkDAO.ambilSemua();
    }
}