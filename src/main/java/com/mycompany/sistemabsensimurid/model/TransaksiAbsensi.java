package com.mycompany.sistemabsensimurid.model;

import com.mycompany.sistemabsensimurid.model.Guru;
import com.mycompany.sistemabsensimurid.model.Siswa;
import java.io.FileWriter;
import java.io.IOException;

public class TransaksiAbsensi {

    public static void prosesAbsensi(
            Guru guru, Siswa siswa, String status)
            throws DataTidakValidException {

        if (guru == null || siswa == null || status == null) {
            throw new DataTidakValidException(
                    "Data transaksi belum lengkap.");
        }

        int jumlahBaru = siswa.getJumlahHadir();

        if (status.equalsIgnoreCase("Hadir")) {

            if (jumlahBaru >= Siswa.TOTAL_PERTEMUAN) {
                throw new DataTidakValidException(
                        "Jumlah hadir sudah mencapai 16.");
            }

            jumlahBaru++;

        } else if (!status.equalsIgnoreCase("Izin")
                && !status.equalsIgnoreCase("Sakit")
                && !status.equalsIgnoreCase("Alpa")) {

            throw new DataTidakValidException(
                    "Status absensi tidak valid.");
        }

        try (FileWriter penulis =
                new FileWriter(SistemAbsensi.FILE_LOG, true)) {

            penulis.write(
                    "Guru: " + guru.getNama()
                    + " | Siswa: " + siswa.getNama()
                    + " | NPM: " + siswa.getNim()
                    + " | Status: " + status
                    + System.lineSeparator());

        } catch (IOException e) {

            throw new DataTidakValidException(
                    "Gagal menulis log: " + e.getMessage());
        }

        siswa.setJumlahHadir(jumlahBaru);

        System.out.println("Absensi berhasil diproses.");
    }
}