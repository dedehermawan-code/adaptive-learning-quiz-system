/**
 * Class SoalPengetahuanUmum - Child class dari Soal
 * Mendemonstrasikan INHERITANCE dan POLYMORPHISM
 */
public class SoalPengetahuanUmum extends Soal {
    private String tipeSoal; // history, geography, science, culture

    // Constructor
    public SoalPengetahuanUmum(String idSoal, String tekstSoal, String[] pilihanJawaban,
                               String jawabanBenar, String penjelasan,
                               TingkatKesulitan tingkat, String tipeSoal) {
        super(idSoal, tekstSoal, pilihanJawaban, jawabanBenar, penjelasan, tingkat);
        this.tipeSoal = tipeSoal;
    }

    // POLYMORPHISM: Override method tampilkanSoal()
    @Override
    public void tampilkanSoal() {
        System.out.println("============================================================");
        System.out.println("PENGETAHUAN UMUM [" + getTingkat() + "] - Poin: " + getPoin());
        System.out.println("============================================================");
        System.out.println(getTekstSoal());
        System.out.println();
        tampilkanPilihan();
        System.out.println("============================================================");
    }

    // POLYMORPHISM: Override method getKategori()
    @Override
    public String getKategori() {
        return "PENGETAHUAN_UMUM";
    }

    public String getTipeSoal() {
        return tipeSoal;
    }
}