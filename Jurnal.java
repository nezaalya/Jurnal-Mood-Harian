public class Jurnal {
    private int id;
    private String tanggal;   // format yyyy-MM-dd
    private String mood;
    private String judul;
    private String isi;

    public Jurnal(int id, String tanggal, String mood, String judul, String isi) {
        this.id = id;
        this.tanggal = tanggal;
        this.mood = mood;
        this.judul = judul;
        this.isi = isi;
    }

    public Jurnal(String tanggal, String mood, String judul, String isi) {
        this(0, tanggal, mood, judul, isi);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTanggal() { return tanggal; }
    public String getMood() { return mood; }
    public String getJudul() { return judul; }
    public String getIsi() { return isi; }
}