package com.example.data

object LabContent {
    const val SCHOOL_NAME = "SMPN 3 Balung"
    const val GRADE_PHASE = "SMP / Kelas VII / Fase D"
    const val SUBJECT = "Kokurikuler Lintas Mapel: IPA, Matematika, Bahasa Indonesia, Informatika"
    const val TOPIC = "Pengolahan Sampah"
    const val DURATION = "4 JP (± 40 menit/JP)"

    val CLASS_OPTIONS = listOf("VII-A", "VII-B", "VII-C", "VII-D", "VII-E", "VII-F", "VII-G", "VII-H")

    val OBJECTIVES = listOf(
        "Mengklasifikasikan jenis sampah (hijau, cokelat, anorganik) dan menyusun algoritma pemilahan serta pembuatan kompos (IPA & Informatika).",
        "Menganalisis pengaruh rasio bahan C:N, kelembapan, dan pengadukan terhadap suhu, waktu matang, dan massa kompos melalui Lab Maya serta menghitung rasio campurannya (IPA & Matematika).",
        "Merancang komposter sederhana yang sesuai bagi masyarakat petani dan pedagang serta menyusun langkah prosedurnya secara runtut (Rekayasa STEM & Bahasa Indonesia)."
    )

    val STAGES = listOf(
        StageInfo(
            id = 0,
            shortTitle = "0. Identitas",
            badgeName = "Rekrut Detektif",
            mascotMessage = "Selamat datang, Detektif Muda SMPN 3 Balung! Isi identitasmu dulu ya, lalu kita pecahkan misteri sampah organik petani dan pedagang!"
        ),
        StageInfo(
            id = 1,
            shortTitle = "1. Masalah",
            badgeName = "Penyelidik Lapangan",
            mascotMessage = "Amati masalah tumpukan sayur pedagang & jerami petani. Mengapa sayur di plastik tertutup cepat berbau busuk?"
        ),
        StageInfo(
            id = 2,
            shortTitle = "2. Konsep",
            badgeName = "Ahli Pemilah",
            mascotMessage = "Pelajari 3 tab konsep sains lalu pilah 6 temuan sampah dan susun algoritma pengomposannya!"
        ),
        StageInfo(
            id = 3,
            shortTitle = "3. Lab Maya",
            badgeName = "Ilmuwan Lab Maya",
            mascotMessage = "Uji variabel di Lab Maya 42 hari! Rekam minimal 3 percobaan berbeda ke tabel untuk menemukan rumus kompos terbaik."
        ),
        StageInfo(
            id = 4,
            shortTitle = "4. Olah Data",
            badgeName = "Matematikawan Kompos",
            mascotMessage = "Lihat grafik otomatis dari datamu! Hitung rasio paling sederhana, persentase penyusutan massa, dan kebutuhan bahan petani."
        ),
        StageInfo(
            id = 5,
            shortTitle = "5. Rancang",
            badgeName = "Insinyur Eco-Tech",
            mascotMessage = "Rancang komposter sederhana yang murah dan efektif! Hati-hati memilih sistem aerasi agar tidak anaerob."
        ),
        StageInfo(
            id = 6,
            shortTitle = "6. Simpulkan",
            badgeName = "Pemikir Reflektif",
            mascotMessage = "Bandingkan hasil Lab Maya dengan hipotesis awalmu di Misi 1 dan kaitkan dengan masyarakat Balung."
        ),
        StageInfo(
            id = 7,
            shortTitle = "7. Evaluasi",
            badgeName = "Master Detektif",
            mascotMessage = "Selesaikan 5 soal tantangan lintas mapel! Gunakan petunjuk bertingkat jika ragu, lalu periksa nilaimu."
        ),
        StageInfo(
            id = 8,
            shortTitle = "8. Rekap PDF",
            badgeName = "Sertifikat Selesai",
            mascotMessage = "Hebat! Periksa kelengkapan seluruh misi lalu simpan atau bagikan Laporan LKPD PDF untuk dikumpulkan ke guru."
        )
    )

    val M1_PROBLEM_OPTIONS = listOf(
        "A" to "A. Karena kekurangan oksigen dan terlalu basah sehingga terjadi pembusukan anaerob yang menghasilkan gas berbau.",
        "B" to "B. Karena sayuran tidak terkena sinar matahari langsung untuk berfotosintesis.",
        "C" to "C. Karena bakteri pengurai tidak bisa hidup di sisa sayuran hijau yang segar."
    )

    val VAR_BEBAS_OPTIONS = listOf(
        "Massa bahan cokelat/hijau, kelembapan (%), dan frekuensi pengadukan",
        "Suhu puncak kompos, lama matang, dan massa kompos akhir",
        "Total massa awal 10 kg dan volume wadah komposter 25 L"
    )

    val VAR_TERIKAT_OPTIONS = listOf(
        "Total massa awal 10 kg dan suhu lingkungan 28°C",
        "Suhu puncak (°C), waktu pematangan (hari), massa akhir (kg), dan status kompos",
        "Frekuensi pengadukan per minggu dan kelembapan tumpukan"
    )

    val REFLECTION_OPTIONS = listOf(
        "Sangat Siap (Siap langsung mempraktikkan bersama keluarga/kelompok)" to
            "Sangat Siap — Saya memahami caranya dan siap mempraktikkan di rumah/sekolah.",
        "Cukup Siap (Perlu pendampingan awal guru/orang tua)" to
            "Cukup Siap — Saya paham konsepnya, tinggal berlatih menyiapkan alatnya.",
        "Masih Belajar (Ingin mengulang simulasi agar lebih mahir)" to
            "Masih Belajar — Saya perlu meninjau ulang materi rasio dan kelembapan."
    )

    val SORTING_ITEMS = listOf(
        SortingItem("s1", "Sisa sayur kangkung, sawi, & kol layu dari pedagang pasar", WasteBin.HIJAU, "Sayuran segar/layu kaya nitrogen dan berkadar air tinggi."),
        SortingItem("s2", "Jerami padi & daun mangga kering dari lahan petani", WasteBin.COKELAT, "Daun/jerami kering berwarna cokelat, kaya karbon, dan berongga."),
        SortingItem("s3", "Botol plastik air mineral & kantong kresek pembungkus", WasteBin.ANORGANIK, "Plastik adalah polimer sintetis yang tidak bisa diurai mikroba komposter."),
        SortingItem("s4", "Kulit pisang & potongan pepaya busuk", WasteBin.HIJAU, "Sisa buah-buahan lembap termasuk bahan organik hijau (kaya N)."),
        SortingItem("s5", "Sekam padi kering & sobekan kardus polos tanpa plastik", WasteBin.COKELAT, "Sekam & kardus polos kering mengandung selulosa tinggi (sumber karbon)."),
        SortingItem("s6", "Baterai bekas senter & pecahan kaca", WasteBin.ANORGANIK, "Baterai mengandung logam berat (B3) dan kaca berbahaya bagi tanah.")
    )

    val ALGO_STEPS_CORRECT = listOf(
        AlgoStep("a1", 1, "Pilah sampah organik dari plastik/B3, lalu cacah bahan berukuran ± 2–4 cm."),
        AlgoStep("a2", 2, "Campurkan bahan cokelat (karbon) dan bahan hijau (nitrogen) hingga rasio C:N seimbang."),
        AlgoStep("a3", 3, "Atur kelembapan tumpukan sekitar 45%–60% (lembap seperti spons diperas, tidak becek)."),
        AlgoStep("a4", 4, "Aduk tumpukan 2–3 kali seminggu agar pasokan oksigen (aerasi) merata ke seluruh bagian."),
        AlgoStep("a5", 5, "Panen kompos setelah suhu turun ke ±28–30°C, berwarna cokelat kehitaman, gembur, dan berbau tanah.")
    )

    val EVAL_QUESTIONS = listOf(
        EvalQuestion(
            id = "q1",
            mapel = "IPA",
            question = "Seorang siswa mencampur sisa sayur pasar tanpa menambahkan daun kering lalu menutup rapat ember tanpa lubang udara. Seminggu kemudian komposter berbau busuk tajam. Penyebab ilmiahnya adalah...",
            options = listOf(
                "A. Proses berlangsung secara anaerob karena kekurangan O₂ dan kelebihan air/nitrogen sehingga muncul gas berbau seperti amonia.",
                "B. Sisa sayur kekurangan sinar matahari sehingga tidak dapat melakukan fotosintesis.",
                "C. Suhu di dalam ember terlalu tinggi melebihi 90°C sehingga sayuran terbakar.",
                "D. Bakteri pengurai mati karena tidak ada campuran plastik di dalam ember."
            ),
            correctIndex = 0,
            hint1 = "Ingat perbedaan proses aerob (cukup oksigen) dan anaerob (kurang oksigen).",
            hint2 = "Sisa sayur sangat basah & tinggi N; tanpa rongga udara dan pengadukan, mikroba anaerob mendominasi dan menghasilkan bau.",
            explanation = "Pembusukan tanpa pasokan oksigen (anaerob) dan rasio C:N terlalu rendah memicu timbulnya gas amonia (NH₃) dan hidrogen sulfida (H₂S) yang berbau busuk."
        ),
        EvalQuestion(
            id = "q2",
            mapel = "IPA",
            question = "Mengapa pada hari ke-4 hingga ke-8 pengomposan aerobik yang sehat, suhu tumpukan dapat naik hingga sekitar 50–58°C (fase termofilik)?",
            options = listOf(
                "A. Karena wadah ember menyerap panas matahari secara berlebihan.",
                "B. Karena aktivitas respirasi mikroorganisme pengurai yang sangat aktif melepaskan energi panas, sekaligus membantu membunuh bibit penyakit.",
                "C. Karena reaksi pembakaran kimia akibat bercampurnya plastik dan air.",
                "D. Karena pengadukan terlalu sering memanaskan dinding ember."
            ),
            correctIndex = 1,
            hint1 = "Mikroorganisme adalah makhluk hidup yang bernapas (respirasi) saat menguraikan makanan.",
            hint2 = "Fase termofilik justru menandakan mikroba bekerja optimal dan suhu hangatnya bermanfaat memusnahkan patogen serta biji gulma.",
            explanation = "Mikroba pengurai melepaskan energi panas saat menguraikan senyawa organik secara aerobik. Panas 45–60°C efektif mematikan patogen dan biji gulma."
        ),
        EvalQuestion(
            id = "q3",
            mapel = "Matematika",
            question = "Dari 20 kg campuran sampah organik awal, setelah matang diperoleh 8 kg kompos gembur. Berapa persentase penyusutan massa kompos tersebut?",
            options = listOf("A. 40%", "B. 50%", "C. 60%", "D. 80%"),
            correctIndex = 2,
            hint1 = "Hitung dahulu selisih penyusutannya: Massa awal − Massa akhir.",
            hint2 = "Penyusutan = (20 − 8) = 12 kg. Persentase = (12 / 20) × 100%.",
            explanation = "Massa berkurang sebesar 20 − 8 = 12 kg (menguap sebagai CO₂ dan uap air). Jadi penyusutan = (12 / 20) × 100% = 60%."
        ),
        EvalQuestion(
            id = "q4",
            mapel = "Informatika",
            question = "Dalam logika algoritma perawatan komposter: JIKA kompos terasa kering seperti debu dan suhunya tidak kunjung naik, MAKA tindakan yang tepat adalah...",
            options = listOf(
                "A. Menambahkan lebih banyak plastik cacah agar panas terjaga.",
                "B. Menyiram/menyemprot air secukupnya hingga lembap (45–60%) dan menambah sedikit bahan hijau.",
                "C. Menjemur komposter di bawah terik matahari agar makin kering.",
                "D. Menghentikan seluruh pengadukan selama 3 bulan."
            ),
            correctIndex = 1,
            hint1 = "Mikroba membutuhkan air agar enzim pencernanya dapat bekerja.",
            hint2 = "Jika kondisi input 'terlalu kering', cabang aksi harus menaikkan kelembapan ke rentang 45–60%.",
            explanation = "Sesuai logika percabangan JIKA–MAKA, kondisi terlalu kering menghambat metabolisme mikroba sehingga harus diatasi dengan membasahi secukupnya hingga lembap."
        ),
        EvalQuestion(
            id = "q5",
            mapel = "Bahasa Indonesia",
            question = "Manakah kalimat langkah teks prosedur pembuatan kompos yang paling efektif, jelas, dan menggunakan kata kerja imperatif (perintah) yang tepat?",
            options = listOf(
                "A. Sebaiknya kita mungkin bisa mencoba memasukkan daun jika kita sedang sempat.",
                "B. Mengapa kompos harus dicacah supaya cepat hancur oleh bakteri?",
                "C. Cacahlah sisa sayuran dan daun kering berukuran ± 2–4 cm, lalu campurkan secara merata di dalam ember berventilasi.",
                "D. Komposter adalah alat yang bagus dan warnanya hijau cerah."
            ),
            correctIndex = 2,
            hint1 = "Ciri teks prosedur adalah menggunakan kalimat perintah (imperatif) dan ukuran yang jelas.",
            hint2 = "Cari kalimat yang diawali kata kerja perintah langsung serta mencantumkan ukuran spesifik.",
            explanation = "Kalimat C menggunakan kata kerja perintah ('Cacahlah', 'campurkan') serta ukuran yang jelas (± 2–4 cm), sesuai kaidah teks prosedur."
        )
    )

    val HINTS = mapOf(
        "m1" to listOf(
            "Petunjuk 1: Sisa sayur yang basah dan dibungkus plastik rapat tidak mendapatkan aliran udara (oksigen).",
            "Petunjuk 2: Penguraian tanpa oksigen disebut proses anaerob—mikroba anaerob menghasilkan gas berbau busuk."
        ),
        "sort" to listOf(
            "Petunjuk 1: Bahan Hijau = sisa tanaman/buah segar yang lembap. Bahan Cokelat = bahan kering berserat kayu/kertas.",
            "Petunjuk 2: Plastik, kaca, dan baterai tidak dapat diurai di komposter sehingga harus masuk kategori Anorganik & B3."
        ),
        "algo" to listOf(
            "Petunjuk 1: Sebelum mencampur bahan, kita wajib memisahkan sampah berbahaya/plastik dan mengecilkan ukurannya.",
            "Petunjuk 2: Urutan logisnya: Pilah & Cacah → Campur Cokelat+Hijau → Atur Kelembapan → Aduk Rutin → Panen saat Suhu Turun."
        ),
        "math1" to listOf(
            "Petunjuk 1: Bagi kedua bilangan (Massa Cokelat dan Massa Hijau) dengan faktor persekutuan terbesarnya agar menjadi bilangan bulat sederhana.",
            "Petunjuk 2: Contoh jika Cokelat = 2,5 kg dan Hijau = 7,5 kg, bagi keduanya dengan 2,5 sehingga menjadi 1 : 3."
        ),
        "math2" to listOf(
            "Petunjuk 1: Kurangkan massa awal (10,0 kg) dengan massa akhir kompos, lalu bagi dengan 10,0 kg.",
            "Petunjuk 2: Kalikan hasil pembagian itu dengan 100 untuk mendapatkan persen (%)."
        ),
        "math3" to listOf(
            "Petunjuk 1: Perbandingan Cokelat : Hijau = 1 : 3 artinya jumlah bahan cokelat adalah 1/3 dari jumlah bahan hijau.",
            "Petunjuk 2: Hitunglah 15 kg dibagi 3!"
        )
    )

    val REFERENCES = listOf(
        "Buku Teks IPA SMP/MTs Kelas VII Kurikulum Merdeka (Kemendikbudristek) — Materi Klasifikasi Makhluk Hidup, Perubahan Fisika/Kimia, & Ekologi/Pencemaran Lingkungan.",
        "Standar Nasional Indonesia (SNI 19-7030-2004) tentang Spesifikasi Kompos dari Sampah Organik Domestik — acuan rasio C:N, suhu fase termofilik, kadar air, dan ciri fisik kematangan kompos.",
        "Kementerian Lingkungan Hidup dan Kehutanan (KLHK) & Kementerian Pertanian RI — Panduan pengolahan sampah organik rumah tangga dan pembuatan kompos aerobik sederhana (metode ember aerasi/Takakura)."
    )

    fun getRankTitle(completionPercent: Int): String = when {
        completionPercent >= 90 -> "Profesor Detektif Sains"
        completionPercent >= 70 -> "Spesialis Bio-Kompos"
        completionPercent >= 40 -> "Analis Ekologi"
        else -> "Detektif Magang"
    }
}
