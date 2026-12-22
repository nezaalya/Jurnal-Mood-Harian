# Jurnal Mood Harian

Aplikasi desktop berbasis Java Swing dan MySQL untuk mencatat cerita harian beserta suasana hati (mood). Program ini dibuat sebagai latihan materi Thread dan Database pada Java.

## Tampilan Program

<img width="631" height="397" alt="Cuplikan layar 2026-12-21 213812" src="https://github.com/user-attachments/assets/4993e720-5b23-4d4f-8a7c-e66ec830f6cc" />

Gambar di atas menunjukkan program setelah beberapa cerita tersimpan. Setiap baris pada tabel diberi warna sesuai mood, dan ringkasan jumlah tiap mood ditampilkan di bagian bawah jendela.

## Gambaran Umum
Setiap cerita memiliki tanggal, mood, judul, dan isi. Data disimpan di database MySQL sehingga tidak hilang ketika program ditutup.

Fitur yang tersedia:
- menambah, mengubah, dan menghapus cerita;
- mencari cerita berdasarkan kata pada judul atau isi;
- menampilkan ringkasan jumlah tiap mood, disertai kalimat penyemangat sesuai mood yang paling sering muncul;
- membuat database dan tabel secara otomatis ketika program pertama kali dijalankan;
- validasi masukan, yaitu judul tidak boleh kosong dan tanggal harus berformat `yyyy-MM-dd`.

# Pemenuhan Ketentuan Tugas

**1. Menggunakan MySQL Connector (`.jar`)**
MySQL Connector/J dimasukkan ke dalam project dan ditambahkan pada Referenced Libraries agar program dapat terhubung ke MySQL.

**2. CRUD dengan DAO (connection, PreparedStatement, transaction, ResultSet)**
Seluruh proses database dikumpulkan dalam satu class DAO, yaitu `JurnalDAO.java`.

**3. Pola database di thread, lalu `invokeLater`, lalu UI**
Query dijalankan pada thread terpisah, kemudian tampilan diperbarui melalui `SwingUtilities.invokeLater`. Bagian ini ada pada method `proses` di `JurnalApp.java`.

**4. Klik tombol, tombol dinonaktifkan, label "Saving..."**
Ketika tombol Simpan Cerita diklik, seluruh tombol dinonaktifkan dan label status berubah menjadi "Saving...". Bagian ini juga ada pada method `proses` di `JurnalApp.java`.

### Rincian DAO (`JurnalDAO.java`)

- **Connection**: dibuat melalui `DriverManager.getConnection` pada method `koneksi`.
- **PreparedStatement**: seluruh query memakai parameter `?` yang diisi melalui `setString` atau `setObject`, sehingga lebih aman dari SQL injection.
- **Transaction**: insert, update, dan delete dijalankan pada method `jalankanUpdate`. Transaksi dimulai dengan `setAutoCommit(false)`, disimpan dengan `commit()` bila berhasil, dan dibatalkan dengan `rollback()` bila terjadi kesalahan.
- **ResultSet**: hasil `SELECT` dibaca baris demi baris menggunakan `rs.next()` pada method `semua`. Method `ringkasanMood` memakai `GROUP BY` untuk menghitung jumlah tiap mood.

### Alur thread (`JurnalApp.java`)

Proses database yang lambat bila dijalankan pada thread GUI akan membuat tampilan tidak responsif. Karena itu alurnya dibuat sebagai berikut:
1. Pengguna mengklik tombol. Seluruh tombol dinonaktifkan dan label status menampilkan "Saving...".
2. Proses database dijalankan pada thread baru.
3. Setelah selesai, hasilnya dikirim kembali ke thread GUI melalui `SwingUtilities.invokeLater`.
4. Tabel, ringkasan, dan label status diperbarui, kemudian tombol diaktifkan kembali.
Pada thread terdapat `Thread.sleep(800)`. Jeda ini sengaja ditambahkan agar tulisan "Saving..." sempat terlihat, karena database lokal merespons terlalu cepat.

## Cara Menjalankan

Prasyarat: JDK 17 atau lebih baru, MySQL (saya menggunakan XAMPP), dan file MySQL Connector/J (`.jar`).
1. Nyalakan MySQL pada XAMPP.
2. Salin file `mysql-connector-j-x.x.x.jar` ke folder project.
3. Jika MySQL memakai password, isi variabel `password` pada `JurnalDAO.java`.
4. Jalankan melalui terminal pada folder project (untuk macOS/Linux, ganti `;` dengan `:`). Ganti `x.x.x` sesuai versi jar:
```
javac -cp "mysql-connector-j-x.x.x.jar" -d out src/*.java
java -cp "out;mysql-connector-j-x.x.x.jar" JurnalApp
```
Database `db_jurnal` beserta tabelnya dibuat otomatis oleh program. Apabila ingin membuatnya secara manual, jalankan `schema.sql` pada MySQL.
