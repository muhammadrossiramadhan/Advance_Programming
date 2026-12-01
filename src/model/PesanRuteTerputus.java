package model;

import exception.DataTidakValidException;
import java.awt.Color;

/**
 * Representasi pesan rambu ketika tidak ditemukan jalur penghubung
 * dari titik Asal ke Tujuan (atau saat Asal sama dengan Tujuan)
 * pada mode Dynamic Destinasi & Editor Peta v2.
 */
public class PesanRuteTerputus extends PesanRambu {

    private static final Color WARNA_MERAH_GELAP = new Color(185, 28, 28);
    private static final String HEX_MERAH_GELAP = "#B91C1C";

    private final String kodeAsal;
    private final String kodeTujuan;
    private final String alasan;

    public PesanRuteTerputus(String kodeAsal, String kodeTujuan, String modeAlgoritma, String alasan)
            throws DataTidakValidException {
        super(normalisasiKode(kodeAsal) + "->" + normalisasiKode(kodeTujuan), modeAlgoritma, null, false);
        if (kodeAsal == null || kodeAsal.trim().isEmpty()
                || kodeTujuan == null || kodeTujuan.trim().isEmpty()) {
            throw new DataTidakValidException("Kode asal dan tujuan tidak boleh kosong!");
        }
        this.kodeAsal = kodeAsal.trim();
        this.kodeTujuan = kodeTujuan.trim();
        this.alasan = (alasan == null || alasan.trim().isEmpty())
                ? "Tidak ada jalur yang menghubungkan " + this.kodeAsal + " ke " + this.kodeTujuan + "."
                : alasan.trim();
    }

    private static String normalisasiKode(String kode) {
        return (kode == null || kode.trim().isEmpty()) ? "?" : kode.trim();
    }

    public String getAlasan() {
        return alasan;
    }

    @Override
    public String getKodeAsal() {
        return kodeAsal;
    }

    @Override
    public String getKodeTujuan() {
        return kodeTujuan;
    }

    @Override
    public String getPesanTeks() {
        return "<html><center>RUTE TIDAK TERSEDIA (" + kodeAsal + " -> " + kodeTujuan + ")<br>"
                + alasan + "</center></html>";
    }

    @Override
    public String getPesanTerminal() {
        return "TIDAK ADA JALUR " + kodeAsal + " -> " + kodeTujuan + " (" + getModeAlgoritma() + ")";
    }

    @Override
    public Color getWarnaLampu() {
        return WARNA_MERAH_GELAP;
    }

    @Override
    public String getKodeWarnaHex() {
        return HEX_MERAH_GELAP;
    }

    @Override
    public String getTingkatUrgensi() {
        return "TERPUTUS";
    }

    @Override
    public String getRekomendasiTindakan() {
        return alasan + " Periksa koneksi jalur pada tab Editor Peta atau pilih destinasi lain.";
    }
}
