import java.sql.*;
import java.util.*;

public class JurnalDAO {

    // sesuaikan user dan password dengan mysql di laptop
    private String param = "?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true&connectTimeout=5000";
    private String urlServer = "jdbc:mysql://127.0.0.1:3306/" + param;
    private String url = "jdbc:mysql://127.0.0.1:3306/db_jurnal" + param;
    private String user = "root";
    private String password = "";

    private Connection koneksi() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    // bikin database dan tabel otomatis kalau belum ada
    public void siapkanDatabase() throws SQLException {
        try (Connection c = DriverManager.getConnection(urlServer, user, password);
             Statement st = c.createStatement()) {
            st.executeUpdate("CREATE DATABASE IF NOT EXISTS db_jurnal");
        }

        boolean kosong;
        try (Connection c = koneksi(); Statement st = c.createStatement()) {
            st.executeUpdate("CREATE TABLE IF NOT EXISTS jurnal ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY, "
                    + "tanggal DATE NOT NULL, "
                    + "mood VARCHAR(20) NOT NULL, "
                    + "judul VARCHAR(100) NOT NULL, "
                    + "isi TEXT)");
            ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM jurnal");
            rs.next();
            kosong = rs.getInt(1) == 0;
        }

        // kalau masih kosong, isi contoh data
        if (kosong) {
            tambah(new Jurnal("2026-12-10", "Semangat", "Mulai belajar Java GUI",
                    "Hari ini akhirnya paham beda layout dan komponen."));
            tambah(new Jurnal("2026-12-11", "Capek", "Tugas menumpuk",
                    "Kuliah dari pagi, malamnya masih ngerjain tugas."));
            tambah(new Jurnal("2026-12-12", "Senang", "Ngopi bareng teman",
                    "Ketemu teman lama, ceritanya seru banget."));
        }
    }

    public void tambah(Jurnal j) throws SQLException {
        String sql = "INSERT INTO jurnal (tanggal, mood, judul, isi) VALUES (?, ?, ?, ?)";
        jalankanUpdate(sql, java.sql.Date.valueOf(j.getTanggal()), j.getMood(), j.getJudul(), j.getIsi());
    }

    public void ubah(Jurnal j) throws SQLException {
        String sql = "UPDATE jurnal SET tanggal = ?, mood = ?, judul = ?, isi = ? WHERE id = ?";
        jalankanUpdate(sql, java.sql.Date.valueOf(j.getTanggal()), j.getMood(), j.getJudul(), j.getIsi(), j.getId());
    }

    public void hapus(int id) throws SQLException {
        jalankanUpdate("DELETE FROM jurnal WHERE id = ?", id);
    }

    // ambil semua data (bisa difilter pakai kata kunci)
    public List<Jurnal> semua(String kata) throws SQLException {
        List<Jurnal> hasil = new ArrayList<>();
        String sql = "SELECT * FROM jurnal WHERE judul LIKE ? OR isi LIKE ? ORDER BY tanggal DESC, id DESC";

        try (Connection c = koneksi(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, "%" + kata + "%");
            ps.setString(2, "%" + kata + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                hasil.add(new Jurnal(rs.getInt("id"), rs.getString("tanggal"),
                        rs.getString("mood"), rs.getString("judul"), rs.getString("isi")));
            }
        }
        return hasil;
    }

    // hitung jumlah tiap mood, yang paling banyak di urutan pertama
    public Map<String, Integer> ringkasanMood() throws SQLException {
        Map<String, Integer> hasil = new LinkedHashMap<>();
        String sql = "SELECT mood, COUNT(*) AS jumlah FROM jurnal GROUP BY mood ORDER BY jumlah DESC, mood";

        try (Connection c = koneksi(); PreparedStatement ps = c.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                hasil.put(rs.getString("mood"), rs.getInt("jumlah"));
            }
        }
        return hasil;
    }

    // dipakai untuk insert, update, delete. pakai transaction
    private void jalankanUpdate(String sql, Object... data) throws SQLException {
        try (Connection c = koneksi()) {
            c.setAutoCommit(false);
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                for (int i = 0; i < data.length; i++) {
                    ps.setObject(i + 1, data[i]);
                }
                ps.executeUpdate();
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }
}