package model;

import exception.DataTidakValidException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;

public class PetaKota {
    private final HashMap<String, Perempatan> daftarPerempatan = new HashMap<>();
    private final HashMap<String, Jalur> daftarJalur = new HashMap<>();
    private final HashMap<String, LinkedList<Jalur>> petaSambungan = new HashMap<>();

    public void tambahPerempatan(Perempatan perempatan) {
        if (perempatan == null) {
            return;
        }
        daftarPerempatan.put(perempatan.getKode(), perempatan);
        petaSambungan.putIfAbsent(perempatan.getKode(), new LinkedList<>());
    }

    public void tambahJalur(Jalur jalur) throws DataTidakValidException {
        if (jalur == null) {
            throw new DataTidakValidException("Objek jalur tidak boleh null!");
        }
        String kodeAsal = jalur.getDari().getKode();
        String kodeTujuan = jalur.getKe().getKode();

        if (!daftarPerempatan.containsKey(kodeAsal) || !daftarPerempatan.containsKey(kodeTujuan)) {
            throw new DataTidakValidException("Perempatan asal atau tujuan belum terdaftar di peta!");
        }

        if (daftarJalur.containsKey(jalur.getKodeJalur())) {
            Jalur lama = daftarJalur.get(jalur.getKodeJalur());
            petaSambungan.get(lama.getDari().getKode()).remove(lama);
        }

        daftarJalur.put(jalur.getKodeJalur(), jalur);
        petaSambungan.get(kodeAsal).add(jalur);
    }

    public void perbaruiPerempatan(String kode, String namaBaru) throws DataTidakValidException {
        if (namaBaru == null || namaBaru.trim().isEmpty()) {
            throw new DataTidakValidException("Nama lokasi perempatan tidak boleh kosong!");
        }
        Perempatan lama = cariPerempatan(kode);
        Perempatan baru = new Perempatan(lama.getKode(), namaBaru.trim());
        daftarPerempatan.put(kode, baru);

        List<String> kunciJalur = new ArrayList<>(daftarJalur.keySet());
        for (String kodeJalur : kunciJalur) {
            Jalur j = daftarJalur.get(kodeJalur);
            if (j.getDari().getKode().equals(kode) || j.getKe().getKode().equals(kode)) {
                Perempatan dari = j.getDari().getKode().equals(kode) ? baru : j.getDari();
                Perempatan ke = j.getKe().getKode().equals(kode) ? baru : j.getKe();
                Jalur pengganti = new Jalur(j.getKodeJalur(), dari, ke, j.getWaktuNormal(), j.getKapasitasMaksimal());
                pengganti.setJumlahKendaraan(j.getJumlahKendaraan());
                daftarJalur.put(kodeJalur, pengganti);
                LinkedList<Jalur> listKeluar = petaSambungan.get(dari.getKode());
                int idx = listKeluar.indexOf(j);
                if (idx >= 0) {
                    listKeluar.set(idx, pengganti);
                }
            }
        }
    }

    public void hapusPerempatan(String kode) throws DataTidakValidException {
        cariPerempatan(kode);
        daftarPerempatan.remove(kode);
        petaSambungan.remove(kode);

        List<String> jalurDihapus = new ArrayList<>();
        for (Jalur j : daftarJalur.values()) {
            if (j.getDari().getKode().equals(kode) || j.getKe().getKode().equals(kode)) {
                jalurDihapus.add(j.getKodeJalur());
            }
        }
        for (String kodeJalur : jalurDihapus) {
            Jalur j = daftarJalur.remove(kodeJalur);
            if (j != null) {
                LinkedList<Jalur> keluar = petaSambungan.get(j.getDari().getKode());
                if (keluar != null) {
                    keluar.remove(j);
                }
            }
        }
    }

    public void perbaruiJalur(String kodeJalur, double waktuNormalBaru, int kapasitasBaru)
            throws DataTidakValidException {
        Jalur lama = cariJalur(kodeJalur);
        Jalur baru = new Jalur(kodeJalur, lama.getDari(), lama.getKe(), waktuNormalBaru, kapasitasBaru);
        baru.setJumlahKendaraan(lama.getJumlahKendaraan());
        daftarJalur.put(kodeJalur, baru);

        LinkedList<Jalur> keluar = petaSambungan.get(lama.getDari().getKode());
        int idx = keluar.indexOf(lama);
        if (idx >= 0) {
            keluar.set(idx, baru);
        } else {
            keluar.add(baru);
        }
    }

    public void hapusJalur(String kodeJalur) throws DataTidakValidException {
        Jalur target = cariJalur(kodeJalur);
        daftarJalur.remove(kodeJalur);
        LinkedList<Jalur> keluar = petaSambungan.get(target.getDari().getKode());
        if (keluar != null) {
            keluar.remove(target);
        }
    }

    public void resetPeta() {
        daftarPerempatan.clear();
        daftarJalur.clear();
        petaSambungan.clear();
    }

    public Perempatan cariPerempatan(String kode) throws DataTidakValidException {
        Perempatan hasil = daftarPerempatan.get(kode);
        if (hasil == null) {
            throw new DataTidakValidException("Perempatan dengan kode '" + kode + "' tidak ditemukan!");
        }
        return hasil;
    }

    public Jalur cariJalur(String kodeJalur) throws DataTidakValidException {
        Jalur hasil = daftarJalur.get(kodeJalur);
        if (hasil == null) {
            throw new DataTidakValidException("Jalur dengan kode '" + kodeJalur + "' tidak ditemukan!");
        }
        return hasil;
    }

    public LinkedList<Jalur> getJalurKeluarDari(String kodePerempatan) {
        return petaSambungan.getOrDefault(kodePerempatan, new LinkedList<>());
    }

    public HashMap<String, Perempatan> getSemuaPerempatan() {
        return daftarPerempatan;
    }

    public HashMap<String, Jalur> getSemuaJalur() {
        return daftarJalur;
    }
}
