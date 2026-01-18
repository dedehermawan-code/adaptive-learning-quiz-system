import java.util.*;
import java.io.*;

/**
 * Class ControllerKuis - Menggabungkan semua logic aplikasi
 * File Reader, Adaptive Algorithm, Quiz Engine, Statistics
 */
public class ControllerKuis {
    private Scanner scanner;
    private String namaUser;
    private int totalSkor;
    private int soalDijawab;
    private int jawabanBenar;
    private Soal.TingkatKesulitan tingkatSekarang;
    private List<Soal> semuaSoal;
    private List<Boolean> jawabanTerakhir;
    private List<String> riwayatKuis;
    private static final String FILE_RIWAYAT = "riwayat.txt";
    private static final String FILE_HELP = "data/help.txt";

    public ControllerKuis() {
        this.scanner = new Scanner(System.in);
        this.semuaSoal = new ArrayList<>();
        this.jawabanTerakhir = new ArrayList<>();
        this.riwayatKuis = new ArrayList<>();
        this.totalSkor = 0;
        this.soalDijawab = 0;
        this.jawabanBenar = 0;
        this.tingkatSekarang = Soal.TingkatKesulitan.MUDAH;
    }

    // ============================================================
    // RIWAYAT - Save & Load dari file
    // ============================================================

    private void simpanRiwayat() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_RIWAYAT, true))) {
            if (!riwayatKuis.isEmpty()) {
                String riwayatTerakhir = riwayatKuis.get(riwayatKuis.size() - 1);
                writer.println(namaUser + " | " + riwayatTerakhir);
            }
        } catch (IOException e) {
            System.err.println("Gagal menyimpan riwayat: " + e.getMessage());
        }
    }

    private void muatRiwayat() {
        File file = new File(FILE_RIWAYAT);
        if (!file.exists()) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String baris;
            while ((baris = reader.readLine()) != null) {
                if (baris.startsWith(namaUser + " | ")) {
                    String riwayat = baris.substring((namaUser + " | ").length());
                    riwayatKuis.add(riwayat);
                }
            }
        } catch (IOException e) {
            System.err.println("Gagal memuat riwayat: " + e.getMessage());
        }
    }

    // ============================================================
    // FILE READER - Membaca soal dari file
    // ============================================================

    public void muatSoal() {
        System.out.println("============================================================");
        System.out.println("Memuat bank soal dari file...");
        System.out.println("============================================================");

        muatSoalDariFile("data/soal_matematika.txt");
        muatSoalDariFile("data/soal_pengetahuan_umum.txt");

        System.out.println("============================================================");

        if (semuaSoal.isEmpty()) {
            System.err.println("\n❌ ERROR FATAL: Tidak ada soal yang berhasil dimuat!");
            System.err.println("\nPERIKSA:");
            System.err.println("1. Folder 'data' harus ada di direktori yang sama dengan program");
            System.err.println("2. File 'soal_matematika.txt' harus ada di folder 'data'");
            System.err.println("3. File 'soal_pengetahuan_umum.txt' harus ada di folder 'data'");
            System.err.println("\nStruktur folder yang BENAR:");
            System.err.println("KuisAdaptif/");
            System.err.println("├── data/");
            System.err.println("│   ├── soal_matematika.txt");
            System.err.println("│   └── soal_pengetahuan_umum.txt");
            System.err.println("├── compile.sh / compile.bat");
            System.err.println("└── jalankan.sh / jalankan.bat");
            System.err.println("\nProgram tidak dapat dilanjutkan tanpa file soal.");
            System.err.println("============================================================");
            System.exit(1);
        }

        System.out.println("\n✅ Bank soal siap: " + semuaSoal.size() + " soal");

        int mudah = 0, sedang = 0, sulit = 0;
        for (Soal s : semuaSoal) {
            switch (s.getTingkat()) {
                case MUDAH: mudah++; break;
                case SEDANG: sedang++; break;
                case SULIT: sulit++; break;
            }
        }
        System.out.println("   - MUDAH : " + mudah + " soal");
        System.out.println("   - SEDANG: " + sedang + " soal");
        System.out.println("   - SULIT : " + sulit + " soal");
        System.out.println("============================================================");
        System.out.println();
    }

    private void muatSoalDariFile(String namaFile) {
        File file = new File(namaFile);

        System.out.println("Mencoba membaca: " + namaFile);
        System.out.println("Path lengkap: " + file.getAbsolutePath());
        System.out.println("File exists? " + file.exists());

        if (!file.exists()) {
            System.err.println("❌ File tidak ditemukan: " + namaFile);
            System.err.println("   Pastikan folder 'data' ada di direktori yang sama dengan program");
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String baris;
            String kategori = "";
            String tingkat = "";
            String tipe = "";
            String tekstSoal = "";
            String[] pilihan = new String[4];
            String jawaban = "";
            String penjelasan = "";
            int indexPilihan = 0;
            int nomorSoal = 0;
            int soalDimuat = 0;

            while ((baris = reader.readLine()) != null) {
                baris = baris.trim();
                if (baris.isEmpty()) continue;

                if (baris.startsWith("[CATEGORY:")) {
                    kategori = baris.substring(10, baris.length() - 1).trim();
                } else if (baris.startsWith("[LEVEL:")) {
                    tingkat = baris.substring(7, baris.length() - 1).trim();
                } else if (baris.startsWith("[TYPE:")) {
                    tipe = baris.substring(6, baris.length() - 1).trim();
                } else if (baris.startsWith("QUESTION:")) {
                    tekstSoal = baris.substring(9).trim();
                    indexPilihan = 0;
                } else if (baris.matches("^[A-D]:.*")) {
                    pilihan[indexPilihan++] = baris.substring(2).trim();
                } else if (baris.startsWith("ANSWER:")) {
                    jawaban = baris.substring(7).trim();
                } else if (baris.startsWith("EXPLANATION:")) {
                    penjelasan = baris.substring(12).trim();
                } else if (baris.equals("---")) {
                    if (!tekstSoal.isEmpty() && !jawaban.isEmpty()) {
                        Soal soal = buatSoal(kategori, tingkat, tipe, tekstSoal,
                                pilihan, jawaban, penjelasan, nomorSoal++);
                        if (soal != null) {
                            semuaSoal.add(soal);
                            soalDimuat++;
                        }
                    }
                    tekstSoal = "";
                    jawaban = "";
                    penjelasan = "";
                    pilihan = new String[4];
                    indexPilihan = 0;
                }
            }

            System.out.println("✅ Berhasil memuat " + soalDimuat + " soal dari " + namaFile);

        } catch (FileNotFoundException e) {
            System.err.println("❌ Error: File tidak ditemukan - " + namaFile);
        } catch (IOException e) {
            System.err.println("❌ Error saat membaca file: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("❌ Error tidak terduga: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private Soal buatSoal(String kategori, String tingkat, String tipe,
                          String tekstSoal, String[] pilihan, String jawaban,
                          String penjelasan, int id) {
        try {
            Soal.TingkatKesulitan tingkatKesulitan;
            switch (tingkat.toUpperCase()) {
                case "EASY": case "MUDAH":
                    tingkatKesulitan = Soal.TingkatKesulitan.MUDAH;
                    break;
                case "MEDIUM": case "SEDANG":
                    tingkatKesulitan = Soal.TingkatKesulitan.SEDANG;
                    break;
                case "HARD": case "SULIT":
                    tingkatKesulitan = Soal.TingkatKesulitan.SULIT;
                    break;
                default:
                    tingkatKesulitan = Soal.TingkatKesulitan.MUDAH;
            }

            String prefix = kategori.length() >= 4 ?
                    kategori.substring(0, 4).toUpperCase() :
                    kategori.toUpperCase();
            String idSoal = prefix + "_" + id;

            if (kategori.equalsIgnoreCase("MATH") || kategori.equalsIgnoreCase("MATEMATIKA")) {
                return new SoalMatematika(idSoal, tekstSoal, pilihan, jawaban,
                        penjelasan, tingkatKesulitan, tipe);
            } else {
                return new SoalPengetahuanUmum(idSoal, tekstSoal, pilihan, jawaban,
                        penjelasan, tingkatKesulitan, tipe);
            }
        } catch (Exception e) {
            System.err.println("Error membuat soal: " + e.getMessage());
            return null;
        }
    }

    // ============================================================
    // ADAPTIVE ALGORITHM - Menyesuaikan tingkat kesulitan
    // ============================================================

    private void updateTingkatKesulitan() {
        if (hitungBenarBerturut() >= 3) {
            naikkanTingkat();
        }

        if (jawabanTerakhir.size() >= 5) {
            double akurasiTerakhir = hitungAkurasiTerakhir(5);
            if (akurasiTerakhir < 40.0) {
                turunkanTingkat();
            }
        }
    }

    private int hitungBenarBerturut() {
        int benar = 0;
        for (int i = jawabanTerakhir.size() - 1; i >= 0; i--) {
            if (jawabanTerakhir.get(i)) {
                benar++;
            } else {
                break;
            }
        }
        return benar;
    }

    private double hitungAkurasiTerakhir(int jumlah) {
        int hitungSoal = Math.min(jumlah, jawabanTerakhir.size());
        int benar = 0;
        for (int i = jawabanTerakhir.size() - hitungSoal; i < jawabanTerakhir.size(); i++) {
            if (jawabanTerakhir.get(i)) benar++;
        }
        return (double) benar / hitungSoal * 100;
    }

    private void naikkanTingkat() {
        Soal.TingkatKesulitan tingkatBaru = tingkatSekarang;
        switch (tingkatSekarang) {
            case MUDAH:
                tingkatBaru = Soal.TingkatKesulitan.SEDANG;
                break;
            case SEDANG:
                tingkatBaru = Soal.TingkatKesulitan.SULIT;
                break;
        }

        if (tingkatBaru != tingkatSekarang) {
            tingkatSekarang = tingkatBaru;
            System.out.println("\n>>> LEVEL NAIK: " + tingkatSekarang + " <<<");
        }
    }

    private void turunkanTingkat() {
        Soal.TingkatKesulitan tingkatBaru = tingkatSekarang;
        switch (tingkatSekarang) {
            case SULIT:
                tingkatBaru = Soal.TingkatKesulitan.SEDANG;
                break;
            case SEDANG:
                tingkatBaru = Soal.TingkatKesulitan.MUDAH;
                break;
        }

        if (tingkatBaru != tingkatSekarang) {
            tingkatSekarang = tingkatBaru;
            System.out.println("\n>>> Level disesuaikan: " + tingkatSekarang + " <<<");
        }
    }

    private List<Soal> pilihSoalAdaptif(int jumlah) {
        Map<Soal.TingkatKesulitan, List<Soal>> soalPerTingkat = new HashMap<>();
        for (Soal.TingkatKesulitan t : Soal.TingkatKesulitan.values()) {
            soalPerTingkat.put(t, new ArrayList<>());
        }

        for (Soal s : semuaSoal) {
            soalPerTingkat.get(s.getTingkat()).add(s);
        }

        List<Soal> terpilih = new ArrayList<>();

        int jumlahMudah = 0;
        int jumlahSedang = 0;
        int jumlahSulit = 0;

        switch (tingkatSekarang) {
            case MUDAH:
                jumlahMudah = (int)(jumlah * 0.7);
                jumlahSedang = (int)(jumlah * 0.2);
                jumlahSulit = jumlah - jumlahMudah - jumlahSedang;
                break;
            case SEDANG:
                jumlahMudah = (int)(jumlah * 0.2);
                jumlahSedang = (int)(jumlah * 0.6);
                jumlahSulit = jumlah - jumlahMudah - jumlahSedang;
                break;
            case SULIT:
                jumlahMudah = (int)(jumlah * 0.1);
                jumlahSedang = (int)(jumlah * 0.3);
                jumlahSulit = jumlah - jumlahMudah - jumlahSedang;
                break;
        }

        terpilih.addAll(ambilRandom(soalPerTingkat.get(Soal.TingkatKesulitan.MUDAH), jumlahMudah));
        terpilih.addAll(ambilRandom(soalPerTingkat.get(Soal.TingkatKesulitan.SEDANG), jumlahSedang));
        terpilih.addAll(ambilRandom(soalPerTingkat.get(Soal.TingkatKesulitan.SULIT), jumlahSulit));

        while (terpilih.size() < jumlah && terpilih.size() < semuaSoal.size()) {
            Soal randomSoal = semuaSoal.get(new Random().nextInt(semuaSoal.size()));
            if (!terpilih.contains(randomSoal)) {
                terpilih.add(randomSoal);
            }
        }

        Collections.shuffle(terpilih);
        return terpilih;
    }

    private List<Soal> pilihSoalManual(int jumlah, Soal.TingkatKesulitan tingkat) {
        List<Soal> soalTingkat = new ArrayList<>();

        for (Soal s : semuaSoal) {
            if (s.getTingkat() == tingkat) {
                soalTingkat.add(s);
            }
        }

        Collections.shuffle(soalTingkat);

        int jumlahAmbil = Math.min(jumlah, soalTingkat.size());
        if (jumlahAmbil < jumlah) {
            System.out.println("\nPeringatan: Hanya tersedia " + jumlahAmbil +
                    " soal " + tingkat);
        }

        return soalTingkat.subList(0, jumlahAmbil);
    }

    private List<Soal> ambilRandom(List<Soal> daftar, int jumlah) {
        List<Soal> acak = new ArrayList<>(daftar);
        Collections.shuffle(acak);
        return acak.subList(0, Math.min(jumlah, acak.size()));
    }

    // ============================================================
    // QUIZ ENGINE - Menjalankan kuis
    // ============================================================

    public void mulaiKuis() {
        System.out.println("============================================================");
        System.out.println("Berapa soal yang ingin dikerjakan?");
        System.out.print("Pilih (5/10/15/20): ");
        int jumlahSoal = dapatkanInputAngka(5, 20);

        System.out.println("\nPilih mode kuis:");
        System.out.println("1. Mode Adaptif (Sistem otomatis sesuaikan kesulitan)");
        System.out.println("2. Mode Manual (Pilih tingkat kesulitan sendiri)");
        System.out.print("Pilih mode (1/2): ");
        int mode = dapatkanInputAngka(1, 2);

        List<Soal> soalKuis;
        boolean modeAdaptif = (mode == 1);

        if (modeAdaptif) {
            soalKuis = pilihSoalAdaptif(jumlahSoal);
            System.out.println("\n>>> MODE ADAPTIF <<<");
            System.out.println("Sistem akan menyesuaikan kesulitan berdasarkan jawaban Anda");
        } else {
            System.out.println("\nPilih tingkat kesulitan:");
            System.out.println("1. MUDAH   (10 poin per soal)");
            System.out.println("2. SEDANG  (20 poin per soal)");
            System.out.println("3. SULIT   (30 poin per soal)");
            System.out.print("Pilih tingkat (1/2/3): ");
            int pilihanTingkat = dapatkanInputAngka(1, 3);

            Soal.TingkatKesulitan tingkatDipilih;
            switch (pilihanTingkat) {
                case 1:
                    tingkatDipilih = Soal.TingkatKesulitan.MUDAH;
                    break;
                case 2:
                    tingkatDipilih = Soal.TingkatKesulitan.SEDANG;
                    break;
                case 3:
                    tingkatDipilih = Soal.TingkatKesulitan.SULIT;
                    break;
                default:
                    tingkatDipilih = Soal.TingkatKesulitan.MUDAH;
            }

            soalKuis = pilihSoalManual(jumlahSoal, tingkatDipilih);
            System.out.println("\n>>> MODE MANUAL <<<");
            System.out.println("Tingkat kesulitan: " + tingkatDipilih);
        }

        if (soalKuis.isEmpty()) {
            System.out.println("Tidak ada soal tersedia!");
            return;
        }

        System.out.println("\n>>> KUIS DIMULAI <<<");
        System.out.println("Total soal: " + soalKuis.size());
        if (modeAdaptif) {
            System.out.println("Level awal: " + tingkatSekarang);
        }
        System.out.println();
        tekanEnter();

        int skorAwal = totalSkor;
        int benarAwal = jawabanBenar;

        for (int i = 0; i < soalKuis.size(); i++) {
            clearScreen();
            System.out.println("Soal " + (i + 1) + "/" + soalKuis.size() +
                    " | Skor: " + totalSkor +
                    (modeAdaptif ? " | Level: " + tingkatSekarang : ""));
            System.out.println();

            Soal soal = soalKuis.get(i);
            soal.tampilkanSoal();

            System.out.print("\nJawaban Anda (A/B/C/D): ");
            String jawaban = scanner.nextLine().trim().toUpperCase();

            boolean benar = soal.cekJawaban(jawaban);
            prosesJawaban(soal, benar);

            if (modeAdaptif) {
                updateTingkatKesulitan();
            }

            if (i < soalKuis.size() - 1) {
                tekanEnter();
            }
        }

        int soalDikerjakan = soalKuis.size();
        int benarKuis = jawabanBenar - benarAwal;
        int skorKuis = totalSkor - skorAwal;

        tampilkanHasil(soalDikerjakan, benarKuis, skorKuis);

        String tanggal = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date());
        String modeText = modeAdaptif ? "Adaptif" : "Manual";
        String riwayat = String.format("%s | Mode: %s | Soal: %d | Benar: %d | Skor: %d",
                tanggal, modeText, soalDikerjakan, benarKuis, skorKuis);
        riwayatKuis.add(riwayat);

        simpanRiwayat();
    }

    private void prosesJawaban(Soal soal, boolean benar) {
        soalDijawab++;
        jawabanTerakhir.add(benar);

        if (benar) {
            jawabanBenar++;
            totalSkor += soal.getPoin();
            System.out.println("\n✓ BENAR! +" + soal.getPoin() + " poin");
        } else {
            System.out.println("\n✗ SALAH!");
            System.out.println("Jawaban yang benar: " + soal.getJawabanBenar());
        }
        System.out.println("Penjelasan: " + soal.getPenjelasan());
    }

    private void tampilkanHasil(int total, int benar, int skor) {
        clearScreen();
        System.out.println("============================================================");
        System.out.println("                 KUIS SELESAI                 ");
        System.out.println("============================================================");
        System.out.println("Total Soal        : " + total);
        System.out.println("Jawaban Benar     : " + benar);
        System.out.println("Skor Didapat      : " + skor + " poin");
        System.out.println("Total Skor        : " + totalSkor + " poin");

        double akurasi = (double) benar / total * 100;
        System.out.println("Akurasi           : " + String.format("%.1f%%", akurasi));

        String grade;
        if (akurasi >= 90) grade = "A (Excellent!)";
        else if (akurasi >= 80) grade = "B (Very Good!)";
        else if (akurasi >= 70) grade = "C (Good!)";
        else if (akurasi >= 60) grade = "D (Fair)";
        else grade = "E (Need Improvement)";

        System.out.println("Grade             : " + grade);
        System.out.println("============================================================");
        tekanEnter();
    }

    // ============================================================
    // MENU & NAVIGATION
    // ============================================================

    public void mulai() {
        tampilkanWelcome();
        registrasiUser();
        muatSoal();

        boolean jalan = true;
        while (jalan) {
            tampilkanMenu();
            int pilihan = dapatkanInputAngka(1, 4);

            switch (pilihan) {
                case 1:
                    mulaiKuis();
                    break;
                case 2:
                    tampilkanRiwayat();
                    break;
                case 3:
                    tampilkanHelp();
                    break;
                case 4:
                    jalan = false;
                    tampilkanKeluar();
                    break;
            }
        }
    }

    private void tampilkanWelcome() {
        clearScreen();
        System.out.println("============================================================");
        System.out.println("        SISTEM KUIS ADAPTIF - PEMBELAJARAN PINTAR          ");
        System.out.println("============================================================");
        System.out.println();
    }

    private void registrasiUser() {
        System.out.print("Masukkan nama Anda: ");
        namaUser = scanner.nextLine().trim();

        muatRiwayat();

        System.out.println("\nSelamat datang, " + namaUser + "!");
        if (!riwayatKuis.isEmpty()) {
            System.out.println("Riwayat kuis ditemukan: " + riwayatKuis.size() + " session");
        }
        System.out.println("Level awal: " + tingkatSekarang);
        System.out.println();
        tekanEnter();
    }

    private void tampilkanMenu() {
        clearScreen();
        System.out.println("============================================================");
        System.out.println("                    MENU UTAMA                              ");
        System.out.println("============================================================");
        System.out.println("User  : " + namaUser);
        System.out.println("Skor  : " + totalSkor + " poin");
        System.out.println("Level : " + tingkatSekarang);
        System.out.println("============================================================");
        System.out.println("1. Mulai Kuis");
        System.out.println("2. Lihat Riwayat");
        System.out.println("3. Help & Tutorial");
        System.out.println("4. Keluar");
        System.out.println("============================================================");
        System.out.print("Pilih menu: ");
    }

    private void tampilkanRiwayat() {
        clearScreen();
        System.out.println("============================================================");
        System.out.println("                   RIWAYAT KUIS                             ");
        System.out.println("============================================================");
        System.out.println("User: " + namaUser);
        System.out.println("============================================================");

        if (riwayatKuis.isEmpty()) {
            System.out.println("Belum ada riwayat kuis.");
        } else {
            System.out.println("Total session: " + riwayatKuis.size());
            System.out.println();
            int start = Math.max(0, riwayatKuis.size() - 10);
            for (int i = riwayatKuis.size() - 1; i >= start; i--) {
                System.out.println((riwayatKuis.size() - i) + ". " + riwayatKuis.get(i));
            }

            if (riwayatKuis.size() > 10) {
                System.out.println("\n(Menampilkan 10 riwayat terakhir)");
            }
        }

        System.out.println("============================================================");
        tekanEnter();
    }

    private void tampilkanHelp() {
        clearScreen();
        System.out.println("============================================================");
        System.out.println("                 HELP & TUTORIAL                            ");
        System.out.println("============================================================");

        File helpFile = new File(FILE_HELP);
        if (helpFile.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(helpFile))) {
                String baris;
                while ((baris = reader.readLine()) != null) {
                    System.out.println(baris);
                }
            } catch (IOException e) {
                System.err.println("Error membaca file help: " + e.getMessage());
                tampilkanHelpDefault();
            }
        } else {
            System.out.println("(File help.txt tidak ditemukan, menggunakan help default)");
            System.out.println();
            tampilkanHelpDefault();
        }

        System.out.println("============================================================");
        tekanEnter();
    }

    private void tampilkanHelpDefault() {
        System.out.println("\nCARA BERMAIN:");
        System.out.println("1. Pilih 'Mulai Kuis' dari menu utama");
        System.out.println("2. Tentukan jumlah soal (5-20)");
        System.out.println("3. Pilih mode kuis:");
        System.out.println("   - Mode Adaptif: Sistem otomatis sesuaikan kesulitan");
        System.out.println("   - Mode Manual: Pilih tingkat kesulitan sendiri");
        System.out.println("4. Jawab soal dengan mengetik A/B/C/D");
        System.out.println("5. Lihat hasil dan riwayat tersimpan otomatis");

        System.out.println("\nMODE ADAPTIF:");
        System.out.println("- 3 benar berturut-turut -> Level naik");
        System.out.println("- Akurasi rendah -> Level turun");
        System.out.println("- Soal disesuaikan dengan kemampuan real-time");

        System.out.println("\nMODE MANUAL:");
        System.out.println("- Pilih sendiri tingkat kesulitan (MUDAH/SEDANG/SULIT)");
        System.out.println("- Semua soal sesuai tingkat yang dipilih");
        System.out.println("- Cocok untuk latihan fokus di level tertentu");

        System.out.println("\nSISTEM POIN:");
        System.out.println("- Level MUDAH  : 10 poin");
        System.out.println("- Level SEDANG : 20 poin");
        System.out.println("- Level SULIT  : 30 poin");

        System.out.println("\nKATEGORI SOAL:");
        System.out.println("- Matematika: 75 soal (Arithmetic, Algebra, Geometry)");
        System.out.println("- Pengetahuan Umum: 75 soal (Sejarah, Geografi, IPA)");
    }

    private void tampilkanKeluar() {
        clearScreen();
        System.out.println("============================================================");
        System.out.println("               RINGKASAN SESSION                            ");
        System.out.println("============================================================");
        System.out.println("Total Skor     : " + totalSkor + " poin");
        System.out.println("Soal Dijawab   : " + soalDijawab);
        System.out.println("Jawaban Benar  : " + jawabanBenar);
        if (soalDijawab > 0) {
            System.out.println("Akurasi        : " +
                    String.format("%.1f%%", (double)jawabanBenar/soalDijawab*100));
        }
        System.out.println("============================================================");
        System.out.println("\nTerima kasih sudah menggunakan Sistem Kuis Adaptif!");
        System.out.println("Terus belajar dan tingkatkan kemampuanmu!");
        System.out.println();
    }

    // ============================================================
    // UTILITY METHODS
    // ============================================================

    private void clearScreen() {
        for (int i = 0; i < 2; i++) System.out.println();
    }

    private void tekanEnter() {
        System.out.print("\nTekan Enter untuk melanjutkan...");
        scanner.nextLine();
    }

    private int dapatkanInputAngka(int min, int max) {
        while (true) {
            try {
                String input = scanner.nextLine().trim();
                int angka = Integer.parseInt(input);
                if (angka >= min && angka <= max) {
                    return angka;
                }
                System.out.print("Input harus antara " + min + " dan " + max + ": ");
            } catch (NumberFormatException e) {
                System.out.print("Input harus berupa angka: ");
            }
        }
    }

    public void cleanup() {
        if (scanner != null) {
            scanner.close();
        }
    }
}