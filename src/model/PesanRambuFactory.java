package model;

import exception.DataTidakValidException;
import exception.SistemRambuException;
import java.util.LinkedList;

/**
 * Creational Design Pattern: Factory Pattern.
 * Bertanggung jawab membuat objek konkret turunan PesanRambu secara terpusat
 * berdasarkan status KondisiJalan, hasil rute dinamis, maupun event sistem peta
 * tanpa mengekspos logika instansiasi langsung ke UI atau modul lain.
 */
public class PesanRambuFactory {

    /**
     * Private constructor untuk mencegah instansiasi class factory statis.
     */
    private PesanRambuFactory() {
    }

    /**
     * Membuat objek turunan PesanRambu berdasarkan kondisi jalan.
     *
     * @param kondisi Kondisi lalu lintas jalan (LANCAR, RAMAI, PADAT, MACET)
     * @param kodeJalur Kode jalur yang diperiksa (contoh: "B-C")
     * @param modeAlgoritma Mode pemilihan jalur yang aktif ("TERCEPAT" atau "TERPENDEK")
     * @param rute Daftar perempatan rute hasil kalkulasi algoritma
     * @return Objek PesanRambu konkret (PesanLancar, PesanRamai, PesanPadat, atau PesanMacet)
     * @throws SistemRambuException jika parameter kondisi, kode, atau rute tidak valid
     */
    public static PesanRambu buatPesan(KondisiJalan kondisi, String kodeJalur,
                                       String modeAlgoritma, LinkedList<Perempatan> rute)
            throws SistemRambuException {

        if (kondisi == null) {
            throw new DataTidakValidException("Kondisi jalan tidak boleh null saat membuat pesan rambu!");
        }
        if (kodeJalur == null || kodeJalur.trim().isEmpty()) {
            throw new DataTidakValidException("Kode jalur pada pesan rambu tidak boleh kosong!");
        }
        if (rute == null || rute.isEmpty()) {
            throw new DataTidakValidException("Rute perempatan tidak boleh kosong!");
        }

        switch (kondisi) {
            case LANCAR:
                return new PesanLancar(kodeJalur, modeAlgoritma, rute);
            case RAMAI:
                return new PesanRamai(kodeJalur, modeAlgoritma, rute);
            case PADAT:
                return new PesanPadat(kodeJalur, modeAlgoritma, rute);
            case MACET:
                return new PesanMacet(kodeJalur, modeAlgoritma, rute);
            default:
                throw new DataTidakValidException("Kondisi jalan '" + kondisi + "' belum didukung oleh sistem pesan rambu!");
        }
    }

    /**
     * Overload helper: Membuat PesanRambu langsung dari objek Jalur.
     *
     * @param jalur Objek Jalur yang sedang disimulasikan
     * @param modeAlgoritma Mode algoritma yang sedang aktif
     * @param rute Rute hasil kalkulasi
     * @return Objek PesanRambu konkret
     * @throws SistemRambuException jika objek jalur null atau data rute tidak valid
     */
    public static PesanRambu buatPesan(Jalur jalur, String modeAlgoritma, LinkedList<Perempatan> rute)
            throws SistemRambuException {
        if (jalur == null) {
            throw new DataTidakValidException("Objek jalur tidak boleh null!");
        }
        return buatPesan(jalur.cekKondisi(), jalur.getKodeJalur(), modeAlgoritma, rute);
    }

    /**
     * Membuat PesanRambu secara otomatis berdasarkan kondisi terburuk di sepanjang
     * rute dinamis (mendukung pasangan Asal -> Tujuan bebas pada v2).
     *
     * @param peta Objek PetaKota tempat jalur-jalur terdaftar
     * @param modeAlgoritma Mode algoritma yang aktif ("TERCEPAT" atau "TERPENDEK")
     * @param rute Rute hasil pencarian Dijkstra (minimal 2 perempatan)
     * @return Objek PesanRambu konkret sesuai segmen dengan kondisi terpadat di rute
     * @throws SistemRambuException jika peta null, rute tidak valid, atau jalur tidak ditemukan
     */
    public static PesanRambu buatPesanUntukRute(PetaKota peta, String modeAlgoritma, LinkedList<Perempatan> rute)
            throws SistemRambuException {
        if (peta == null) {
            throw new DataTidakValidException("Objek peta kota tidak boleh null!");
        }
        if (rute == null || rute.size() < 2) {
            throw new DataTidakValidException("Rute dinamis minimal harus terdiri dari perempatan asal dan tujuan!");
        }

        KondisiJalan kondisiTerburuk = KondisiJalan.LANCAR;
        String kodeJalurKritis = rute.get(0).getKode() + "-" + rute.get(1).getKode();

        for (int i = 0; i < rute.size() - 1; i++) {
            String kodeSegmen = rute.get(i).getKode() + "-" + rute.get(i + 1).getKode();
            Jalur segmen = peta.cariJalur(kodeSegmen);
            KondisiJalan kondisiSegmen = segmen.cekKondisi();
            if (kondisiSegmen.getPengaliMacet() > kondisiTerburuk.getPengaliMacet()) {
                kondisiTerburuk = kondisiSegmen;
                kodeJalurKritis = kodeSegmen;
            }
        }

        return buatPesan(kondisiTerburuk, kodeJalurKritis, modeAlgoritma, rute);
    }

    /**
     * Membuat PesanRambu khusus untuk kondisi rute terputus atau asal sama dengan tujuan.
     *
     * @param kodeAsal Kode perempatan asal
     * @param kodeTujuan Kode perempatan tujuan
     * @param modeAlgoritma Mode algoritma yang aktif
     * @param alasan Penjelasan penyebab rute tidak tersedia
     * @return Objek PesanRuteTerputus
     * @throws SistemRambuException jika parameter asal/tujuan tidak valid
     */
    public static PesanRambu buatPesanRuteTerputus(String kodeAsal, String kodeTujuan,
                                                   String modeAlgoritma, String alasan)
            throws SistemRambuException {
        return new PesanRuteTerputus(kodeAsal, kodeTujuan, modeAlgoritma, alasan);
    }

    /**
     * Membuat PesanRambu khusus untuk mencatat pembaruan topologi graf dari Editor Peta.
     *
     * @param aktivitas Deskripsi operasi CRUD atau reset peta
     * @param modeAlgoritma Mode algoritma yang aktif
     * @param ruteReferensi Rute referensi saat ini (boleh null/kosong)
     * @return Objek PesanSistemPeta
     * @throws SistemRambuException jika deskripsi aktivitas kosong
     */
    public static PesanRambu buatPesanSistemPeta(String aktivitas, String modeAlgoritma,
                                                 LinkedList<Perempatan> ruteReferensi)
            throws SistemRambuException {
        return new PesanSistemPeta(aktivitas, modeAlgoritma, ruteReferensi);
    }
}
