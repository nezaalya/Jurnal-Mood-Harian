import java.awt.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.*;

public class JurnalApp extends JFrame {

    String[] daftarMood = {"Senang", "Semangat", "Biasa", "Capek", "Sedih", "Marah"};
    Map<String, Color> warna = new HashMap<>();

    JurnalDAO dao = new JurnalDAO();
    List<Jurnal> daftar = new ArrayList<>();
    int idTerpilih = -1;

    JTextField txtTanggal = new JTextField();
    JComboBox<String> cmbMood = new JComboBox<>(daftarMood);
    JTextField txtJudul = new JTextField();
    JTextArea areaIsi = new JTextArea(6, 20);
    JTextField txtCari = new JTextField();

    JButton btnSimpan = new JButton("Simpan Cerita");
    JButton btnUbah = new JButton("Ubah");
    JButton btnHapus = new JButton("Hapus");
    JButton btnBersih = new JButton("Bersihkan");
    JButton btnCari = new JButton("Cari");

    JLabel lblRingkasan = new JLabel(" ");
    JLabel lblStatus = new JLabel("Siap.");

    DefaultTableModel model = new DefaultTableModel(new String[]{"Tanggal", "Mood", "Judul"}, 0);
    JTable tabel = new JTable(model);

    public JurnalApp() {
        super("Jurnal Mood Harian");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(860, 540);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        warna.put("Senang", new Color(255, 236, 153));
        warna.put("Semangat", new Color(190, 235, 190));
        warna.put("Biasa", new Color(232, 232, 232));
        warna.put("Capek", new Color(220, 205, 240));
        warna.put("Sedih", new Color(190, 210, 245));
        warna.put("Marah", new Color(250, 190, 190));

        // header
        JPanel header = new JPanel(new GridLayout(2, 1));
        header.setBackground(new Color(94, 80, 160));
        header.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        JLabel judul = new JLabel("Jurnal Mood Harian");
        judul.setFont(new Font("SansSerif", Font.BOLD, 24));
        judul.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Tulis ceritamu, lihat moodmu.");
        sub.setForeground(Color.WHITE);
        header.add(judul);
        header.add(sub);

        // form di kiri
        JPanel atas = new JPanel(new GridLayout(3, 2, 6, 6));
        atas.add(new JLabel("Tanggal (yyyy-MM-dd):"));
        atas.add(txtTanggal);
        atas.add(new JLabel("Mood hari ini:"));
        atas.add(cmbMood);
        atas.add(new JLabel("Judul:"));
        atas.add(txtJudul);

        areaIsi.setLineWrap(true);
        areaIsi.setWrapStyleWord(true);
        JPanel tengah = new JPanel(new BorderLayout(0, 4));
        tengah.add(new JLabel("Cerita hari ini:"), BorderLayout.NORTH);
        tengah.add(new JScrollPane(areaIsi), BorderLayout.CENTER);

        JPanel tombol = new JPanel(new GridLayout(2, 2, 6, 6));
        tombol.add(btnSimpan);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnBersih);

        JPanel kiri = new JPanel(new BorderLayout(5, 10));
        kiri.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 5));
        kiri.setPreferredSize(new Dimension(320, 0));
        kiri.add(atas, BorderLayout.NORTH);
        kiri.add(tengah, BorderLayout.CENTER);
        kiri.add(tombol, BorderLayout.SOUTH);

        // pencarian dan tabel di kanan
        JPanel cari = new JPanel(new BorderLayout(5, 5));
        cari.add(new JLabel("Cari cerita:"), BorderLayout.WEST);
        cari.add(txtCari, BorderLayout.CENTER);
        cari.add(btnCari, BorderLayout.EAST);

        tabel.setRowHeight(26);
        tabel.getColumnModel().getColumn(0).setPreferredWidth(90);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(80);
        tabel.getColumnModel().getColumn(2).setPreferredWidth(260);

        // warna baris sesuai mood
        tabel.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean selected, boolean focus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, value, selected, focus, row, col);
                if (!selected) {
                    String mood = t.getValueAt(row, 1).toString();
                    c.setBackground(warna.get(mood));
                    c.setForeground(Color.BLACK);
                }
                return c;
            }
        });

        JPanel kanan = new JPanel(new BorderLayout(5, 5));
        kanan.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 12));
        kanan.add(cari, BorderLayout.NORTH);
        kanan.add(new JScrollPane(tabel), BorderLayout.CENTER);

        // bawah
        JPanel bawah = new JPanel(new GridLayout(2, 1));
        bawah.setBorder(BorderFactory.createEmptyBorder(0, 12, 8, 12));
        bawah.add(lblRingkasan);
        bawah.add(lblStatus);

        add(header, BorderLayout.NORTH);
        add(kiri, BorderLayout.WEST);
        add(kanan, BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);

        bersihkanForm();
        eventTombol();
        proses("siap", null);
    }

    void eventTombol() {
        // klik baris tabel, datanya masuk ke form
        tabel.getSelectionModel().addListSelectionListener(e -> {
            int baris = tabel.getSelectedRow();
            if (!e.getValueIsAdjusting() && baris >= 0 && baris < daftar.size()) {
                Jurnal j = daftar.get(baris);
                idTerpilih = j.getId();
                txtTanggal.setText(j.getTanggal());
                cmbMood.setSelectedItem(j.getMood());
                txtJudul.setText(j.getJudul());
                areaIsi.setText(j.getIsi());
            }
        });

        btnSimpan.addActionListener(e -> {
            if (formBenar()) {
                proses("simpan", ambilForm());
            }
        });

        btnUbah.addActionListener(e -> {
            if (idTerpilih < 0) {
                JOptionPane.showMessageDialog(this, "Klik dulu cerita yang mau diubah.");
            } else if (formBenar()) {
                Jurnal j = ambilForm();
                j.setId(idTerpilih);
                proses("ubah", j);
            }
        });

        btnHapus.addActionListener(e -> {
            if (idTerpilih < 0) {
                JOptionPane.showMessageDialog(this, "Klik dulu cerita yang mau dihapus.");
                return;
            }
            int yakin = JOptionPane.showConfirmDialog(this, "Yakin hapus cerita ini?",
                    "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (yakin == JOptionPane.YES_OPTION) {
                Jurnal j = new Jurnal("2000-01-01", "", "", "");
                j.setId(idTerpilih);
                proses("hapus", j);
            }
        });

        btnCari.addActionListener(e -> proses("muat", null));
        txtCari.addActionListener(e -> proses("muat", null));
        btnBersih.addActionListener(e -> bersihkanForm());
    }

    // klik tombol -> tombol mati + status -> database jalan di thread -> hasil ke GUI pakai invokeLater
    void proses(String aksi, Jurnal j) {
        String pesan;
        String sukses;
        if (aksi.equals("simpan")) {
            pesan = "Saving...";
            sukses = "Cerita berhasil disimpan.";
        } else if (aksi.equals("ubah")) {
            pesan = "Updating...";
            sukses = "Cerita berhasil diubah.";
        } else if (aksi.equals("hapus")) {
            pesan = "Deleting...";
            sukses = "Cerita berhasil dihapus.";
        } else if (aksi.equals("siap")) {
            pesan = "Menyiapkan database...";
            sukses = "Database terhubung.";
        } else {
            pesan = "Loading...";
            sukses = "Data dimuat.";
        }

        setTombol(false);
        lblStatus.setText(pesan);
        String kata = txtCari.getText().trim();

        Thread t = new Thread(() -> {
            try {
                Thread.sleep(800);   // biar tulisan Saving... sempat kelihatan

                if (aksi.equals("siap")) dao.siapkanDatabase();
                else if (aksi.equals("simpan")) dao.tambah(j);
                else if (aksi.equals("ubah")) dao.ubah(j);
                else if (aksi.equals("hapus")) dao.hapus(j.getId());

                List<Jurnal> data = dao.semua(kata);
                Map<String, Integer> ringkasan = dao.ringkasanMood();

                SwingUtilities.invokeLater(() -> {
                    isiTabel(data);
                    tampilRingkasan(ringkasan);
                    if (aksi.equals("simpan") || aksi.equals("ubah") || aksi.equals("hapus")) {
                        bersihkanForm();
                    }
                    lblStatus.setText(sukses);
                    setTombol(true);
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    lblStatus.setText("Gagal: " + ex.getMessage());
                    setTombol(true);
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                });
            }
        });
        t.start();
    }

    void isiTabel(List<Jurnal> data) {
        daftar = new ArrayList<>(data);
        model.setRowCount(0);
        for (Jurnal j : data) {
            model.addRow(new Object[]{j.getTanggal(), j.getMood(), j.getJudul()});
        }
    }

    void tampilRingkasan(Map<String, Integer> ringkasan) {
        if (ringkasan.isEmpty()) {
            lblRingkasan.setText("Belum ada cerita. Yuk mulai menulis!");
            return;
        }
        String teks = "Ringkasan mood:  ";
        String terbanyak = null;
        for (String mood : ringkasan.keySet()) {
            if (terbanyak == null) terbanyak = mood;
            teks += mood + " (" + ringkasan.get(mood) + ")   ";
        }
        lblRingkasan.setText(teks + " >>  " + kalimatSemangat(terbanyak));
    }

    String kalimatSemangat(String mood) {
        if (mood.equals("Senang")) return "Harimu cerah, pertahankan ya!";
        if (mood.equals("Semangat")) return "Energimu luar biasa, terus lanjut!";
        if (mood.equals("Biasa")) return "Hari biasa juga berharga kok.";
        if (mood.equals("Capek")) return "Jangan lupa istirahat yang cukup.";
        if (mood.equals("Sedih")) return "Tidak apa-apa sedih, ceritamu aman di sini.";
        return "Tarik napas dulu, nanti juga reda.";
    }

    void setTombol(boolean aktif) {
        btnSimpan.setEnabled(aktif);
        btnUbah.setEnabled(aktif);
        btnHapus.setEnabled(aktif);
        btnBersih.setEnabled(aktif);
        btnCari.setEnabled(aktif);
    }

    boolean formBenar() {
        if (txtJudul.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Judul tidak boleh kosong!");
            return false;
        }
        try {
            java.sql.Date.valueOf(txtTanggal.getText().trim());
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, "Format tanggal salah. Contoh: 2026-12-14");
            return false;
        }
        return true;
    }

    Jurnal ambilForm() {
        return new Jurnal(txtTanggal.getText().trim(), cmbMood.getSelectedItem().toString(),
                txtJudul.getText().trim(), areaIsi.getText().trim());
    }

    void bersihkanForm() {
        txtTanggal.setText(new java.sql.Date(System.currentTimeMillis()).toString());
        cmbMood.setSelectedIndex(0);
        txtJudul.setText("");
        areaIsi.setText("");
        idTerpilih = -1;
        tabel.clearSelection();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new JurnalApp().setVisible(true));
    }
}