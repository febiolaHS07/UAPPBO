/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.sistemabsensimurid.model;

/**
 *
 * @author Febiola
 */
public class RekapAbsensi {
    private int jumlahAbsensi;

    public RekapAbsensi() {
        jumlahAbsensi = 0;
    }

    public void tambahRekap() {
        jumlahAbsensi++;
    }
    
    public int getJumlahAbsensi() {
    return jumlahAbsensi;
}

public void setJumlahAbsensi(int jumlahAbsensi) {
    this.jumlahAbsensi = jumlahAbsensi;
}

    public void tampilkanInfo() {
        System.out.println("Rekap Absensi Sekolah");
        System.out.println("Jumlah transaksi: " + jumlahAbsensi);
    }
}