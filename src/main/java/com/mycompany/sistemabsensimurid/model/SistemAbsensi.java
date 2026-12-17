package com.mycompany.sistemabsensimurid.model;
import com.mycompany.sistemabsensimurid.SistemAbsensiMurid;
import com.mycompany.sistemabsensimurid.model.Guru;
import com.mycompany.sistemabsensimurid.model.SiswaInternational;
import com.mycompany.sistemabsensimurid.model.SiswaBeasiswa;
import com.mycompany.sistemabsensimurid.model.SiswaReguler;
import com.mycompany.sistemabsensimurid.model.Siswa;
import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;
import java.util.List;
import java.util.Collections;
import java.time.LocalDate;

public class SistemAbsensi {
    public static final String FILE_DATA = "data_absensi.dat";
    public static final String FILE_LOG = "log_transaksi.txt";
    private final String lokasiFileData;
    private final String namaSekolah;
    private final RekapAbsensi rekapAbsensi;
    private final ArrayList<Siswa> daftarSiswa;
    private final HashMap<String, Guru> dataGuru;
    private final HashMap<Long, Siswa> mapSiswa;
    

    public SistemAbsensi(String namaSekolah) {
    this(namaSekolah, FILE_DATA);
}
    public SistemAbsensi(String namaSekolah, String lokasiFileData) {

    this.namaSekolah = namaSekolah;
    this.lokasiFileData = lokasiFileData;

    this.rekapAbsensi = new RekapAbsensi();
    this.daftarSiswa = new ArrayList<>();
    this.dataGuru = new HashMap<>();
    this.mapSiswa = new HashMap<>();
}
    public boolean adaFileData() {
    return new File(lokasiFileData).exists();
}
    
    public boolean simpanDataKeFile() {

    try (FileOutputStream file =
            new FileOutputStream(lokasiFileData);

         ObjectOutputStream output =
            new ObjectOutputStream(file)) {

        output.writeObject(daftarSiswa);
        output.writeObject(dataGuru);
        output.writeInt(rekapAbsensi.getJumlahAbsensi());

    } catch (IOException e) {
        System.out.println("Gagal menyimpan data: " + e.getMessage());
        return false;
    }

    System.out.println("Data berhasil disimpan ke data_absensi.dat");
    return true;
}
    
    @SuppressWarnings("unchecked")
public boolean muatDataDariFile() {

    File file = new File(lokasiFileData);

    if (!file.exists()) {
        System.out.println("File data belum tersedia.");
        return false;
    }

    try (FileInputStream fileMasuk = new FileInputStream(file);

         ObjectInputStream input =
                 new ObjectInputStream(fileMasuk)) {

        ArrayList<Siswa> siswaSimpan =
                (ArrayList<Siswa>) input.readObject();

        HashMap<String, Guru> guruSimpan =
                (HashMap<String, Guru>) input.readObject();

        int jumlahTransaksi = input.readInt();

        HashMap<Long, Siswa> indeksSiswa = new HashMap<>();

        for (Siswa siswa : siswaSimpan) {
            indeksSiswa.put(siswa.getNim(), siswa);
        }

        daftarSiswa.clear();
        daftarSiswa.addAll(siswaSimpan);

        dataGuru.clear();
        dataGuru.putAll(guruSimpan);

        mapSiswa.clear();
        mapSiswa.putAll(indeksSiswa);

        rekapAbsensi.setJumlahAbsensi(jumlahTransaksi);

        Siswa.totalSiswaBerhasilDibuat = daftarSiswa.size();

        System.out.println("Data berhasil dimuat dari data_absensi.dat");
        System.out.println("Total siswa: " + daftarSiswa.size());
        System.out.println("Total guru: " + dataGuru.size());

        return true;

    } catch (IOException | ClassNotFoundException | ClassCastException e) {

        System.out.println("Gagal memuat data: " + e.getMessage());

        return false;
    }
}

public void bacaLogTransaksi() {

    System.out.println("\n=== RIWAYAT TRANSAKSI ABSENSI ===");

    File fileLog = new File(FILE_LOG);

    if (!fileLog.exists()) {
        System.out.println("Belum ada riwayat transaksi.");
        return;
    }

    try (Scanner pembaca = new Scanner(fileLog)) {

        while (pembaca.hasNextLine()) {
            System.out.println(pembaca.nextLine());
        }

    } catch (FileNotFoundException e) {

        System.out.println("Gagal membaca log: " + e.getMessage());

    }
}
public String getNamaSekolah() {
    return namaSekolah;
}

public int getJumlahSiswa() {
    return daftarSiswa.size();
}

public int getJumlahGuru() {
    return dataGuru.size();
}

public int getJumlahTransaksi() {
    return rekapAbsensi.getJumlahAbsensi();
}

public void hapusSiswa(long npm)
        throws DataTidakDitemukanException {

    Siswa siswa = cariSiswa(npm);

    daftarSiswa.remove(siswa);
    mapSiswa.remove(npm);
}
public boolean isNpmTerdaftar(long npm) {
    return mapSiswa.containsKey(npm);
}

/**
 * Mendaftarkan siswa berdasarkan data masukan pengguna.
 *
 * @param jenis jenis siswa
 * @param nama nama lengkap siswa
 * @param npm nomor pokok mahasiswa
 * @param hadir jumlah kehadiran
 * @param mataKuliah mata kuliah siswa
 * @param tanggal tanggal pendaftaran
 * @param catatan catatan tambahan
 * @return objek siswa yang berhasil didaftarkan
 * @throws DataTidakValidException jika data tidak valid
 */
public Siswa daftarkanSiswa(
        String jenis, String nama, long npm,
        int hadir, String mataKuliah,
        LocalDate tanggal, String catatan)
        throws DataTidakValidException {

    if (nama == null || nama.trim().length() < 3) {
        throw new DataTidakValidException(
                "Nama minimal 3 karakter.");
    }

    if (!String.valueOf(npm).matches("[1-9][0-9]{9}")) {
        throw new DataTidakValidException(
                "NPM harus 10 digit angka.");
    }

    if (isNpmTerdaftar(npm)) {
        throw new DataTidakValidException(
                "NPM sudah terdaftar.");
    }

    if (hadir < 0 || hadir > Siswa.TOTAL_PERTEMUAN) {
        throw new DataTidakValidException(
                "Jumlah hadir harus antara 0-16.");
    }

    if (mataKuliah == null || mataKuliah.isBlank()) {
        throw new DataTidakValidException(
                "Mata kuliah wajib diisi.");
    }

    if (tanggal == null || tanggal.isAfter(LocalDate.now())) {
        throw new DataTidakValidException(
                "Tanggal daftar tidak valid.");
    }

    if (jenis == null) {
        throw new DataTidakValidException(
                "Jenis siswa wajib dipilih.");
    }

    Siswa siswa;

    switch (jenis) {
        case "Reguler":
            siswa = new SiswaReguler(
                    nama.trim(), npm, hadir, mataKuliah.trim());
            break;

        case "Beasiswa":
            siswa = new SiswaBeasiswa(
                    nama.trim(), npm, hadir, mataKuliah.trim());
            break;

        case "Internasional":
            siswa = new SiswaInternational(
                    nama.trim(), npm, hadir, mataKuliah.trim());
            break;

        default:
            throw new DataTidakValidException(
                    "Jenis siswa tidak valid.");
    }

    siswa.setTanggalDaftar(tanggal);
    siswa.setCatatan(catatan);

    tambahSiswa(siswa);

    return siswa;
}
public List<Siswa> getDaftarSiswaGUI() {
    return Collections.unmodifiableList(
            new ArrayList<>(daftarSiswa));
}

public String getSemuaSiswaTeks() {
    return cariSiswaLiveTeks("");
}

public String cariSiswaLiveTeks(String kataKunci) {

    StringBuilder hasil = new StringBuilder();
    String kunci = kataKunci.trim().toLowerCase();

    int nomor = 1;

    for (Siswa siswa : daftarSiswa) {

        if (siswa.getNama().toLowerCase().contains(kunci)
                || String.valueOf(siswa.getNim()).contains(kunci)) {

            hasil.append(nomor++)
                    .append(". ")
                    .append(siswa.getInfoTeks())
                    .append("\n");
        }
    }

    if (hasil.length() == 0) {
        return "Data siswa tidak ditemukan.";
    }

    return hasil.toString();
}

public String getSemuaGuruTeks() {

    StringBuilder hasil = new StringBuilder();

    for (Guru guru : dataGuru.values()) {

        hasil.append(guru.getIdGuru())
                .append(" - ")
                .append(guru.getNama())
                .append("\n");
    }

    if (hasil.length() == 0) {
        return "Belum ada data guru.";
    }

    return hasil.toString();
}

public String getLogTransaksiTeks() {

    File fileLog = new File("log_transaksi.txt");

    if (!fileLog.exists()) {
        return "Belum ada riwayat transaksi.";
    }

    StringBuilder hasil = new StringBuilder();

    try (Scanner pembaca = new Scanner(fileLog)) {

        while (pembaca.hasNextLine()) {
            hasil.append(pembaca.nextLine()).append("\n");
        }

    } catch (IOException e) {
        return "Gagal membaca log: " + e.getMessage();
    }

    return hasil.toString();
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

    public Siswa cariSiswa(long nim) throws DataTidakDitemukanException {
        for (Siswa siswa : daftarSiswa) {
            if (siswa.getNim() == nim) return siswa;
        }
        throw new DataTidakDitemukanException("NIM tidak ditemukan: " + nim);
    }

    public Siswa cariDiMap(long nim) throws DataTidakDitemukanException {
        Siswa siswa = mapSiswa.get(nim);
        if (siswa == null) throw new DataTidakDitemukanException("NIM tidak ditemukan: " + nim);
        return siswa;
    }

    public void tampilkanSemuaMap() {
        System.out.println("\n=== DATA SISWA (HashMap / NIM) ===");
        for (Long nim : mapSiswa.keySet()) {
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
        long nim = scanner.nextLong();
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
    public String prosesTransaksi(
        String kodeGuru, long npm, String status)
        throws DataTidakDitemukanException,
               DataTidakValidException {

    Guru guru = cariGuru(kodeGuru);
    Siswa siswa = cariSiswa(npm);

    TransaksiAbsensi.prosesAbsensi(
            guru, siswa, status);

    catatAbsensi();

    return "Guru: " + guru.getNama()
            + "\nSiswa: " + siswa.getNama()
            + "\nStatus: " + status
            + "\nJumlah hadir: "
            + siswa.getJumlahHadir();
}
}
