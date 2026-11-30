package model;

import exception.DataTidakValidException;
import java.util.Collection;

/**
 * Kelas utilitas analisis kepadatan lalu lintas (Role 3: System Analyst & Data Engineer).
 * Menyediakan konstanta ambang batas kepadatan, perhitungan rasio, penentuan status
 * KondisiJalan, bobot efektif, serta statistik kepadatan jaringan jalan.
 */
public final class AnalisisKepadatan {
    public static final double BATAS_LANCAR = 0.50;
    public static final double BATAS_RAMAI = 0.75;
    public static final double BATAS_PADAT = 1.00;

    private AnalisisKepadatan() {
    }

    /**
     * Menghitung rasio kepadatan = jumlahKendaraan / kapasitasMaksimal.
     *
     * @param jumlahKendaraan   Jumlah kendaraan saat ini (>= 0)
     * @param kapasitasMaksimal Kapasitas maksimal ruas jalan (> 0)
     * @return Nilai rasio kepadatan dalam bentuk desimal (misal 0.85 untuk 85%)
     * @throws DataTidakValidException jika input negatif atau kapasitas <= 0
     */
    public static double hitungRasio(int jumlahKendaraan, int kapasitasMaksimal)
            throws DataTidakValidException {
        if (kapasitasMaksimal <= 0) {
            throw new DataTidakValidException("Kapasitas maksimal ruas jalan harus lebih dari 0!");
        }
        if (jumlahKendaraan < 0) {
            throw new DataTidakValidException("Jumlah kendaraan tidak boleh negatif (" + jumlahKendaraan + ")!");
        }
        return (double) jumlahKendaraan / kapasitasMaksimal;
    }

    /**
     * Mengonversi rasio kepadatan suatu jalur menjadi persentase (0.0 - 100.0+).
     */
    public static double hitungPersentase(Jalur jalur) throws DataTidakValidException {
        if (jalur == null) {
            throw new DataTidakValidException("Objek jalur tidak boleh null!");
        }
        return jalur.hitungRasioKepadatan() * 100.0;
    }

    /**
     * Menentukan kategori KondisiJalan berdasarkan nilai rasio kepadatan:
     * - < 0.50  : LANCAR (pengali 1.0x)
     * - < 0.75  : RAMAI  (pengali 1.5x)
     * - < 1.00  : PADAT  (pengali 2.0x)
     * - >= 1.00 : MACET  (pengali 3.0x)
     */
    public static KondisiJalan tentukanKondisi(double rasio) {
        if (rasio < BATAS_LANCAR) {
            return KondisiJalan.LANCAR;
        } else if (rasio < BATAS_RAMAI) {
            return KondisiJalan.RAMAI;
        } else if (rasio < BATAS_PADAT) {
            return KondisiJalan.PADAT;
        } else {
            return KondisiJalan.MACET;
        }
    }

    /**
     * Menghitung bobot waktu tempuh efektif (waktuNormal * pengaliMacet).
     */
    public static double hitungBobotEfektif(Jalur jalur) throws DataTidakValidException {
        if (jalur == null) {
            throw new DataTidakValidException("Objek jalur tidak boleh null!");
        }
        return jalur.getWaktuNormal() * jalur.cekKondisi().getPengaliMacet();
    }

    /**
     * Menghitung rata-rata rasio kepadatan seluruh ruas jalan pada PetaKota.
     */
    public static double hitungRataRataRasioKota(PetaKota peta) throws DataTidakValidException {
        if (peta == null) {
            throw new DataTidakValidException("Objek PetaKota tidak boleh null!");
        }
        Collection<Jalur> semuaJalur = peta.getSemuaJalur().values();
        if (semuaJalur.isEmpty()) {
            return 0.0;
        }
        double totalRasio = 0.0;
        for (Jalur jalur : semuaJalur) {
            totalRasio += jalur.hitungRasioKepadatan();
        }
        return totalRasio / semuaJalur.size();
    }

    /**
     * Mencari ruas jalan dengan rasio kepadatan tertinggi pada PetaKota.
     */
    public static Jalur cariJalurTerpadat(PetaKota peta) throws DataTidakValidException {
        if (peta == null) {
            throw new DataTidakValidException("Objek PetaKota tidak boleh null!");
        }
        Jalur terpadat = null;
        double rasioMaks = -1.0;
        for (Jalur jalur : peta.getSemuaJalur().values()) {
            double rasio = jalur.hitungRasioKepadatan();
            if (rasio > rasioMaks) {
                rasioMaks = rasio;
                terpadat = jalur;
            }
        }
        return terpadat;
    }

    /**
     * Mengembalikan keterangan ambang batas kepadatan dalam format teks ringkas.
     */
    public static String getDeskripsiAmbangBatas() {
        return String.format(
            "LANCAR (< %.0f%%, 1.0x) | RAMAI (%.0f%%-%.0f%%, 1.5x) | PADAT (%.0f%%-%.0f%%, 2.0x) | MACET (>= %.0f%%, 3.0x)",
            BATAS_LANCAR * 100,
            BATAS_LANCAR * 100, (BATAS_RAMAI * 100) - 1,
            BATAS_RAMAI * 100, (BATAS_PADAT * 100) - 1,
            BATAS_PADAT * 100
        );
    }
}
