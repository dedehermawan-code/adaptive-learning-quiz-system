🎓 Adaptive Learning Quiz System (ALQUIZ)
Sistem kuis adaptif berbasis console yang otomatis menyesuaikan tingkat kesulitan soal berdasarkan performa user.

📋 Tentang Project
Aplikasi pembelajaran interaktif untuk tugas Project Akhir mata kuliah Pemrograman Berorientasi Objek (PBO).

Pembuat: Dede Hermawan (2400018171) - Kelas C  
Universitas: Universitas Ahmad Dahlan  
Tahun Akademik: 2025/2026

✨ Fitur
- 🎯 Mode Adaptif - Sistem otomatis sesuaikan kesulitan
- 📝 Mode Manual - User pilih level sendiri
- 📚 150 Soal - Matematika & Pengetahuan Umum
- 💯 Sistem Poin - 10/20/30 berdasarkan tingkat kesulitan
- 📊 Statistik Real-time - Skor, akurasi, grade
- 💾 Riwayat Tersimpan - Per user

🛠️ Teknologi
- Java (JDK 11+)
- OOP: Inheritance, Polymorphism, Encapsulation, Abstraction
- Design Pattern: MVC
- Data Structure: ArrayList, HashMap

📦 Instalasi
Clone repository
git clone https://github.com/dedehermawan-code/adaptive-learning-quiz-system.git
cd adaptive-learning-quiz-system
Compile: javac *.java
Jalankan: java Main

🎮 Cara Pakai
1. Masukkan nama
2. Pilih menu:
   - [1] Mulai Kuis
   - [2] Lihat Riwayat
   - [3] Help & Tutorial
   - [4] Keluar
3. Jawab soal dengan A/B/C/D
4. Lihat hasil dan grade

📁 Struktur File
adaptive-learning-quiz-system/
├── Main.java                      # Entry point
├── ControllerKuis.java            # Main controller
├── Soal.java                      # Abstract parent class
├── SoalMatematika.java            # Child class
├── SoalPengetahuanUmum.java       # Child class
├── soal_matematika.txt            # Bank soal (75)
├── soal_pengetahuan_umum.txt      # Bank soal (75)
├── help.txt                       # User guide
└── riwayat.txt                    # Auto-generated
```

🧠 Algoritma Adaptive
- Naik Level: 3 jawaban benar berturut-turut
- Turun Level: Akurasi < 40% (5 soal terakhir)
- Distribusi Soal:
  - Level Mudah: 70% mudah, 20% sedang, 10% sulit
  - Level Sedang: 20% mudah, 60% sedang, 20% sulit
  - Level Sulit: 10% mudah, 30% sedang, 60% sulit

📊 Grading
| Akurasi | Grade |
|---------|-------|
| ≥ 90%   | A - Excellent! |
| ≥ 80%   | B - Very Good! |
| ≥ 70%   | C - Good! |
| ≥ 60%   | D - Fair |
| < 60%   | E - Need Improvement |

🔮 Future Plans
- GUI dengan JavaFX
- Database integration
- Multi-user support
- Timer per soal
- Leaderboard system

📄 License
Project akademik untuk keperluan pembelajaran. Boleh digunakan sebagai referensi dengan proper attribution.

👨‍💻 Contact
Dede Hermawan  
GitHub: [@dedehermawan-code](https://github.com/dedehermawan-code)

⭐Star repository ini jika bermanfaat!
