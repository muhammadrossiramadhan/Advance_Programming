package app;

import algoritma.PemilihJalur;
import algoritma.PemilihJalurTercepat;
import algoritma.PemilihJalurTerpendek;
import exception.DataTidakValidException;
import exception.SistemRambuException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.UIManager;
import javax.swing.border.TitledBorder;
import model.DataRuasJalan;
import model.Jalur;
import model.KondisiJalan;
import model.Perempatan;
import model.PesanRambu;
import model.PesanRambuFactory;
import model.PetaKota;
import model.RiwayatPesan;

public class SimulasiRambuKota extends JFrame {
    private final PetaKota peta;
    private final PemilihJalur pencariTercepat = new PemilihJalurTercepat();
    private final PemilihJalur pencariTerpendek = new PemilihJalurTerpendek();
    private PemilihJalur pencariJalur;
    private final RiwayatPesan riwayatPesan;

    private final JComboBox<String> cbAsal;
    private final JComboBox<String> cbTujuan;
    private final JComboBox<String> cbJalur;
    private final JTextField tfJumlahKendaraan;
    private final JRadioButton rbTercepat;
    private final JRadioButton rbTerpendek;
    private final JCheckBox chkKameraIkuti;

    private final JLabel lblHeaderRute;
    private final PanelPetaLive panelPetaLive;
    private final PanelPovPengendara panelPovPengendara;
    private final PanelInfoBobot panelInfoBobot;
    private final PanelRiwayatPesan panelRiwayatPesan;
    private final PanelEditorPeta panelEditorPeta;
    private final Timer timerAnimasi;

    private boolean sedangSinkronDropdown = false;
    private String pesanRambuAktif = "KONDISI LANCAR";
    private Color warnaRambuAktif = new Color(22, 163, 74);

    public SimulasiRambuKota() {
        peta = new PetaKota();
        pencariJalur = pencariTercepat;
        riwayatPesan = new RiwayatPesan();

        inisialisasiDataPeta();

        setTitle("Sistem Rambu Informasi Dinamis - Kota Malang v2.0");
        setSize(1440, 920);
        setMinimumSize(new Dimension(1180, 740));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(248, 250, 252));

        JPanel pnlHeader = new JPanel(new BorderLayout(12, 0));
        pnlHeader.setBackground(new Color(15, 23, 42));
        pnlHeader.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        JPanel pnlJudulKiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pnlJudulKiri.setOpaque(false);
        JLabel lblJudulUtama = new JLabel("Sistem Rambu Informasi Dinamis Kota Malang");
        lblJudulUtama.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblJudulUtama.setForeground(Color.WHITE);

        JLabel lblBadgeVersi = new JLabel("v2.0 Interactive");
        lblBadgeVersi.setOpaque(true);
        lblBadgeVersi.setBackground(new Color(56, 189, 248));
        lblBadgeVersi.setForeground(new Color(15, 23, 42));
        lblBadgeVersi.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblBadgeVersi.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));

        pnlJudulKiri.add(lblJudulUtama);
        pnlJudulKiri.add(lblBadgeVersi);

        lblHeaderRute = new JLabel("Rute Aktif: A -> B -> C -> D (Bobot: 9.0)");
        lblHeaderRute.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblHeaderRute.setForeground(new Color(56, 189, 248));

        pnlHeader.add(pnlJudulKiri, BorderLayout.WEST);
        pnlHeader.add(lblHeaderRute, BorderLayout.EAST);
        add(pnlHeader, BorderLayout.NORTH);

        Font fontLabel = new Font("Segoe UI", Font.BOLD, 14);
        Font fontKontrol = new Font("Segoe UI", Font.BOLD, 13);

        JPanel pnlAtas = new JPanel(new GridLayout(3, 1, 3, 3));
        pnlAtas.setBackground(Color.WHITE);
        pnlAtas.setBorder(buatJudulBorder("Panel Kontrol Operator, Destinasi & Preset Uji"));

        JPanel pnlRuteKontrol = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        pnlRuteKontrol.setOpaque(false);

        JLabel lblAsal = new JLabel("Asal (Start):");
        lblAsal.setFont(fontLabel);
        pnlRuteKontrol.add(lblAsal);
        cbAsal = new JComboBox<>();
        cbAsal.setFont(fontKontrol);
        pnlRuteKontrol.add(cbAsal);

        JButton btnTukar = buatTombol("Tukar", new Color(37, 99, 235), fontKontrol);
        pnlRuteKontrol.add(btnTukar);

        JLabel lblTujuan = new JLabel("Tujuan (Finish):");
        lblTujuan.setFont(fontLabel);
        pnlRuteKontrol.add(lblTujuan);
        cbTujuan = new JComboBox<>();
        cbTujuan.setFont(fontKontrol);
        pnlRuteKontrol.add(cbTujuan);

        JLabel lblMode = new JLabel("   Mode:");
        lblMode.setFont(fontLabel);
        pnlRuteKontrol.add(lblMode);

        rbTercepat = new JRadioButton("Jalur Tercepat", true);
        rbTercepat.setFont(fontKontrol);
        rbTercepat.setOpaque(false);
        rbTerpendek = new JRadioButton("Jalur Terpendek");
        rbTerpendek.setFont(fontKontrol);
        rbTerpendek.setOpaque(false);
        ButtonGroup bgMode = new ButtonGroup();
        bgMode.add(rbTercepat);
        bgMode.add(rbTerpendek);
        pnlRuteKontrol.add(rbTercepat);
        pnlRuteKontrol.add(rbTerpendek);

        JPanel pnlInput = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        pnlInput.setOpaque(false);
        JLabel lblPilihJalur = new JLabel("Pilih Jalur:");
        lblPilihJalur.setFont(fontLabel);
        pnlInput.add(lblPilihJalur);

        cbJalur = new JComboBox<>(new String[]{"B-C", "A-B", "B-E", "E-D", "C-D", "A-C"});
        cbJalur.setSelectedItem("B-C");
        cbJalur.setFont(fontKontrol);
        pnlInput.add(cbJalur);

        JLabel lblJumlah = new JLabel("Jumlah Kendaraan:");
        lblJumlah.setFont(fontLabel);
        pnlInput.add(lblJumlah);

        tfJumlahKendaraan = new JTextField(String.valueOf(DataRuasJalan.KENDARAAN_NORMAL_DEFAULT), 6);
        tfJumlahKendaraan.setFont(fontKontrol);
        pnlInput.add(tfJumlahKendaraan);

        JButton btnUpdate = buatTombol("Update Kepadatan", new Color(16, 185, 129), fontKontrol);
        pnlInput.add(btnUpdate);

        JButton btnResetMobil = buatTombol("Reset Mobil", new Color(51, 65, 85), fontKontrol);
        pnlInput.add(btnResetMobil);

        chkKameraIkuti = new JCheckBox("Kamera Ikuti Mobil (Zoom)");
        chkKameraIkuti.setFont(fontKontrol);
        chkKameraIkuti.setOpaque(false);
        pnlInput.add(chkKameraIkuti);

        JPanel pnlPreset = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        pnlPreset.setOpaque(false);
        JLabel lblPreset = new JLabel("Preset Uji:");
        lblPreset.setFont(fontLabel);
        pnlPreset.add(lblPreset);

        JButton btnTesLancar = buatTombol("Tes Lancar", new Color(71, 85, 105), fontKontrol);
        JButton btnTesBcRamai = buatTombol("B-C Ramai (60)", new Color(202, 138, 4), fontKontrol);
        JButton btnTesBcPadat = buatTombol("B-C Padat (85)", new Color(234, 88, 12), fontKontrol);
        JButton btnTesBcMacet = buatTombol("B-C Macet (120)", new Color(220, 38, 38), fontKontrol);
        JButton btnTesCdMacet = buatTombol("C-D Macet (120)", new Color(220, 38, 38), fontKontrol);
        JButton btnTesAbMacet = buatTombol("A-B Macet (120)", new Color(220, 38, 38), fontKontrol);
        pnlPreset.add(btnTesLancar);
        pnlPreset.add(btnTesBcRamai);
        pnlPreset.add(btnTesBcPadat);
        pnlPreset.add(btnTesBcMacet);
        pnlPreset.add(btnTesCdMacet);
        pnlPreset.add(btnTesAbMacet);

        pnlAtas.add(pnlRuteKontrol);
        pnlAtas.add(pnlInput);
        pnlAtas.add(pnlPreset);

        panelPetaLive = new PanelPetaLive(peta);
        panelPovPengendara = new PanelPovPengendara();
        panelInfoBobot = new PanelInfoBobot();
        panelRiwayatPesan = new PanelRiwayatPesan();
        panelRiwayatPesan.setPreferredSize(new Dimension(0, 175));

        JSplitPane splitKanan = new JSplitPane(JSplitPane.VERTICAL_SPLIT, panelPovPengendara, panelInfoBobot);
        splitKanan.setResizeWeight(0.42);
        splitKanan.setContinuousLayout(true);

        JSplitPane splitUtama = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, panelPetaLive, splitKanan);
        splitUtama.setResizeWeight(0.62);
        splitUtama.setContinuousLayout(true);

        JPanel pnlSimulasi = new JPanel(new BorderLayout(6, 6));
        pnlSimulasi.setBackground(new Color(248, 250, 252));
        pnlSimulasi.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        pnlSimulasi.add(pnlAtas, BorderLayout.NORTH);
        pnlSimulasi.add(splitUtama, BorderLayout.CENTER);
        pnlSimulasi.add(panelRiwayatPesan, BorderLayout.SOUTH);

        panelEditorPeta = new PanelEditorPeta(peta, new PanelEditorPeta.ListenerPerubahanPeta() {
            @Override
            public void onPetaBerubah(String catatanLog) {
                sinkronkanDropdownDariPeta();
                hitungDanTampilkanRute();
                catatLogSistem(catatanLog);
            }

            @Override
            public void onResetPetaDefault() {
                peta.resetPeta();
                inisialisasiDataPeta();
                panelPetaLive.inisialisasiKoordinatDefault();
                panelEditorPeta.getPratinjauPeta().inisialisasiKoordinatDefault();
                sinkronkanDropdownDariPeta();
                cbAsal.setSelectedItem("A");
                cbTujuan.setSelectedItem("D");
                cbJalur.setSelectedItem("B-C");
                tfJumlahKendaraan.setText(String.valueOf(DataRuasJalan.KENDARAAN_NORMAL_DEFAULT));
                hitungDanTampilkanRute();
                panelPetaLive.resetMobil();
                catatLogSistem("Peta dikembalikan ke default Kota Malang (A-E, 6 jalur)");
            }

            @Override
            public void onKoordinatPerempatanDiubah(String kode, double x, double y) {
                panelPetaLive.setKoordinatPerempatan(kode, x, y);
                panelEditorPeta.getPratinjauPeta().setKoordinatPerempatan(kode, x, y);
            }

            @Override
            public void onKoordinatPerempatanDihapus(String kode) {
                panelPetaLive.hapusKoordinatPerempatan(kode);
                panelEditorPeta.getPratinjauPeta().hapusKoordinatPerempatan(kode);
            }
        });

        JTabbedPane tabUtama = new JTabbedPane();
        tabUtama.setFont(new Font("Segoe UI", Font.BOLD, 16));
        tabUtama.addTab("Simulasi Live", pnlSimulasi);
        tabUtama.addTab("Editor Peta (CRUD)", panelEditorPeta);
        tabUtama.addTab("Dokumentasi & Arsitektur Kode", new PanelDokumentasi());
        add(tabUtama, BorderLayout.CENTER);

        sinkronkanDropdownDariPeta();
        cbAsal.setSelectedItem("A");
        cbTujuan.setSelectedItem("D");
        cbJalur.setSelectedItem("B-C");

        cbAsal.addActionListener(e -> {
            if (!sedangSinkronDropdown) {
                hitungDanTampilkanRute();
            }
        });
        cbTujuan.addActionListener(e -> {
            if (!sedangSinkronDropdown) {
                hitungDanTampilkanRute();
            }
        });
        btnTukar.addActionListener(e -> {
            String asal = (String) cbAsal.getSelectedItem();
            String tujuan = (String) cbTujuan.getSelectedItem();
            if (asal != null && tujuan != null) {
                sedangSinkronDropdown = true;
                cbAsal.setSelectedItem(tujuan);
                cbTujuan.setSelectedItem(asal);
                sedangSinkronDropdown = false;
                hitungDanTampilkanRute();
            }
        });

        btnUpdate.addActionListener(e -> eksekusiSimulasi());
        btnResetMobil.addActionListener(e -> panelPetaLive.resetMobil());
        chkKameraIkuti.addActionListener(e -> panelPetaLive.setKameraIkutiMobil(chkKameraIkuti.isSelected()));
        rbTercepat.addActionListener(e -> {
            pencariJalur = pencariTercepat;
            panelPetaLive.setModeTercepat(true);
            panelEditorPeta.getPratinjauPeta().setModeTercepat(true);
            hitungDanTampilkanRute();
        });
        rbTerpendek.addActionListener(e -> {
            pencariJalur = pencariTerpendek;
            panelPetaLive.setModeTercepat(false);
            panelEditorPeta.getPratinjauPeta().setModeTercepat(false);
            hitungDanTampilkanRute();
        });

        panelRiwayatPesan.getBtnBersihkan().addActionListener(e -> {
            riwayatPesan.bersihkan();
            panelRiwayatPesan.perbaruiTampilan(riwayatPesan);
        });

        btnTesLancar.addActionListener(e -> terapkanPreset("B-C", 20, true));
        btnTesBcRamai.addActionListener(e -> terapkanPreset("B-C", 60, false));
        btnTesBcPadat.addActionListener(e -> terapkanPreset("B-C", 85, false));
        btnTesBcMacet.addActionListener(e -> terapkanPreset("B-C", 120, false));
        btnTesCdMacet.addActionListener(e -> terapkanPreset("C-D", 120, false));
        btnTesAbMacet.addActionListener(e -> terapkanPreset("A-B", 120, false));

        hitungDanTampilkanRute();
        panelPetaLive.resetMobil();

        timerAnimasi = new Timer(33, e -> {
            double dt = 0.033;
            panelPetaLive.updateAnimasi(dt);
            panelPovPengendara.perbaruiStatus(
                panelPetaLive.getKodeJalurSaatIni(),
                panelPetaLive.getKondisiSaatIni(),
                panelPetaLive.getKecepatanKmh(),
                panelPetaLive.getArahBerikutnya(),
                pesanRambuAktif,
                warnaRambuAktif,
                panelPetaLive.getSudutMobilRad(),
                dt
            );
        });
        timerAnimasi.start();

        SwingUtilities.invokeLater(() -> {
            splitUtama.setDividerLocation(0.62);
            splitKanan.setDividerLocation(0.42);
        });
    }

    private JButton buatTombol(String teks, Color warna, Font font) {
        JButton btn = new JButton(teks);
        btn.setFont(font);
        btn.setBackground(warna);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        return btn;
    }

    private TitledBorder buatJudulBorder(String judul) {
        return BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(203, 213, 225)),
            judul,
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 15),
            new Color(15, 23, 42)
        );
    }

    private void inisialisasiDataPeta() {
        try {
            DataRuasJalan.isiPetaDefault(peta);
            DataRuasJalan.terapkanSkenarioSemuaLancar(peta);
        } catch (DataTidakValidException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Kesalahan Inisialisasi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void sinkronkanDropdownDariPeta() {
        sedangSinkronDropdown = true;
        String asalLama = (String) cbAsal.getSelectedItem();
        String tujuanLama = (String) cbTujuan.getSelectedItem();
        String jalurLama = (String) cbJalur.getSelectedItem();

        List<String> kodeNodes = new ArrayList<>(peta.getSemuaPerempatan().keySet());
        Collections.sort(kodeNodes);

        cbAsal.removeAllItems();
        cbTujuan.removeAllItems();
        for (String k : kodeNodes) {
            cbAsal.addItem(k);
            cbTujuan.addItem(k);
        }

        if (asalLama != null && peta.getSemuaPerempatan().containsKey(asalLama)) {
            cbAsal.setSelectedItem(asalLama);
        } else if (!kodeNodes.isEmpty()) {
            cbAsal.setSelectedIndex(0);
        }

        if (tujuanLama != null && peta.getSemuaPerempatan().containsKey(tujuanLama)) {
            cbTujuan.setSelectedItem(tujuanLama);
        } else if (kodeNodes.size() > 1) {
            cbTujuan.setSelectedIndex(kodeNodes.size() - 1);
        }

        List<String> kodeJalur = new ArrayList<>(peta.getSemuaJalur().keySet());
        Collections.sort(kodeJalur);
        cbJalur.removeAllItems();
        for (String kj : kodeJalur) {
            cbJalur.addItem(kj);
        }
        if (jalurLama != null && peta.getSemuaJalur().containsKey(jalurLama)) {
            cbJalur.setSelectedItem(jalurLama);
        }

        sedangSinkronDropdown = false;
    }

    private void terapkanPreset(String kodeTarget, int jumlahTarget, boolean semuaLancar) {
        try {
            if (!peta.getSemuaJalur().containsKey(kodeTarget)) {
                JOptionPane.showMessageDialog(this, "Jalur " + kodeTarget + " tidak ada di peta saat ini.", "Info Preset", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            for (Jalur j : peta.getSemuaJalur().values()) {
                j.setJumlahKendaraan(DataRuasJalan.KENDARAAN_NORMAL_DEFAULT);
            }
            if (!semuaLancar) {
                peta.cariJalur(kodeTarget).setJumlahKendaraan(jumlahTarget);
            }
            cbJalur.setSelectedItem(kodeTarget);
            tfJumlahKendaraan.setText(String.valueOf(jumlahTarget));
            eksekusiSimulasi();
        } catch (DataTidakValidException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Data", JOptionPane.WARNING_MESSAGE);
        }
    }

    private String ambilKodeAsal() {
        Object item = cbAsal.getSelectedItem();
        return item != null ? item.toString() : "A";
    }

    private String ambilKodeTujuan() {
        Object item = cbTujuan.getSelectedItem();
        return item != null ? item.toString() : "D";
    }

    private void eksekusiSimulasi() {
        try {
            String kodeJalur = (String) cbJalur.getSelectedItem();
            if (kodeJalur == null) {
                throw new DataTidakValidException("Tidak ada jalur yang tersedia di peta!");
            }
            int jumlah = Integer.parseInt(tfJumlahKendaraan.getText().trim());

            Jalur jalurDipilih = peta.cariJalur(kodeJalur);
            jalurDipilih.setJumlahKendaraan(jumlah);

            hitungDanTampilkanRute();

            String asal = ambilKodeAsal();
            String tujuan = ambilKodeTujuan();
            if (!asal.equals(tujuan)) {
                LinkedList<Perempatan> rute = pencariJalur.cariRute(peta, asal, tujuan);
                String mode = rbTercepat.isSelected() ? "TERCEPAT" : "TERPENDEK";
                PesanRambu pesanObj = PesanRambuFactory.buatPesan(jalurDipilih.cekKondisi(), kodeJalur, mode, rute);
                pesanRambuAktif = pesanObj.getPesanTerminal();
                warnaRambuAktif = pesanObj.getWarnaLampu();
                riwayatPesan.catat(pesanObj);
                panelRiwayatPesan.perbaruiTampilan(riwayatPesan);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Masukkan angka jumlah kendaraan yang valid!",
                "Input Error",
                JOptionPane.ERROR_MESSAGE
            );
        } catch (SistemRambuException ex) {
            JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Validasi Data",
                JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private void hitungDanTampilkanRute() {
        String asal = ambilKodeAsal();
        String tujuan = ambilKodeTujuan();
        panelPetaLive.setAsalTujuan(asal, tujuan);
        panelEditorPeta.getPratinjauPeta().setAsalTujuan(asal, tujuan);

        if (asal.equals(tujuan)) {
            panelPetaLive.setRuteAktif(new LinkedList<>());
            panelEditorPeta.getPratinjauPeta().setRuteAktif(new LinkedList<>());
            panelInfoBobot.perbaruiData(
                peta, asal, tujuan, pencariTercepat, pencariTerpendek,
                rbTercepat.isSelected(), null, "Asal dan Tujuan tidak boleh sama."
            );
            lblHeaderRute.setText("Rute Aktif: - (Asal & Tujuan sama)");
            pesanRambuAktif = "ASAL & TUJUAN SAMA (" + asal + ")";
            warnaRambuAktif = new Color(180, 83, 9);
            return;
        }

        try {
            LinkedList<Perempatan> rute = pencariJalur.cariRute(peta, asal, tujuan);
            panelPetaLive.setRuteAktif(rute);
            panelEditorPeta.getPratinjauPeta().setRuteAktif(rute);
            panelInfoBobot.perbaruiData(
                peta, asal, tujuan, pencariTercepat, pencariTerpendek,
                rbTercepat.isSelected(), rute, null
            );

            double totalBobot = PanelInfoBobot.hitungTotalRute(peta, rute, rbTercepat.isSelected());
            lblHeaderRute.setText(String.format("Rute Aktif: %s (Bobot: %.1f)", formatRute(rute), totalBobot));

            String mode = rbTercepat.isSelected() ? "TERCEPAT" : "TERPENDEK";
            String kodeJalur = (String) cbJalur.getSelectedItem();
            if (kodeJalur != null && peta.getSemuaJalur().containsKey(kodeJalur)) {
                Jalur jalur = peta.cariJalur(kodeJalur);
                PesanRambu pesanObj = PesanRambuFactory.buatPesan(jalur, mode, rute);
                pesanRambuAktif = pesanObj.getPesanTerminal();
                warnaRambuAktif = pesanObj.getWarnaLampu();
            } else {
                KondisiJalan terburuk = cariKondisiTerburukDiRute(rute);
                PesanRambu pesanObj = PesanRambuFactory.buatPesan(terburuk, asal + "->" + tujuan, mode, rute);
                pesanRambuAktif = pesanObj.getPesanTerminal();
                warnaRambuAktif = pesanObj.getWarnaLampu();
            }
        } catch (SistemRambuException ex) {
            panelPetaLive.setRuteAktif(new LinkedList<>());
            panelEditorPeta.getPratinjauPeta().setRuteAktif(new LinkedList<>());
            panelInfoBobot.perbaruiData(
                peta, asal, tujuan, pencariTercepat, pencariTerpendek,
                rbTercepat.isSelected(), null, ex.getMessage()
            );
            lblHeaderRute.setText("Rute Aktif: Tidak Tersedia");
            pesanRambuAktif = "RUTE TIDAK TERSEDIA";
            warnaRambuAktif = new Color(185, 28, 28);
        }
    }

    private KondisiJalan cariKondisiTerburukDiRute(LinkedList<Perempatan> rute) {
        KondisiJalan terburuk = KondisiJalan.LANCAR;
        if (rute == null || rute.size() < 2) {
            return terburuk;
        }
        for (int i = 0; i < rute.size() - 1; i++) {
            String kode = rute.get(i).getKode() + "-" + rute.get(i + 1).getKode();
            try {
                KondisiJalan k = peta.cariJalur(kode).cekKondisi();
                if (k.getPengaliMacet() > terburuk.getPengaliMacet()) {
                    terburuk = k;
                }
            } catch (Exception ignored) {
            }
        }
        return terburuk;
    }

    private void catatLogSistem(String catatan) {
        try {
            String catatanAman = (catatan == null || catatan.trim().isEmpty())
                ? "Pembaruan struktur peta kota."
                : catatan.trim();
            LinkedList<Perempatan> ruteSistem = new LinkedList<>();
            ruteSistem.add(new Perempatan("SYS", "Sistem Peta"));

            PesanRambu pesanSistem = new PesanRambu("SISTEM PETA", "EDITOR PETA", ruteSistem) {
                private final Color warnaNetral = new Color(100, 116, 139);

                @Override
                public String getPesanTeks() {
                    return "<html><center>INFO SISTEM (" + getModeAlgoritma() + ")<br>" + catatanAman + "</center></html>";
                }

                @Override
                public String getPesanTerminal() {
                    return "INFO SISTEM (" + getModeAlgoritma() + ") | " + catatanAman;
                }

                @Override
                public Color getWarnaLampu() {
                    return warnaNetral;
                }

                @Override
                public String getKodeWarnaHex() {
                    return "#64748B";
                }

                @Override
                public String getTingkatUrgensi() {
                    return "INFO SISTEM";
                }

                @Override
                public String getRekomendasiTindakan() {
                    return catatanAman;
                }
            };
            riwayatPesan.catat(pesanSistem);
            panelRiwayatPesan.perbaruiTampilan(riwayatPesan);
        } catch (SistemRambuException ignored) {
        }
    }

    private String formatRute(LinkedList<Perempatan> rute) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < rute.size(); i++) {
            sb.append(rute.get(i).getKode());
            if (i < rute.size() - 1) {
                sb.append(" -> ");
            }
        }
        return sb.toString();
    }

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> new SimulasiRambuKota().setVisible(true));
    }
}
