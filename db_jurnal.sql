CREATE DATABASE IF NOT EXISTS db_jurnal;
USE db_jurnal;

CREATE TABLE IF NOT EXISTS jurnal (
    id INT AUTO_INCREMENT PRIMARY KEY,
    tanggal DATE NOT NULL,
    mood VARCHAR(20) NOT NULL,
    judul VARCHAR(100) NOT NULL,
    isi TEXT
);

INSERT INTO jurnal (tanggal, mood, judul, isi) VALUES
('2026-12-10', 'Semangat', 'Mulai belajar Java GUI', 'Hari ini akhirnya paham beda layout dan komponen.'),
('2026-12-11', 'Capek', 'Tugas menumpuk', 'Kuliah dari pagi, malamnya masih ngerjain tugas.'),
('2026-12-12', 'Senang', 'Ngopi bareng teman', 'Ketemu teman lama, ceritanya seru banget.');
