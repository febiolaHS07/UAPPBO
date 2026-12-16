/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.sistemabsensimurid.model;
import java.io.Serializable;
import java.time.LocalDate;
/**
 *
 * @author HYPE AMD
 */
public abstract class Siswa implements Serializable {

    private static final long serialVersionUID = 1L;

    private String nama;
    private long nim;
    private int jumlahHadir;
    private LocalDate tanggalDaftar;
private String catatan;

    public static final int TOTAL_PERTEMUAN = 16;
    public static int totalSiswaBerhasilDibuat = 0;

    public Siswa(String nama, long nim, int jumlahHadir) {
        this.nama = nama;
        this.nim = nim;
        setJumlahHadir(jumlahHadir);
        totalSiswaBerhasilDibuat++;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public long getNim() {
        return nim;
    }

    public void setNim(long nim) {
        this.nim = nim;
    }

    public int getJumlahHadir() {
        return jumlahHadir;
    }

    public void setJumlahHadir(int jumlahHadir) {
        if (jumlahHadir < 0) {
            this.jumlahHadir = 0;
        } else if (jumlahHadir > TOTAL_PERTEMUAN) {
            this.jumlahHadir = TOTAL_PERTEMUAN;
        } else {
            this.jumlahHadir = jumlahHadir;
        }
    }

    public double getPersentaseKehadiran() {
        return ((double) jumlahHadir / TOTAL_PERTEMUAN) * 100;
    }
    
    public LocalDate getTanggalDaftar() {
    return tanggalDaftar;
}

public void setTanggalDaftar(LocalDate tanggalDaftar) {
    this.tanggalDaftar = tanggalDaftar;
}

public String getCatatan() {
    return catatan == null ? "-" : catatan;
}

public void setCatatan(String catatan) {
    this.catatan = catatan;
}

public String getDetailTeks() {
    return getInfoTeks()
            + "\nTanggal daftar: "
            + (tanggalDaftar == null ? "-" : tanggalDaftar)
            + "\nCatatan: " + getCatatan();
}

    // Method untuk menampilkan data ke GUI
    public String getInfoTeks() {
        return String.format(
                "[%s] NPM: %d | Nama: %s | Hadir: %d/%d (%.1f%%)",
                getClass().getSimpleName(),
                nim,
                nama,
                jumlahHadir,
                TOTAL_PERTEMUAN,
                getPersentaseKehadiran()
        );
    }

    public void tampilkanInfo() {
        System.out.printf(
                "NPM: %d | Nama: %s | Kehadiran: %d/%d (%.1f%%)",
                nim, nama, jumlahHadir,
                TOTAL_PERTEMUAN, getPersentaseKehadiran());
    }

    public abstract void statusAbsensi();
}