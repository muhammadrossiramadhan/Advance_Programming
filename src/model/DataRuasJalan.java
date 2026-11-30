package model;

import exception.DataTidakValidException;

/**
 * Penyedia dummy data ruas jalan, perempatan, dan skenario pengujian kepadatan
 * untuk simulasi jaringan jalan perkotaan (Role 3: System Analyst & Data Engineer).
 */
public final class DataRuasJalan {
    public static final String[] URUTAN_KODE_JALUR = {
        "A-B", "B-C", "C-D", "B-E", "E-D", "A-C"
    };

    public static final int KAPASITAS_DEFAULT = 100;
    public static final int KENDARAAN_NORMAL_DEFAULT = 20;

    private DataRuasJalan() {
    }

    /**
     * Membuat instance PetaKota baru yang sudah terisi data dummy default.
     */
    public static PetaKota buatPetaDefault() throws DataTidakValidException {
        PetaKota peta = new PetaKota();
        isiPetaDefault(peta);
        return peta;
    }

    /**
     * Mengisi objek PetaKota dengan 5 perempatan (A-E) dan 6 ruas jalan terarah.
     */
    public static void isiPetaDefault(PetaKota peta) throws DataTidakValidException {
        if (peta == null) {
            throw new DataTidakValidException("Objek PetaKota tidak boleh null saat inisialisasi data!");
        }

        Perempatan a = new Perempatan("A", "Jl. Merdeka");
        Perempatan b = new Perempatan("B", "Jl. Basuki Rahmat");
        Perempatan c = new Perempatan("C", "Jl. Kawi");
        Perempatan d = new Perempatan("D", "Jl. Ijen");
        Perempatan e = new Perempatan("E", "Jl. Semeru");

        peta.tambahPerempatan(a);
        peta.tambahPerempatan(b);
        peta.tambahPerempatan(c);
        peta.tambahPerempatan(d);
        peta.tambahPerempatan(e);

        peta.tambahJalur(new Jalur("A-B", a, b, 3.0, KAPASITAS_DEFAULT));
        peta.tambahJalur(new Jalur("B-C", b, c, 4.0, KAPASITAS_DEFAULT));
        peta.tambahJalur(new Jalur("C-D", c, d, 2.0, KAPASITAS_DEFAULT));
        peta.tambahJalur(new Jalur("B-E", b, e, 5.0, KAPASITAS_DEFAULT));
        peta.tambahJalur(new Jalur("E-D", e, d, 4.0, KAPASITAS_DEFAULT));
        peta.tambahJalur(new Jalur("A-C", a, c, 11.0, KAPASITAS_DEFAULT));
    }

    /**
     * Mengatur semua ruas jalan ke kondisi lancar default (20 kendaraan).
     */
    public static void terapkanSkenarioSemuaLancar(PetaKota peta) throws DataTidakValidException {
        if (peta == null) {
            throw new DataTidakValidException("Objek PetaKota tidak boleh null!");
        }
        for (Jalur jalur : peta.getSemuaJalur().values()) {
            jalur.setJumlahKendaraan(KENDARAAN_NORMAL_DEFAULT);
        }
    }

    /**
     * Menerapkan skenario uji pada satu ruas jalan target sementara ruas lain diset lancar.
     */
    public static void terapkanSkenarioKepadatan(PetaKota peta, String kodeJalurTarget, int jumlahKendaraan)
            throws DataTidakValidException {
        terapkanSkenarioSemuaLancar(peta);
        Jalur target = peta.cariJalur(kodeJalurTarget);
        target.setJumlahKendaraan(jumlahKendaraan);
    }

    /**
     * Skenario uji jam sibuk: beberapa ruas utama mengalami peningkatan volume secara bersamaan.
     */
    public static void terapkanSkenarioJamSibuk(PetaKota peta) throws DataTidakValidException {
        terapkanSkenarioSemuaLancar(peta);
        peta.cariJalur("A-B").setJumlahKendaraan(65);  // RAMAI (65%)
        peta.cariJalur("B-C").setJumlahKendaraan(115); // MACET (115%)
        peta.cariJalur("C-D").setJumlahKendaraan(80);  // PADAT (80%)
        peta.cariJalur("B-E").setJumlahKendaraan(40);  // LANCAR (40%)
        peta.cariJalur("E-D").setJumlahKendaraan(35);  // LANCAR (35%)
        peta.cariJalur("A-C").setJumlahKendaraan(30);  // LANCAR (30%)
    }

    /**
     * Menghasilkan tabel ringkasan teks kondisi seluruh ruas jalan beserta rasio dan bobot efektifnya.
     */
    public static String formatRingkasanDataJalan(PetaKota peta) throws DataTidakValidException {
        if (peta == null) {
            throw new DataTidakValidException("Objek PetaKota tidak boleh null!");
        }
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-6s | %-18s | %-6s | %-10s | %-7s | %-7s | %-6s%n",
                "Jalur", "Rute", "Normal", "Kendaraan", "Rasio", "Status", "Bobot"));
        sb.append("----------------------------------------------------------------------------")
          .append(System.lineSeparator());

        for (String kode : URUTAN_KODE_JALUR) {
            Jalur j = peta.cariJalur(kode);
            KondisiJalan kondisi = j.cekKondisi();
            double persen = AnalisisKepadatan.hitungPersentase(j);
            double bobot = AnalisisKepadatan.hitungBobotEfektif(j);
            String segmen = j.getDari().getKode() + " -> " + j.getKe().getKode();

            sb.append(String.format("%-6s | %-18s | %-6.1f | %3d / %-4d | %5.1f%% | %-7s | %-6.1f%n",
                    j.getKodeJalur(),
                    segmen,
                    j.getWaktuNormal(),
                    j.getJumlahKendaraan(),
                    j.getKapasitasMaksimal(),
                    persen,
                    kondisi.name(),
                    bobot));
        }

        double rataRata = AnalisisKepadatan.hitungRataRataRasioKota(peta) * 100.0;
        Jalur terpadat = AnalisisKepadatan.cariJalurTerpadat(peta);
        sb.append("----------------------------------------------------------------------------")
          .append(System.lineSeparator());
        sb.append(String.format("Rata-rata kepadatan kota : %.1f%%%n", rataRata));
        if (terpadat != null) {
            sb.append(String.format("Ruas jalan terpadat      : %s (%.1f%% - %s)%n",
                    terpadat.getKodeJalur(),
                    terpadat.hitungRasioKepadatan() * 100.0,
                    terpadat.cekKondisi().name()));
        }
        return sb.toString();
    }
}
