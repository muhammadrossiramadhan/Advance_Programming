package model;

import exception.DataTidakValidException;
import java.awt.Color;
import java.util.LinkedList;

/**
 * Representasi pesan informasi sistem saat terjadi operasi CRUD graf
 * (penambahan, pembaruan, penghapusan perempatan/jalur, atau reset peta).
 */
public class PesanSistemPeta extends PesanRambu {

    private static final Color WARNA_BIRU_SISTEM = new Color(37, 99, 235);
    private static final String HEX_BIRU_SISTEM = "#2563EB";

    private final String aktivitas;

    public PesanSistemPeta(String aktivitas, String modeAlgoritma, LinkedList<Perempatan> ruteReferensi)
            throws DataTidakValidException {
        super("SISTEM-PETA", modeAlgoritma, ruteReferensi, false);
        if (aktivitas == null || aktivitas.trim().isEmpty()) {
            throw new DataTidakValidException("Deskripsi aktivitas sistem peta tidak boleh kosong!");
        }
        this.aktivitas = aktivitas.trim();
    }

    public String getAktivitas() {
        return aktivitas;
    }

    @Override
    public String getPesanTeks() {
        return "<html><center>PEMBARUAN TOPOLOGI PETA (" + getModeAlgoritma() + ")<br>"
                + aktivitas + "</center></html>";
    }

    @Override
    public String getPesanTerminal() {
        return "SISTEM PETA (" + getModeAlgoritma() + "): " + aktivitas;
    }

    @Override
    public Color getWarnaLampu() {
        return WARNA_BIRU_SISTEM;
    }

    @Override
    public String getKodeWarnaHex() {
        return HEX_BIRU_SISTEM;
    }

    @Override
    public String getTingkatUrgensi() {
        return "SISTEM";
    }

    @Override
    public String getRekomendasiTindakan() {
        return aktivitas;
    }
}
