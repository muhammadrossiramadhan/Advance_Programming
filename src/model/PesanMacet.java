package model;

import exception.DataTidakValidException;
import java.awt.Color;
import java.util.LinkedList;

/**
 * Representasi pesan rambu ketika kondisi jalan MACET.
 * Menampilkan lampu merah peringatan bahaya dan menginstruksikan pengalihan arus lalu lintas.
 */
public class PesanMacet extends PesanRambu {

    private static final Color WARNA_MERAH = new Color(198, 40, 40);
    private static final String HEX_MERAH = "#C62828";

    public PesanMacet(String kodeJalur, String modeAlgoritma, LinkedList<Perempatan> rute)
            throws DataTidakValidException {
        super(kodeJalur, modeAlgoritma, rute);
    }

    private boolean isModeTerpendek() {
        return "TERPENDEK".equalsIgnoreCase(getModeAlgoritma());
    }

    @Override
    public String getPesanTeks() {
        if (isModeTerpendek()) {
            return "<html><center>JALUR " + getKodeJalur() + " MACET! (" + getModeAlgoritma() + ")<br>RUTE TERPENDEK TETAP: " + formatRute() + "</center></html>";
        }
        return "<html><center>JALUR " + getKodeJalur() + " MACET! (" + getModeAlgoritma() + ")<br>PENGALIHAN RUTE: " + formatRute() + "</center></html>";
    }

    @Override
    public String getPesanTerminal() {
        if (isModeTerpendek()) {
            return "JALUR " + getKodeJalur() + " MACET! (" + getModeAlgoritma() + ") | RUTE TERPENDEK TETAP: " + formatRute();
        }
        return "JALUR " + getKodeJalur() + " MACET! (" + getModeAlgoritma() + ") | PENGALIHAN RUTE: " + formatRute();
    }

    @Override
    public Color getWarnaLampu() {
        return WARNA_MERAH;
    }

    @Override
    public String getKodeWarnaHex() {
        return HEX_MERAH;
    }

    @Override
    public String getTingkatUrgensi() {
        return "MACET";
    }

    @Override
    public String getRekomendasiTindakan() {
        if (isModeTerpendek()) {
            return "Kemacetan parah terjadi pada jalur " + getKodeJalur() + ". Rute terpendek tetap melewati jalur padat/macet; kurangi kecepatan dan ikuti antrean.";
        }
        return "Kemacetan parah terjadi pada jalur " + getKodeJalur() + "! Pengemudi diwajibkan mengikuti rute pengalihan.";
    }
}
