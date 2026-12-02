package app;

import exception.DataTidakValidException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.border.TitledBorder;
import model.Jalur;
import model.Perempatan;
import model.PetaKota;

public class PanelEditorPeta extends JPanel {
    public interface ListenerPerubahanPeta {
        void onPetaBerubah(String catatanLog);
        void onResetPetaDefault();
        void onKoordinatPerempatanDiubah(String kode, double x, double y);
        void onKoordinatPerempatanDihapus(String kode);
    }

    private final PetaKota peta;
    private final PanelPetaLive pratinjauPeta;
    private final ListenerPerubahanPeta listener;

    private final JComboBox<String> cbPilihPerempatan = new JComboBox<>();
    private final JTextField tfKodePerempatan = new JTextField("F", 8);
    private final JTextField tfNamaPerempatan = new JTextField("Jl. Soekarno Hatta", 16);
    private final JTextField tfPosX = new JTextField("620", 6);
    private final JTextField tfPosY = new JTextField("380", 6);
    private final JToggleButton tglPilihKoordinat = new JToggleButton("Klik di Peta untuk Ambil Koordinat");

    private final JComboBox<String> cbPilihJalur = new JComboBox<>();
    private final JComboBox<String> cbDari = new JComboBox<>();
    private final JComboBox<String> cbKe = new JComboBox<>();
    private final JTextField tfWaktuNormal = new JTextField("4", 6);
    private final JTextField tfKapasitas = new JTextField("100", 6);
    private final JCheckBox chkDuaArah = new JCheckBox("Buat 2 Arah (Bolak-Balik)");

    public PanelEditorPeta(PetaKota peta, ListenerPerubahanPeta listener) {
        this.peta = peta;
        this.listener = listener;
        this.pratinjauPeta = new PanelPetaLive(peta);

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setBackground(new Color(248, 250, 252));

        JPanel pnlForm = new JPanel();
        pnlForm.setLayout(new BoxLayout(pnlForm, BoxLayout.Y_AXIS));
        pnlForm.setBackground(new Color(248, 250, 252));

        pnlForm.add(buatKartuPerempatan());
        pnlForm.add(buatKartuJalur());
        pnlForm.add(buatPanelReset());

        JScrollPane spForm = new JScrollPane(pnlForm);
        spForm.setPreferredSize(new Dimension(470, 0));
        spForm.setBorder(null);
        spForm.getVerticalScrollBar().setUnitIncrement(16);

        JPanel pnlPratinjau = new JPanel(new BorderLayout());
        pnlPratinjau.setBackground(Color.WHITE);
        pnlPratinjau.setBorder(buatJudulBorder("Pratinjau Peta Interaktif (Klik untuk Koordinat)"));
        pnlPratinjau.add(pratinjauPeta, BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, spForm, pnlPratinjau);
        split.setDividerLocation(475);
        split.setContinuousLayout(true);

        add(split, BorderLayout.CENTER);
        muatUlangPilihan();
    }

    public PanelPetaLive getPratinjauPeta() {
        return pratinjauPeta;
    }

    private TitledBorder buatJudulBorder(String judul) {
        return BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(203, 213, 225)),
            judul,
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 16),
            new Color(15, 23, 42)
        );
    }

    private JPanel buatKartuPerempatan() {
        JPanel kartu = new JPanel(new GridBagLayout());
        kartu.setBackground(Color.WHITE);
        kartu.setBorder(buatJudulBorder("CRUD Perempatan (Node)"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        Font fLbl = new Font("Segoe UI", Font.BOLD, 14);
        Font fInput = new Font("Segoe UI", Font.PLAIN, 14);

        cbPilihPerempatan.setFont(fInput);
        tfKodePerempatan.setFont(fInput);
        tfNamaPerempatan.setFont(fInput);
        tfPosX.setFont(fInput);
        tfPosY.setFont(fInput);
        tglPilihKoordinat.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tglPilihKoordinat.setBackground(new Color(224, 242, 254));
        tglPilihKoordinat.setForeground(new Color(3, 105, 161));

        gbc.gridx = 0; gbc.gridy = 0;
        kartu.add(buatLabel("Pilih (Edit/Hapus):", fLbl), gbc);
        gbc.gridx = 1;
        kartu.add(cbPilihPerempatan, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        kartu.add(buatLabel("Kode Node:", fLbl), gbc);
        gbc.gridx = 1;
        kartu.add(tfKodePerempatan, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        kartu.add(buatLabel("Nama Jalan:", fLbl), gbc);
        gbc.gridx = 1;
        kartu.add(tfNamaPerempatan, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        kartu.add(buatLabel("Koordinat (X, Y):", fLbl), gbc);
        JPanel pnlXy = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        pnlXy.setOpaque(false);
        pnlXy.add(new JLabel("X:"));
        pnlXy.add(tfPosX);
        pnlXy.add(new JLabel("Y:"));
        pnlXy.add(tfPosY);
        gbc.gridx = 1;
        kartu.add(pnlXy, gbc);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        kartu.add(tglPilihKoordinat, gbc);

        JPanel pnlBtn = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        pnlBtn.setOpaque(false);
        JButton btnTambah = buatTombol("Tambah", new Color(16, 185, 129));
        JButton btnUbah = buatTombol("Ubah Nama & Posisi", new Color(37, 99, 235));
        JButton btnHapus = buatTombol("Hapus", new Color(239, 68, 68));
        pnlBtn.add(btnTambah);
        pnlBtn.add(btnUbah);
        pnlBtn.add(btnHapus);

        gbc.gridy = 5;
        kartu.add(pnlBtn, gbc);

        cbPilihPerempatan.addActionListener(e -> isiFormPerempatanTerpilih());

        tglPilihKoordinat.addActionListener(e -> {
            boolean aktif = tglPilihKoordinat.isSelected();
            pratinjauPeta.setModePilihKoordinat(aktif, pt -> {
                tfPosX.setText(String.valueOf((int) pt.x));
                tfPosY.setText(String.valueOf((int) pt.y));
                tglPilihKoordinat.setSelected(false);
                pratinjauPeta.setModePilihKoordinat(false, null);
            });
        });

        btnTambah.addActionListener(e -> aksiTambahPerempatan());
        btnUbah.addActionListener(e -> aksiUbahPerempatan());
        btnHapus.addActionListener(e -> aksiHapusPerempatan());

        return kartu;
    }

    private JPanel buatKartuJalur() {
        JPanel kartu = new JPanel(new GridBagLayout());
        kartu.setBackground(Color.WHITE);
        kartu.setBorder(buatJudulBorder("CRUD Jalur (Edge)"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        Font fLbl = new Font("Segoe UI", Font.BOLD, 14);
        Font fInput = new Font("Segoe UI", Font.PLAIN, 14);

        cbPilihJalur.setFont(fInput);
        cbDari.setFont(fInput);
        cbKe.setFont(fInput);
        tfWaktuNormal.setFont(fInput);
        tfKapasitas.setFont(fInput);
        chkDuaArah.setFont(new Font("Segoe UI", Font.BOLD, 13));
        chkDuaArah.setOpaque(false);

        gbc.gridx = 0; gbc.gridy = 0;
        kartu.add(buatLabel("Pilih (Edit/Hapus):", fLbl), gbc);
        gbc.gridx = 1;
        kartu.add(cbPilihJalur, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        kartu.add(buatLabel("Dari -> Ke:", fLbl), gbc);
        JPanel pnlArah = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        pnlArah.setOpaque(false);
        pnlArah.add(cbDari);
        pnlArah.add(new JLabel("->"));
        pnlArah.add(cbKe);
        gbc.gridx = 1;
        kartu.add(pnlArah, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        kartu.add(buatLabel("Waktu Normal:", fLbl), gbc);
        gbc.gridx = 1;
        kartu.add(tfWaktuNormal, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        kartu.add(buatLabel("Kapasitas Maks:", fLbl), gbc);
        gbc.gridx = 1;
        kartu.add(tfKapasitas, gbc);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        kartu.add(chkDuaArah, gbc);

        JPanel pnlBtn = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        pnlBtn.setOpaque(false);
        JButton btnTambah = buatTombol("Tambah Jalur", new Color(16, 185, 129));
        JButton btnUbah = buatTombol("Ubah Jalur", new Color(37, 99, 235));
        JButton btnHapus = buatTombol("Hapus Jalur", new Color(239, 68, 68));
        pnlBtn.add(btnTambah);
        pnlBtn.add(btnUbah);
        pnlBtn.add(btnHapus);

        gbc.gridy = 5;
        kartu.add(pnlBtn, gbc);

        cbPilihJalur.addActionListener(e -> isiFormJalurTerpilih());
        btnTambah.addActionListener(e -> aksiTambahJalur());
        btnUbah.addActionListener(e -> aksiUbahJalur());
        btnHapus.addActionListener(e -> aksiHapusJalur());

        return kartu;
    }

    private JPanel buatPanelReset() {
        JPanel pnl = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        pnl.setBackground(new Color(248, 250, 252));
        JButton btnReset = buatTombol("Reset ke Peta Default Malang", new Color(51, 65, 85));
        btnReset.addActionListener(e -> {
            int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Kembalikan peta ke 5 perempatan (A-E) dan 6 jalur default Malang?",
                "Konfirmasi Reset Peta",
                JOptionPane.YES_NO_OPTION
            );
            if (konfirmasi == JOptionPane.YES_OPTION) {
                listener.onResetPetaDefault();
                muatUlangPilihan();
            }
        });
        pnl.add(btnReset);
        return pnl;
    }

    private JLabel buatLabel(String teks, Font font) {
        JLabel lbl = new JLabel(teks);
        lbl.setFont(font);
        lbl.setForeground(new Color(30, 41, 59));
        return lbl;
    }

    private JButton buatTombol(String teks, Color warna) {
        JButton btn = new JButton(teks);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(warna);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        return btn;
    }

    public void muatUlangPilihan() {
        List<String> kodeNodes = new ArrayList<>(peta.getSemuaPerempatan().keySet());
        Collections.sort(kodeNodes);

        cbPilihPerempatan.removeAllItems();
        cbDari.removeAllItems();
        cbKe.removeAllItems();
        for (String k : kodeNodes) {
            cbPilihPerempatan.addItem(k);
            cbDari.addItem(k);
            cbKe.addItem(k);
        }

        List<String> kodeJalur = new ArrayList<>(peta.getSemuaJalur().keySet());
        Collections.sort(kodeJalur);
        cbPilihJalur.removeAllItems();
        for (String kj : kodeJalur) {
            cbPilihJalur.addItem(kj);
        }

        pratinjauPeta.repaint();
    }

    private void isiFormPerempatanTerpilih() {
        String kode = (String) cbPilihPerempatan.getSelectedItem();
        if (kode == null) {
            return;
        }
        try {
            Perempatan p = peta.cariPerempatan(kode);
            tfKodePerempatan.setText(p.getKode());
            tfNamaPerempatan.setText(p.getNama());
            Point2D.Double pt = pratinjauPeta.getKoordinatPerempatan(kode);
            if (pt != null) {
                tfPosX.setText(String.valueOf((int) pt.x));
                tfPosY.setText(String.valueOf((int) pt.y));
            }
        } catch (DataTidakValidException ignored) {
        }
    }

    private void isiFormJalurTerpilih() {
        String kode = (String) cbPilihJalur.getSelectedItem();
        if (kode == null) {
            return;
        }
        try {
            Jalur j = peta.cariJalur(kode);
            cbDari.setSelectedItem(j.getDari().getKode());
            cbKe.setSelectedItem(j.getKe().getKode());
            tfWaktuNormal.setText(String.valueOf((int) j.getWaktuNormal()));
            tfKapasitas.setText(String.valueOf(j.getKapasitasMaksimal()));
        } catch (DataTidakValidException ignored) {
        }
    }

    private void aksiTambahPerempatan() {
        try {
            String kode = tfKodePerempatan.getText().trim().toUpperCase();
            String nama = tfNamaPerempatan.getText().trim();
            if (kode.isEmpty() || nama.isEmpty()) {
                throw new DataTidakValidException("Kode dan Nama Perempatan tidak boleh kosong!");
            }
            if (peta.getSemuaPerempatan().containsKey(kode)) {
                throw new DataTidakValidException("Perempatan '" + kode + "' sudah ada di peta!");
            }
            double x = Double.parseDouble(tfPosX.getText().trim());
            double y = Double.parseDouble(tfPosY.getText().trim());

            peta.tambahPerempatan(new Perempatan(kode, nama));
            listener.onKoordinatPerempatanDiubah(kode, x, y);
            listener.onPetaBerubah("CRUD: Tambah perempatan " + kode + " (" + nama + ")");
            muatUlangPilihan();
            cbPilihPerempatan.setSelectedItem(kode);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Koordinat X dan Y harus berupa angka!", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (DataTidakValidException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Data", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void aksiUbahPerempatan() {
        try {
            String kode = (String) cbPilihPerempatan.getSelectedItem();
            if (kode == null) {
                throw new DataTidakValidException("Pilih perempatan yang akan diubah!");
            }
            String nama = tfNamaPerempatan.getText().trim();
            double x = Double.parseDouble(tfPosX.getText().trim());
            double y = Double.parseDouble(tfPosY.getText().trim());

            peta.perbaruiPerempatan(kode, nama);
            listener.onKoordinatPerempatanDiubah(kode, x, y);
            listener.onPetaBerubah("CRUD: Perbarui perempatan " + kode + " -> " + nama);
            muatUlangPilihan();
            cbPilihPerempatan.setSelectedItem(kode);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Koordinat X dan Y harus berupa angka!", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (DataTidakValidException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Data", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void aksiHapusPerempatan() {
        try {
            String kode = (String) cbPilihPerempatan.getSelectedItem();
            if (kode == null) {
                throw new DataTidakValidException("Pilih perempatan yang akan dihapus!");
            }
            if (peta.getSemuaPerempatan().size() <= 2) {
                throw new DataTidakValidException("Minimal harus tersisa 2 perempatan di peta!");
            }
            int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Hapus perempatan " + kode + " beserta seluruh jalur yang terhubung?",
                "Konfirmasi Hapus Perempatan",
                JOptionPane.YES_NO_OPTION
            );
            if (konfirmasi != JOptionPane.YES_OPTION) {
                return;
            }
            peta.hapusPerempatan(kode);
            listener.onKoordinatPerempatanDihapus(kode);
            listener.onPetaBerubah("CRUD: Hapus perempatan " + kode);
            muatUlangPilihan();
        } catch (DataTidakValidException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Data", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void aksiTambahJalur() {
        try {
            String dariKode = (String) cbDari.getSelectedItem();
            String keKode = (String) cbKe.getSelectedItem();
            if (dariKode == null || keKode == null) {
                throw new DataTidakValidException("Pilih perempatan asal dan tujuan jalur!");
            }
            if (dariKode.equals(keKode)) {
                throw new DataTidakValidException("Asal dan tujuan jalur tidak boleh sama!");
            }
            double waktu = Double.parseDouble(tfWaktuNormal.getText().trim());
            int kapasitas = Integer.parseInt(tfKapasitas.getText().trim());

            Perempatan dari = peta.cariPerempatan(dariKode);
            Perempatan ke = peta.cariPerempatan(keKode);
            String kodeJalur = dariKode + "-" + keKode;

            peta.tambahJalur(new Jalur(kodeJalur, dari, ke, waktu, kapasitas));
            String pesanLog = "CRUD: Tambah jalur " + kodeJalur;

            if (chkDuaArah.isSelected()) {
                String kodeBalik = keKode + "-" + dariKode;
                peta.tambahJalur(new Jalur(kodeBalik, ke, dari, waktu, kapasitas));
                pesanLog += " & " + kodeBalik + " (2 arah)";
            }

            listener.onPetaBerubah(pesanLog);
            muatUlangPilihan();
            cbPilihJalur.setSelectedItem(kodeJalur);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Waktu normal dan kapasitas harus berupa angka!", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (DataTidakValidException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Data", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void aksiUbahJalur() {
        try {
            String kode = (String) cbPilihJalur.getSelectedItem();
            if (kode == null) {
                throw new DataTidakValidException("Pilih jalur yang akan diubah!");
            }
            double waktu = Double.parseDouble(tfWaktuNormal.getText().trim());
            int kapasitas = Integer.parseInt(tfKapasitas.getText().trim());

            peta.perbaruiJalur(kode, waktu, kapasitas);
            listener.onPetaBerubah("CRUD: Perbarui jalur " + kode + " (waktu=" + waktu + ", kap=" + kapasitas + ")");
            muatUlangPilihan();
            cbPilihJalur.setSelectedItem(kode);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Waktu normal dan kapasitas harus berupa angka!", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (DataTidakValidException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Data", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void aksiHapusJalur() {
        try {
            String kode = (String) cbPilihJalur.getSelectedItem();
            if (kode == null) {
                throw new DataTidakValidException("Pilih jalur yang akan dihapus!");
            }
            int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Hapus jalur " + kode + "?",
                "Konfirmasi Hapus Jalur",
                JOptionPane.YES_NO_OPTION
            );
            if (konfirmasi != JOptionPane.YES_OPTION) {
                return;
            }
            peta.hapusJalur(kode);
            listener.onPetaBerubah("CRUD: Hapus jalur " + kode);
            muatUlangPilihan();
        } catch (DataTidakValidException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Data", JOptionPane.WARNING_MESSAGE);
        }
    }
}
