/**
 * Class SoalMatematika - Child class dari Soal
 * Mendemonstrasikan INHERITANCE dan POLYMORPHISM
 */
public class SoalMatematika extends Soal {
    private String tipeSoal; // arithmetic, algebra, geometry, logic

    // Constructor
    public SoalMatematika(String idSoal, String tekstSoal, String[] pilihanJawaban,
                          String jawabanBenar, String penjelasan,
                          TingkatKesulitan tingkat, String tipeSoal) {
        super(idSoal, tekstSoal, pilihanJawaban, jawabanBenar, penjelasan, tingkat);
        this.tipeSoal = tipeSoal;
    }

    // POLYMORPHISM: Override method tampilkanSoal()
    @Override
    public void tampilkanSoal() {
        System.out.println("============================================================");
        System.out.println("MATEMATIKA [" + getTingkat() + "] - Poin: " + getPoin());
        System.out.println("============================================================");
        System.out.println(getTekstSoal());
        System.out.println();
        tampilkanPilihan();
        System.out.println("============================================================");
    }

    // POLYMORPHISM: Override method getKategori()
    @Override
    public String getKategori() {
        return "MATEMATIKA";
    }

    public String getTipeSoal() {
        return tipeSoal;
    }
}