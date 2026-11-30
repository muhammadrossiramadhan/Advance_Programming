package model;

import exception.DataTidakValidException;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.Map;

/**
 * Mengelola catatan riwayat perubahan status papan rambu dinamis
 * secara kronologis menggunakan struktur data LinkedList.
 */
public class RiwayatPesan {
    private static final int BATAS_MAKSIMAL_DEFAULT = 200;

    private final LinkedList<PesanRambu> daftarRiwayat;
    private final int batasMaksimal;

    public RiwayatPesan() {
        this(BATAS_MAKSIMAL_DEFAULT);
    }

    public RiwayatPesan(int batasMaksimal) {
        this.daftarRiwayat = new LinkedList<>();
        this.batasMaksimal = batasMaksimal > 0 ? batasMaksimal : BATAS_MAKSIMAL_DEFAULT;
    }

    /**
     * Menambahkan entri PesanRambu baru ke bagian paling depan (terbaru di atas).
     *
     * @param pesan Objek PesanRambu hasil factory yang akan dicatat
     * @throws DataTidakValidException jika objek pesan bernilai null
     */
    public void catat(PesanRambu pesan) throws DataTidakValidException {
        if (pesan == null) {
            throw new DataTidakValidException("Objek pesan rambu tidak boleh null saat dicatat ke riwayat!");
        }
        daftarRiwayat.addFirst(pesan);
        while (daftarRiwayat.size() > batasMaksimal) {
            daftarRiwayat.removeLast();
        }
    }

    /**
     * Mengembalikan salinan daftar riwayat agar enkapsulasi internal tetap terjaga.
     */
    public LinkedList<PesanRambu> getDaftarRiwayat() {
        return new LinkedList<>(daftarRiwayat);
    }

    public PesanRambu getRiwayatTerbaru() {
        return daftarRiwayat.peekFirst();
    }

    /**
     * Mengambil catatan riwayat paling lama (ujung belakang LinkedList) tanpa menghapusnya.
     */
    public PesanRambu getRiwayatTerlama() {
        return daftarRiwayat.peekLast();
    }

    /**
     * Menghapus dan mengembalikan catatan paling lama dari ujung belakang LinkedList.
     */
    public PesanRambu hapusRiwayatTerlama() {
        return daftarRiwayat.pollLast();
    }

    /**
     * Memfilter riwayat pesan berdasarkan kode jalur tertentu (misal "B-C").
     */
    public LinkedList<PesanRambu> cariBerdasarkanJalur(String kodeJalur) {
        LinkedList<PesanRambu> hasil = new LinkedList<>();
        if (kodeJalur == null || kodeJalur.trim().isEmpty()) {
            return hasil;
        }
        for (PesanRambu pesan : daftarRiwayat) {
            if (kodeJalur.equalsIgnoreCase(pesan.getKodeJalur())) {
                hasil.add(pesan);
            }
        }
        return hasil;
    }

    /**
     * Memfilter riwayat pesan berdasarkan tingkat urgensi / status (misal "LANCAR", "MACET").
     */
    public LinkedList<PesanRambu> cariBerdasarkanUrgensi(String tingkatUrgensi) {
        LinkedList<PesanRambu> hasil = new LinkedList<>();
        if (tingkatUrgensi == null || tingkatUrgensi.trim().isEmpty()) {
            return hasil;
        }
        for (PesanRambu pesan : daftarRiwayat) {
            if (tingkatUrgensi.equalsIgnoreCase(pesan.getTingkatUrgensi())) {
                hasil.add(pesan);
            }
        }
        return hasil;
    }

    /**
     * Menghitung jumlah kemunculan setiap tingkat urgensi pada riwayat pesan.
     */
    public Map<String, Integer> getStatistikUrgensi() {
        Map<String, Integer> statistik = new LinkedHashMap<>();
        for (PesanRambu pesan : daftarRiwayat) {
            String urgensi = pesan.getTingkatUrgensi();
            statistik.put(urgensi, statistik.getOrDefault(urgensi, 0) + 1);
        }
        return statistik;
    }

    public int getBatasMaksimal() {
        return batasMaksimal;
    }

    public int getJumlahCatatan() {
        return daftarRiwayat.size();
    }

    public boolean isKosong() {
        return daftarRiwayat.isEmpty();
    }

    public void bersihkan() {
        daftarRiwayat.clear();
    }

    /**
     * Menyusun ringkasan seluruh riwayat perubahan pesan rambu dalam bentuk teks kronologis.
     */
    public String formatSemuaCatatan() {
        if (daftarRiwayat.isEmpty()) {
            return "Belum ada perubahan status rambu yang tercatat.";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < daftarRiwayat.size(); i++) {
            PesanRambu pesan = daftarRiwayat.get(i);
            sb.append(i + 1)
              .append(". ")
              .append(pesan.getPesanRingkas())
              .append(" | ")
              .append(pesan.getRekomendasiTindakan())
              .append(System.lineSeparator());
        }
        return sb.toString();
    }
}
