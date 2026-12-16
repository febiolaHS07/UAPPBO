# Sistem Absensi Murid - JavaFX MVC

Aplikasi desktop berbasis JavaFX untuk mengelola data
siswa, guru, dan transaksi absensi.

## Fitur
- Login pengguna
- Penambahan data siswa dan guru
- Pencarian siswa berdasarkan nama dan NPM
- Transaksi absensi
- Validasi input dan error handling
- Alert dan Dialog
- Penyimpanan data menggunakan File I/O

## Arsitektur MVC

### Model
Mengelola data siswa, guru, aturan bisnis,
transaksi absensi, dan penyimpanan file.

### View
Menggunakan DashboardView.fxml sebagai
tampilan antarmuka pengguna.

### Controller
Menghubungkan View dengan Model,
menangani event, dan memperbarui tampilan.

## Struktur Package
- model: Entitas dan pengelolaan data.
- controller: Pengendali interaksi pengguna.
- view: Tampilan FXML pada resources.
- util: Class bantuan Alert dan Dialog.
- test: Pengujian Model.

## Prasyarat
- JDK 21
- JavaFX 21
- Apache Maven
- Apache NetBeans

## Cara Menjalankan
Jalankan Maven Goal:
javafx:run

## Login Demonstrasi
Username: admin
Password: 1234

## Penyimpanan
- data_absensi.dat
- log_transaksi.txt

## Pengujian
ModelTest.java digunakan untuk menguji data valid,
duplikasi NPM, rentang kehadiran, dan persistensi data.

## Pengembang
Nama: (Isi nama mahasiswa)
NPM: (Isi NPM mahasiswa)
Program Studi: Ilmu Komputer
Universitas Lampung