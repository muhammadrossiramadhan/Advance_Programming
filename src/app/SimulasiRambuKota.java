package app;

import algoritma.PemilihJalur;
import algoritma.PemilihJalurTercepat;
import algoritma.PemilihJalurTerpendek;
import exception.DataTidakValidException;
import exception.RuteTidakDitemukanException;
import exception.SistemRambuException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.LinkedList;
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
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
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
    private PemilihJalur pencariJalur;
    private final PemilihJalur pencariTercepat = new PemilihJalurTercepat();
    private final PemilihJalur pencariTerpendek = new PemilihJalurTerpendek();
    private final RiwayatPesan riwayatPesan;

    private final JComboBox<String> cbJalur;
    private final JComboBox<String> cbAsal;
    private final JComboBox<String> cbTujuan;
    private final JTextField tfJumlahKendaraan;
    private final JRadioButton rbTercepat;
    private final JRadioButton rbTerpendek;
    private final JCheckBox chkKameraIkuti;
    private boolean sedangSinkronRute = false;

    private final PanelPetaLive panelPetaLive;
    private final PanelPovPengendara panelPovPengendara;
    private final PanelInfoBobot panelInfoBobot;
    private final PanelRiwayatPesan panelRiwayatPesan;
    private final JTextArea taRiwayat;
    private final Timer timerAnimasi;

    private String pesanRambuAktif = "KONDISI LANCAR";
    private Color warnaRambuAktif = new Color(46, 125, 50);

    public SimulasiRambuKota() {
        peta = new PetaKota();
        pencariJalur = new PemilihJalurTercepat();
        riwayatPesan = new RiwayatPesan();

        inisialisasiDataPeta();

        setTitle("Sistem Rambu Informasi Dinamis - Kota Malang (Live Motion, POV, Bobot & Dokumentasi)");
        setSize(1420, 900);
        setMinimumSize(new Dimension(1120, 740));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        Font fontLabel = new Font("Segoe UI", Font.BOLD, 15);
        Font fontKontrol = new Font("Segoe UI", Font.BOLD, 14);

        JPanel pnlAtas = new JPanel(new GridLayout(3, 1, 3, 3));
        pnlAtas.setBorder(buatJudulBorder("Panel Kontrol Operator, Kamera & Preset Uji"));

        JPanel pnlInput = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        JLabel lblPilihJalur = new JLabel("Pilih Jalur:");
        lblPilihJalur.setFont(fontLabel);
        pnlInput.add(lblPilihJalur);

        cbJalur = new JComboBox<>(new String[]{
            "B-C", "C-B", "A-B", "B-A", "B-E", "E-B", "E-D", "D-E", "C-D", "D-C", "A-C", "C-A"
        });
        cbJalur.setSelectedItem("B-C");
        cbJalur.setFont(fontKontrol);
        pnlInput.add(cbJalur);

        JLabel lblJumlah = new JLabel("Jumlah Kendaraan:");
        lblJumlah.setFont(fontLabel);
        pnlInput.add(lblJumlah);

        tfJumlahKendaraan = new JTextField("120", 6);
        tfJumlahKendaraan.setFont(fontKontrol);
        pnlInput.add(tfJumlahKendaraan);

        JButton btnUpdate = new JButton("Update Kepadatan");
        btnUpdate.setFont(fontKontrol);
        pnlInput.add(btnUpdate);

        JButton btnResetMobil = new JButton("Reset Mobil");
        btnResetMobil.setFont(fontKontrol);
        pnlInput.add(btnResetMobil);

        chkKameraIkuti = new JCheckBox("Kamera Ikuti Mobil (Zoom)");
        chkKameraIkuti.setFont(fontKontrol);
        pnlInput.add(chkKameraIkuti);

        JPanel pnlMode = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        JLabel lblMode = new JLabel("Mode Algoritma:");
        lblMode.setFont(fontLabel);
        pnlMode.add(lblMode);

        rbTercepat = new JRadioButton("Jalur Tercepat", true);
        rbTercepat.setFont(fontKontrol);
        rbTerpendek = new JRadioButton("Jalur Terpendek");
        rbTerpendek.setFont(fontKontrol);
        ButtonGroup bgMode = new ButtonGroup();
        bgMode.add(rbTercepat);
        bgMode.add(rbTerpendek);
        pnlMode.add(rbTercepat);
        pnlMode.add(rbTerpendek);

        JLabel lblAsal = new JLabel("   Asal:");
        lblAsal.setFont(fontLabel);
        pnlMode.add(lblAsal);

        cbAsal = new JComboBox<>(new String[]{"A", "B", "C", "D", "E"});
        cbAsal.setSelectedItem("A");
        cbAsal.setFont(fontKontrol);
        pnlMode.add(cbAsal);

        JLabel lblTujuan = new JLabel("Tujuan:");
        lblTujuan.setFont(fontLabel);
        pnlMode.add(lblTujuan);

        cbTujuan = new JComboBox<>(new String[]{"A", "B", "C", "D", "E"});
        cbTujuan.setSelectedItem("D");
        cbTujuan.setFont(fontKontrol);
        pnlMode.add(cbTujuan);

        JButton btnTukar = new JButton("Tukar");
        btnTukar.setFont(fontKontrol);
        pnlMode.add(btnTukar);

        JPanel pnlPreset = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        JLabel lblPreset = new JLabel("Preset Skenario:");
        lblPreset.setFont(fontLabel);
        pnlPreset.add(lblPreset);

        JButton btnTesLancar = buatTombolPreset("Tes Lancar", fontKontrol);
        JButton btnTesBcRamai = buatTombolPreset("Tes B-C Ramai (60)", fontKontrol);
        JButton btnTesBcPadat = buatTombolPreset("Tes B-C Padat (85)", fontKontrol);
        JButton btnTesBcMacet = buatTombolPreset("Tes B-C Macet (120)", fontKontrol);
        JButton btnTesCdMacet = buatTombolPreset("Tes C-D Macet (120)", fontKontrol);
        JButton btnTesAbMacet = buatTombolPreset("Tes A-B Macet (120)", fontKontrol);
        pnlPreset.add(btnTesLancar);
        pnlPreset.add(btnTesBcRamai);
        pnlPreset.add(btnTesBcPadat);
        pnlPreset.add(btnTesBcMacet);
        pnlPreset.add(btnTesCdMacet);
        pnlPreset.add(btnTesAbMacet);

        pnlAtas.add(pnlInput);
        pnlAtas.add(pnlMode);
        pnlAtas.add(pnlPreset);

        panelPetaLive = new PanelPetaLive(peta);
        panelPovPengendara = new PanelPovPengendara();
        panelInfoBobot = new PanelInfoBobot();
        panelRiwayatPesan = new PanelRiwayatPesan();

        JSplitPane splitKanan = new JSplitPane(JSplitPane.VERTICAL_SPLIT, panelPovPengendara, panelInfoBobot);
        splitKanan.setResizeWeight(0.45);
        splitKanan.setContinuousLayout(true);

        JSplitPane splitUtama = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, panelPetaLive, splitKanan);
        splitUtama.setResizeWeight(0.62);
        splitUtama.setContinuousLayout(true);

        JPanel pnlBawah = new JPanel(new BorderLayout());
        pnlBawah.setBorder(buatJudulBorder("Riwayat Perubahan Status Rambu (LinkedList)"));
        taRiwayat = new JTextArea(4, 0);
        taRiwayat.setEditable(false);
        taRiwayat.setFont(new Font("Monospaced", Font.PLAIN, 15));
        pnlBawah.add(new JScrollPane(taRiwayat), BorderLayout.CENTER);

        JPanel pnlSimulasi = new JPanel(new BorderLayout(6, 6));
        pnlSimulasi.add(pnlAtas, BorderLayout.NORTH);
        pnlSimulasi.add(splitUtama, BorderLayout.CENTER);
        pnlSimulasi.add(pnlBawah, BorderLayout.SOUTH);

        JTabbedPane tabUtama = new JTabbedPane();
        tabUtama.setFont(new Font("Segoe UI", Font.BOLD, 16));
        tabUtama.addTab("Simulasi Live (Peta, POV & Bobot)", pnlSimulasi);
        tabUtama.addTab("Riwayat Log Rambu (LinkedList)", panelRiwayatPesan);
        tabUtama.addTab("Dokumentasi & Arsitektur Kode", new PanelDokumentasi());
        add(tabUtama, BorderLayout.CENTER);

        panelRiwayatPesan.getBtnBersihkan().addActionListener(e -> {
            riwayatPesan.bersihkan();
            taRiwayat.setText(riwayatPesan.formatSemuaCatatan());
            panelRiwayatPesan.perbaruiTampilan(riwayatPesan);
        });

        btnUpdate.addActionListener(e -> eksekusiSimulasi());
        btnResetMobil.addActionListener(e -> panelPetaLive.resetMobil());
        chkKameraIkuti.addActionListener(e -> panelPetaLive.setKameraIkutiMobil(chkKameraIkuti.isSelected()));
        rbTercepat.addActionListener(e -> {
            pencariJalur = pencariTercepat;
            panelPetaLive.setModeTercepat(true);
            perbaruiTampilanRuteSaja(true);
        });
        rbTerpendek.addActionListener(e -> {
            pencariJalur = pencariTerpendek;
            panelPetaLive.setModeTercepat(false);
            perbaruiTampilanRuteSaja(true);
        });
        cbAsal.addActionListener(e -> {
            if (!sedangSinkronRute) {
                perbaruiTampilanRuteSaja(false);
            }
        });
        cbTujuan.addActionListener(e -> {
            if (!sedangSinkronRute) {
                perbaruiTampilanRuteSaja(false);
            }
        });
        btnTukar.addActionListener(e -> {
            sedangSinkronRute = true;
            Object asalLama = cbAsal.getSelectedItem();
            Object tujuanLama = cbTujuan.getSelectedItem();
            cbAsal.setSelectedItem(tujuanLama);
            cbTujuan.setSelectedItem(asalLama);
            sedangSinkronRute = false;
            perbaruiTampilanRuteSaja(false);
        });

        btnTesLancar.addActionListener(e -> terapkanPreset("B-C", 20, true));
        btnTesBcRamai.addActionListener(e -> terapkanPreset("B-C", 60, false));
        btnTesBcPadat.addActionListener(e -> terapkanPreset("B-C", 85, false));
        btnTesBcMacet.addActionListener(e -> terapkanPreset("B-C", 120, false));
        btnTesCdMacet.addActionListener(e -> terapkanPreset("C-D", 120, false));
        btnTesAbMacet.addActionListener(e -> terapkanPreset("A-B", 120, false));

        perbaruiTampilanRuteSaja(false);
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
            splitKanan.setDividerLocation(0.45);
        });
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

    private JButton buatTombolPreset(String teks, Font font) {
        JButton btn = new JButton(teks);
        btn.setFont(font);
        return btn;
    }

    private void inisialisasiDataPeta() {
        try {
            DataRuasJalan.isiPetaDefault(peta);
        } catch (DataTidakValidException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Kesalahan Inisialisasi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void terapkanPreset(String kodeTarget, int jumlahTarget, boolean semuaLancar) {
        try {
            if (semuaLancar) {
                DataRuasJalan.terapkanSkenarioSemuaLancar(peta);
            } else {
                DataRuasJalan.terapkanSkenarioKepadatan(peta, kodeTarget, jumlahTarget);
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
        String asal = ambilKodeAsal();
        String tujuan = ambilKodeTujuan();
        panelPetaLive.setAsalTujuan(asal, tujuan);
        try {
            String kodeJalur = (String) cbJalur.getSelectedItem();
            int jumlah = Integer.parseInt(tfJumlahKendaraan.getText().trim());

            Jalur jalurDipilih = peta.cariJalur(kodeJalur);
            jalurDipilih.setJumlahKendaraan(jumlah);

            if (asal.equals(tujuan)) {
                panelPetaLive.setRuteAktif(new LinkedList<>());
                panelInfoBobot.perbaruiData(
                    peta, asal, tujuan, pencariTercepat, pencariTerpendek,
                    rbTercepat.isSelected(), null, "Asal dan Tujuan tidak boleh sama."
                );
                pesanRambuAktif = "ASAL & TUJUAN SAMA (" + asal + ")";
                warnaRambuAktif = new Color(180, 83, 9);
                return;
            }

            KondisiJalan kondisi = jalurDipilih.cekKondisi();
            LinkedList<Perempatan> rute = pencariJalur.cariRute(peta, asal, tujuan);
            panelPetaLive.setRuteAktif(rute);
            panelInfoBobot.perbaruiData(
                peta, asal, tujuan, pencariTercepat, pencariTerpendek,
                rbTercepat.isSelected(), rute, null
            );
            perbaruiVisualRambu(kondisi, kodeJalur, rute);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Masukkan angka jumlah kendaraan yang valid!",
                "Input Error",
                JOptionPane.ERROR_MESSAGE
            );
        } catch (DataTidakValidException ex) {
            JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Validasi Data",
                JOptionPane.WARNING_MESSAGE
            );
        } catch (RuteTidakDitemukanException ex) {
            panelPetaLive.setRuteAktif(new LinkedList<>());
            panelInfoBobot.perbaruiData(
                peta, asal, tujuan, pencariTercepat, pencariTerpendek,
                rbTercepat.isSelected(), null, ex.getMessage()
            );
            pesanRambuAktif = "RUTE TIDAK DITEMUKAN";
            warnaRambuAktif = new Color(185, 28, 28);
            JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Rute Terputus / Tidak Ditemukan",
                JOptionPane.WARNING_MESSAGE
            );
        } catch (SistemRambuException ex) {
            panelPetaLive.setRuteAktif(new LinkedList<>());
            panelInfoBobot.perbaruiData(
                peta, asal, tujuan, pencariTercepat, pencariTerpendek,
                rbTercepat.isSelected(), null, ex.getMessage()
            );
            JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Kesalahan Sistem Rambu",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void perbaruiTampilanRuteSaja(boolean tampilkanDialogError) {
        String asal = ambilKodeAsal();
        String tujuan = ambilKodeTujuan();
        panelPetaLive.setAsalTujuan(asal, tujuan);
        if (asal.equals(tujuan)) {
            panelPetaLive.setRuteAktif(new LinkedList<>());
            panelInfoBobot.perbaruiData(
                peta, asal, tujuan, pencariTercepat, pencariTerpendek,
                rbTercepat.isSelected(), null, "Asal dan Tujuan tidak boleh sama."
            );
            pesanRambuAktif = "ASAL & TUJUAN SAMA (" + asal + ")";
            warnaRambuAktif = new Color(180, 83, 9);
            return;
        }
        try {
            LinkedList<Perempatan> rute = pencariJalur.cariRute(peta, asal, tujuan);
            panelPetaLive.setRuteAktif(rute);
            panelInfoBobot.perbaruiData(
                peta, asal, tujuan, pencariTercepat, pencariTerpendek,
                rbTercepat.isSelected(), rute, null
            );
            String mode = rbTercepat.isSelected() ? "TERCEPAT" : "TERPENDEK";
            String kodeJalur = (String) cbJalur.getSelectedItem();
            if (kodeJalur != null) {
                Jalur jalur = peta.cariJalur(kodeJalur);
                PesanRambu pesanObj = PesanRambuFactory.buatPesan(jalur, mode, rute);
                pesanRambuAktif = pesanObj.getPesanTerminal();
                warnaRambuAktif = pesanObj.getWarnaLampu();
            } else {
                pesanRambuAktif = "MODE " + mode + " | RUTE: " + formatRute(rute);
                warnaRambuAktif = new Color(37, 99, 235);
            }
        } catch (RuteTidakDitemukanException ex) {
            panelPetaLive.setRuteAktif(new LinkedList<>());
            panelInfoBobot.perbaruiData(
                peta, asal, tujuan, pencariTercepat, pencariTerpendek,
                rbTercepat.isSelected(), null, ex.getMessage()
            );
            pesanRambuAktif = "RUTE TIDAK TERSEDIA";
            warnaRambuAktif = new Color(185, 28, 28);
            if (tampilkanDialogError) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Rute Tidak Ditemukan", JOptionPane.WARNING_MESSAGE);
            }
        } catch (SistemRambuException ex) {
            panelPetaLive.setRuteAktif(new LinkedList<>());
            panelInfoBobot.perbaruiData(
                peta, asal, tujuan, pencariTercepat, pencariTerpendek,
                rbTercepat.isSelected(), null, ex.getMessage()
            );
            pesanRambuAktif = "KESALAHAN DATA PETA";
            warnaRambuAktif = new Color(185, 28, 28);
            if (tampilkanDialogError) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Data", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void perbaruiVisualRambu(KondisiJalan kondisi, String kodeJalur, LinkedList<Perempatan> rute)
            throws SistemRambuException {
        String mode = rbTercepat.isSelected() ? "TERCEPAT" : "TERPENDEK";
        PesanRambu pesanObj = PesanRambuFactory.buatPesan(kondisi, kodeJalur, mode, rute);

        pesanRambuAktif = pesanObj.getPesanTerminal();
        warnaRambuAktif = pesanObj.getWarnaLampu();

        riwayatPesan.catat(pesanObj);
        taRiwayat.setText(riwayatPesan.formatSemuaCatatan());
        taRiwayat.setCaretPosition(0);
        panelRiwayatPesan.perbaruiTampilan(riwayatPesan);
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

    @Override
    public void dispose() {
        if (timerAnimasi != null && timerAnimasi.isRunning()) {
            timerAnimasi.stop();
        }
        super.dispose();
    }

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        SwingUtilities.invokeLater(() -> new SimulasiRambuKota().setVisible(true));
    }
}
