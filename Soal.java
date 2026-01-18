/**
 * Class Abstract Soal - Parent class untuk semua tipe soal
 * Mendemonstrasikan INHERITANCE dan ENCAPSULATION
 */
public abstract class Soal {
    // ENCAPSULATION: Private fields dengan getter/setter
    private String idSoal;
    private String tekstSoal;
    private String[] pilihanJawaban;
    private String jawabanBenar;
    private String penjelasan;
    private TingkatKesulitan tingkat;
    private int poin;

    // Enum untuk tingkat kesulitan
    public enum TingkatKesulitan {
        MUDAH(10),
        SEDANG(20),
        SULIT(30);

        private final int poinDasar;

        TingkatKesulitan(int poinDasar) {
            this.poinDasar = poinDasar;
        }

        public int getPoinDasar() {
            return poinDasar;
        }
    }

    // Constructor
    public Soal(String idSoal, String tekstSoal, String[] pilihanJawaban,
                String jawabanBenar, String penjelasan, TingkatKesulitan tingkat) {
        this.idSoal = idSoal;
        this.tekstSoal = tekstSoal;
        this.pilihanJawaban = pilihanJawaban;
        this.jawabanBenar = jawabanBenar;
        this.penjelasan = penjelasan;
        this.tingkat = tingkat;
        this.poin = tingkat.getPoinDasar();
    }

    // POLYMORPHISM: Abstract method yang harus diimplementasi child class
    public abstract void tampilkanSoal();
    public abstract String getKategori();

    // Method untuk cek jawaban benar
    public boolean cekJawaban(String jawabanUser) {
        return jawabanBenar.equalsIgnoreCase(jawabanUser.trim());
    }

    // Method untuk tampilkan pilihan jawaban
    protected void tampilkanPilihan() {
        for (int i = 0; i < pilihanJawaban.length; i++) {
            System.out.println("   " + (char)('A' + i) + ". " + pilihanJawaban[i]);
        }
    }

    // ENCAPSULATION: Getter methods
    public String getIdSoal() { return idSoal; }
    public String getTekstSoal() { return tekstSoal; }
    public String[] getPilihanJawaban() { return pilihanJawaban; }
    public String getJawabanBenar() { return jawabanBenar; }
    public String getPenjelasan() { return penjelasan; }
    public TingkatKesulitan getTingkat() { return tingkat; }
    public int getPoin() { return poin; }

    public void setPoin(int poin) { this.poin = poin; }
    public void setTingkat(TingkatKesulitan tingkat) {
        this.tingkat = tingkat;
        this.poin = tingkat.getPoinDasar();
    }
}