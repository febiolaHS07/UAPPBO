package com.mycompany.sistemabsensimurid;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;

public class SistemAbsensi {
    private final String namaSekolah;
    private final RekapAbsensi rekapAbsensi;
    private final ArrayList<Siswa> daftarSiswa;
    private final HashMap<String, Guru> dataGuru;
    private final HashMap<Integer, Siswa> mapSiswa;

    public SistemAbsensi(String namaSekolah) {
        this.namaSekolah = namaSekolah;
        // Composition: komponen dibuat oleh class induk.
        this.rekapAbsensi = new RekapAbsensi();
        this.daftarSiswa = new ArrayList<>();
        this.dataGuru = new HashMap<>();
        this.mapSiswa = new HashMap<>();
    }

    public void bukaSistem() {
        System.out.println("=== SISTEM ABSENSI AKADEMIK ===");
        System.out.println("Sekolah: " + namaSekolah);
        System.out.println("Komponen internal (Composition):");
        rekapAbsensi.tampilkanInfo();
    }

    // Aggregation: objek dibuat di luar, lalu diterima melalui method.
    public void tambahSiswa(Siswa siswa) throws DataTidakValidException {
        if (mapSiswa.containsKey(siswa.getNim())) {
            throw new DataTidakValidException("NIM sudah terdaftar: " + siswa.getNim());
        }
        daftarSiswa.add(siswa);
        mapSiswa.put(siswa.getNim(), siswa);
        System.out.println("Siswa berhasil ditambahkan: " + siswa.getNama());
    }

    public void tambahGuru(Guru guru) throws DataTidakValidException {
        if (guru.getIdGuru().trim().isEmpty() || guru.getNama().trim().isEmpty()) {
            throw new DataTidakValidException("ID dan nama guru tidak boleh kosong.");
        }
        if (dataGuru.containsKey(guru.getIdGuru())) {
            throw new DataTidakValidException("ID guru sudah terdaftar.");
        }
        dataGuru.put(guru.getIdGuru(), guru);
        System.out.println("Guru berhasil ditambahkan: " + guru.getNama());
    }

    public void lihatSemuaSiswa() {
        System.out.println("\n=== DAFTAR SISWA (ArrayList / Aggregation) ===");
        for (int i = 0; i < daftarSiswa.size(); i++) {
            System.out.print((i + 1) + ". ");
            tampilkanSiswa(daftarSiswa.get(i));
        }
        System.out.println("Total siswa: " + daftarSiswa.size());
    }

    public void lihatSemuaGuru() {
        System.out.println("\n=== DAFTAR GURU (HashMap / Aggregation) ===");
        for (Guru guru : dataGuru.values()) {
            System.out.println(guru.getIdGuru() + " - " + guru.getNama());
        }
        System.out.println("Total guru: " + dataGuru.size());
    }

    // Method overloading dari Modul 9.
    public Siswa cariSiswa(String nama) throws DataTidakDitemukanException {
        for (Siswa siswa : daftarSiswa) {
            if (siswa.getNama().equalsIgnoreCase(nama)) return siswa;
        }
        throw new DataTidakDitemukanException("Nama siswa tidak ditemukan: " + nama);
    }

    public Siswa cariSiswa(int nim) throws DataTidakDitemukanException {
        for (Siswa siswa : daftarSiswa) {
            if (siswa.getNim() == nim) return siswa;
        }
        throw new DataTidakDitemukanException("NIM tidak ditemukan: " + nim);
    }

    public Siswa cariDiMap(int nim) throws DataTidakDitemukanException {
        Siswa siswa = mapSiswa.get(nim);
        if (siswa == null) throw new DataTidakDitemukanException("NIM tidak ditemukan: " + nim);
        return siswa;
    }

    public void tampilkanSemuaMap() {
        System.out.println("\n=== DATA SISWA (HashMap / NIM) ===");
        for (Integer nim : mapSiswa.keySet()) {
            System.out.print("Key " + nim + " -> ");
            tampilkanSiswa(mapSiswa.get(nim));
        }
        System.out.println("Total data HashMap: " + mapSiswa.size());
    }

    public Guru cariGuru(String id) throws DataTidakDitemukanException {
        Guru guru = dataGuru.get(id);
        if (guru == null) throw new DataTidakDitemukanException("ID guru tidak ditemukan: " + id);
        return guru;
    }

    public void tampilkanRekap() {
        rekapAbsensi.tampilkanInfo();
    }

    public void catatAbsensi() {
        rekapAbsensi.tambahRekap();
    }

    public static void tampilkanSiswa(Siswa siswa) {
        siswa.tampilkanInfo();
        prosesAbsensi(siswa);
    }

    public static void prosesAbsensi(Siswa siswa) {
        siswa.statusAbsensi();

        if (siswa instanceof Pelaporan) {
            Pelaporan laporan = (Pelaporan) siswa;
            laporan.cetakLaporan();
        }

        if (siswa instanceof Peringatan) {
            Peringatan peringatan = (Peringatan) siswa;
            peringatan.kirimPeringatan();
        }
    }

    public static Siswa bacaDataSiswa(Scanner scanner) throws DataTidakValidException {
        System.out.println("\n--- Pilih Jenis Siswa ---");
        System.out.println("1. Siswa Reguler");
        System.out.println("2. Siswa Beasiswa");
        System.out.println("3. Siswa Internasional");
        System.out.print("Pilihan (1-3): ");
        int jenis = scanner.nextInt();
        scanner.nextLine();

        if (jenis < 1 || jenis > 3) {
            throw new DataTidakValidException("Pilihan jenis siswa harus 1 - 3!");
        }

        System.out.print("Masukkan Nama Siswa  : ");
        String nama = scanner.nextLine();
        if (nama.trim().isEmpty()) {
            throw new DataTidakValidException("Nama siswa tidak boleh kosong!");
        }

        System.out.print("Masukkan NIM         : ");
        int nim = scanner.nextInt();
        scanner.nextLine();
        if (nim <= 0) {
            throw new DataTidakValidException("NIM harus berupa angka positif!");
        }

        System.out.print("Masukkan Jumlah Hadir (0-16) : ");
        int hadir = scanner.nextInt();
        scanner.nextLine();
        if (hadir < 0 || hadir > Siswa.TOTAL_PERTEMUAN) {
            throw new DataTidakValidException("Kehadiran harus 0 - 16!");
        }

        System.out.print("Masukkan Mata Kuliah : ");
        String mk = scanner.nextLine();
        if (mk.trim().isEmpty()) {
            throw new DataTidakValidException("Mata kuliah tidak boleh kosong!");
        }

        if (jenis == 1) {
            return new SiswaReguler(nama, nim, hadir, mk);
        } else if (jenis == 2) {
            return new SiswaBeasiswa(nama, nim, hadir, mk);
        } else {
            return new SiswaInternational(nama, nim, hadir, mk);
        }
    }

    // File ini juga dapat dijalankan melalui Shift+F6.
    public static void main(String[] args) {
        SistemAbsensiMurid.main(args);
    }
}
