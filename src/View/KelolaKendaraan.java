/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package View;
import Controller.KendaraanControler;
import Model.interfaces.kendaraanInterface;
import java.math.BigDecimal;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author ment
 */
public class KelolaKendaraan extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(KelolaKendaraan.class.getName());

    /**
     * Creates new form KelolaKendaraan
     */
    private final KendaraanControler controller = new KendaraanControler();
    private kendaraanInterface kendaraanHapus = null;

    public KelolaKendaraan() {
        initComponents();
        pasangAksi();
        muatTabel();
    }

    private void pasangAksi() {
        inputtxtIdKendaraan.setEditable(false);   // id otomatis dari database
        replaceEditIdKendaraan.setEditable(false);

        inputdropboxreadJenisKendaraan.addActionListener(e -> muatTabel());
        jTabbedPane1.addChangeListener(e -> {
            if (jTabbedPane1.getSelectedIndex() == 1) muatTabel();
        });

        inputtxteditPlatNomor.addActionListener(e -> cariUntukEdit()); // Enter
        jButton4.addActionListener(e -> prosesUbah());
        jButton5.addActionListener(e -> bersihkanEdit());

        inputtxtHapusPlatNomor.addActionListener(e -> cariUntukHapus()); // Enter
        jButton6.addActionListener(e -> prosesHapus());
        jButton7.addActionListener(e -> bersihkanHapus());
    }

    private void tampilError(Exception e) {
        String pesan = (e instanceof java.sql.SQLException)
                ? "Kesalahan database: " + e.getMessage() : e.getMessage();
        JOptionPane.showMessageDialog(this, pesan, "Gagal", JOptionPane.ERROR_MESSAGE);
    }

    private BigDecimal keDesimal(String teks, String nama) {
        try {
            return new BigDecimal(teks.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(nama + " harus berupa angka");
        }
    }

    private Integer keBulat(String teks, String nama) {
        try {
            return Integer.valueOf(teks.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(nama + " harus berupa angka bulat");
        }
    }

    // ===== LIHAT =====
    private void muatTabel() {
        DefaultTableModel tm = new DefaultTableModel(
                new String[]{"Id Kendaraan", "Plat Nomor", "Brand", "Tipe", "Tahun",
                    "Warna", "Harga Sewa", "Persenan Denda", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        try {
            String filter = inputdropboxreadJenisKendaraan.getSelectedIndex() <= 0 ? null
                    : String.valueOf(inputdropboxreadJenisKendaraan.getSelectedItem());
            for (kendaraanInterface k : controller.semua()) {
                if (filter != null && !filter.equalsIgnoreCase(k.jenis)) continue;
                tm.addRow(new Object[]{k.id_kendaraan, k.plat_nomor, k.merek, k.model,
                    k.Year, k.warna, k.Harga_sewa, k.Harga_denda_telat, k.status});
            }
        } catch (Exception e) {
            tampilError(e);
        }
        jTable1.setModel(tm);
    }

    // ===== EDIT =====
    private void cariUntukEdit() {
        try {
            kendaraanInterface k = controller.cariByPlat(inputtxteditPlatNomor.getText());
            if (k == null) {
                JOptionPane.showMessageDialog(this, "Kendaraan dengan plat itu tidak ditemukan");
                return;
            }
            replaceEditIdKendaraan.setText(String.valueOf(k.id_kendaraan));
            replaceEditJenisKendaraan.setText(k.jenis);
            replaceEditBrand.setText(k.merek);
            replaceEditTipe.setText(k.model);
            replaceEditTahun.setText(String.valueOf(k.Year));
            replacEditWarna.setText(k.warna);
            replaceEditHargaSewa.setText(k.Harga_sewa.toPlainString());
            replaceEditPersenanDenda.setText(k.Harga_denda_telat.toPlainString());
            replaceEditPlatNomorBaru.setText(k.plat_nomor);
        } catch (Exception e) {
            tampilError(e);
        }
    }

    private void prosesUbah() {
        try {
            if (replaceEditIdKendaraan.getText().isBlank()) {
                throw new IllegalArgumentException(
                        "Cari kendaraan dulu: isi plat nomor lalu tekan Enter");
            }
            int id = Integer.parseInt(replaceEditIdKendaraan.getText().trim());
            kendaraanInterface lama = controller.cariById(id);
            if (lama == null) {
                throw new IllegalArgumentException("Kendaraan tidak ditemukan");
            }
            String jenis = replaceEditJenisKendaraan.getText().trim().toLowerCase();
            if (!jenis.equals("mobil") && !jenis.equals("motor")) {
                throw new IllegalArgumentException("Jenis harus 'mobil' atau 'motor'");
            }
            String plat = replaceEditPlatNomorBaru.getText().trim();
            if (plat.isEmpty()) plat = inputtxteditPlatNomor.getText();

            kendaraanInterface k = new kendaraanInterface(
                    id, plat, jenis,
                    replaceEditBrand.getText(),
                    replaceEditTipe.getText(),
                    keBulat(replaceEditTahun.getText(), "Tahun"),
                    replacEditWarna.getText(),
                    keDesimal(replaceEditHargaSewa.getText(), "Harga sewa"),
                    keDesimal(replaceEditPersenanDenda.getText(), "Persenan denda"),
                    lama.status, null);

            controller.ubah(id, k);
            JOptionPane.showMessageDialog(this, "Data kendaraan berhasil diubah");
            bersihkanEdit();
            muatTabel();
        } catch (Exception e) {
            tampilError(e);
        }
    }

    private void bersihkanEdit() {
        inputtxteditPlatNomor.setText("");
        replaceEditIdKendaraan.setText("");
        replaceEditJenisKendaraan.setText("");
        replaceEditBrand.setText("");
        replaceEditTipe.setText("");
        replaceEditTahun.setText("");
        replacEditWarna.setText("");
        replaceEditHargaSewa.setText("");
        replaceEditPersenanDenda.setText("");
        replaceEditPlatNomorBaru.setText("");
    }

    // ===== HAPUS =====
    private void cariUntukHapus() {
        try {
            kendaraanInterface k = controller.cariByPlat(inputtxtHapusPlatNomor.getText());
            if (k == null) {
                JOptionPane.showMessageDialog(this, "Kendaraan dengan plat itu tidak ditemukan");
                return;
            }
            kendaraanHapus = k;
            replaceHapusIdKendaraan.setText(String.valueOf(k.id_kendaraan));
            replaceHapusJenisKendaraan.setText(k.jenis);
            replaceHapusBrand.setText(k.merek);
            replaceHapusTipe.setText(k.model);
            replaceHapusTahun.setText(String.valueOf(k.Year));
            replaceHapusWarna.setText(k.warna);
            replaceHapusHargaSewa.setText(k.Harga_sewa.toPlainString());
            replaceHapusPersenanDenda.setText(k.Harga_denda_telat.toPlainString());
            replaceHapusStatus.setText(k.status);
        } catch (Exception e) {
            tampilError(e);
        }
    }

    private void prosesHapus() {
        if (kendaraanHapus == null) {
            JOptionPane.showMessageDialog(this,
                    "Cari kendaraan dulu: isi plat nomor lalu tekan Enter");
            return;
        }
        int pilih = JOptionPane.showConfirmDialog(this,
                "Hapus kendaraan " + kendaraanHapus.plat_nomor + "?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (pilih != JOptionPane.YES_OPTION) return;
        try {
            controller.hapus(kendaraanHapus.id_kendaraan);
            JOptionPane.showMessageDialog(this, "Kendaraan berhasil dihapus");
            bersihkanHapus();
            muatTabel();
        } catch (Exception e) {
            tampilError(e);
        }
    }

    private void bersihkanHapus() {
        kendaraanHapus = null;
        inputtxtHapusPlatNomor.setText("");
        replaceHapusIdKendaraan.setText("");
        replaceHapusJenisKendaraan.setText("");
        replaceHapusBrand.setText("");
        replaceHapusTipe.setText("");
        replaceHapusTahun.setText("");
        replaceHapusWarna.setText("");
        replaceHapusHargaSewa.setText("");
        replaceHapusPersenanDenda.setText("");
        replaceHapusStatus.setText("");
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel7 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        jButton1 = new javax.swing.JButton();
        jPanel1 = new javax.swing.JPanel();
        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel3 = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        inputdropboxtambahJenisKendaraan = new javax.swing.JComboBox<>();
        jLabel2 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        inputtxtIdKendaraan = new javax.swing.JTextField();
        inputtxtBrand = new javax.swing.JTextField();
        inputtxtTipe = new javax.swing.JTextField();
        inputtxtTahun = new javax.swing.JTextField();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jLabel17 = new javax.swing.JLabel();
        jLabel19 = new javax.swing.JLabel();
        jLabel20 = new javax.swing.JLabel();
        jLabel21 = new javax.swing.JLabel();
        inputtxtWarna = new javax.swing.JTextField();
        inputtxtHargaSewa = new javax.swing.JTextField();
        inputtxtPersenanDenda = new javax.swing.JTextField();
        inputtxtStatus = new javax.swing.JTextField();
        jLabel22 = new javax.swing.JLabel();
        inputtxtPlatNomor = new javax.swing.JTextField();
        jPanel9 = new javax.swing.JPanel();
        jPanel5 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        inputdropboxreadJenisKendaraan = new javax.swing.JComboBox<>();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jPanel10 = new javax.swing.JPanel();
        jPanel6 = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jButton4 = new javax.swing.JButton();
        jButton5 = new javax.swing.JButton();
        inputtxteditPlatNomor = new javax.swing.JTextField();
        jLabel39 = new javax.swing.JLabel();
        jLabel40 = new javax.swing.JLabel();
        jLabel41 = new javax.swing.JLabel();
        replaceEditJenisKendaraan = new javax.swing.JTextField();
        replaceEditIdKendaraan = new javax.swing.JTextField();
        replaceEditBrand = new javax.swing.JTextField();
        replaceEditTipe = new javax.swing.JTextField();
        replaceEditTahun = new javax.swing.JTextField();
        replacEditWarna = new javax.swing.JTextField();
        replaceEditHargaSewa = new javax.swing.JTextField();
        replaceEditPersenanDenda = new javax.swing.JTextField();
        jLabel42 = new javax.swing.JLabel();
        replaceEditPlatNomorBaru = new javax.swing.JTextField();
        jPanel11 = new javax.swing.JPanel();
        jPanel8 = new javax.swing.JPanel();
        jLabel14 = new javax.swing.JLabel();
        jButton6 = new javax.swing.JButton();
        jLabel18 = new javax.swing.JLabel();
        jButton7 = new javax.swing.JButton();
        inputtxtHapusPlatNomor = new javax.swing.JTextField();
        jLabel23 = new javax.swing.JLabel();
        jLabel24 = new javax.swing.JLabel();
        jLabel25 = new javax.swing.JLabel();
        jLabel26 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        jLabel27 = new javax.swing.JLabel();
        jLabel28 = new javax.swing.JLabel();
        replaceHapusJenisKendaraan = new javax.swing.JLabel();
        replaceHapusBrand = new javax.swing.JLabel();
        replaceHapusTipe = new javax.swing.JLabel();
        replaceHapusTahun = new javax.swing.JLabel();
        replaceHapusWarna = new javax.swing.JLabel();
        replaceHapusHargaSewa = new javax.swing.JLabel();
        replaceHapusPersenanDenda = new javax.swing.JLabel();
        replaceHapusStatus = new javax.swing.JLabel();
        jLabel37 = new javax.swing.JLabel();
        replaceHapusIdKendaraan = new javax.swing.JLabel();

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel2.setBackground(new java.awt.Color(204, 255, 204));
        jPanel2.setForeground(new java.awt.Color(0, 0, 0));

        jLabel3.setBackground(new java.awt.Color(255, 255, 255));
        jLabel3.setForeground(new java.awt.Color(0, 0, 0));
        jLabel3.setText("Kelola Kendaraan");

        jButton1.setBackground(new java.awt.Color(255, 255, 255));
        jButton1.setForeground(new java.awt.Color(0, 0, 0));
        jButton1.setText("Kembali");
        jButton1.addActionListener(this::jButton1ActionPerformed);

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        jTabbedPane1.setBackground(new java.awt.Color(255, 255, 255));
        jTabbedPane1.setForeground(new java.awt.Color(0, 0, 0));

        jPanel3.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 1, 1, 1, new java.awt.Color(0, 255, 204)));

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));

        jLabel1.setBackground(new java.awt.Color(255, 255, 255));
        jLabel1.setForeground(new java.awt.Color(0, 0, 0));
        jLabel1.setText("Jenis Kendaraan");

        inputdropboxtambahJenisKendaraan.setBackground(new java.awt.Color(255, 255, 255));
        inputdropboxtambahJenisKendaraan.setForeground(new java.awt.Color(0, 0, 0));
        inputdropboxtambahJenisKendaraan.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Pilih Jenis Kendaraan", "Mobil", "Motor", " " }));
        inputdropboxtambahJenisKendaraan.addActionListener(this::inputdropboxtambahJenisKendaraanActionPerformed);

        jLabel2.setBackground(new java.awt.Color(255, 255, 255));
        jLabel2.setForeground(new java.awt.Color(0, 0, 0));
        jLabel2.setText("Id Kendaraan");

        jLabel4.setBackground(new java.awt.Color(255, 255, 255));
        jLabel4.setForeground(new java.awt.Color(0, 0, 0));
        jLabel4.setText("Brand");

        jLabel5.setBackground(new java.awt.Color(255, 255, 255));
        jLabel5.setForeground(new java.awt.Color(0, 0, 0));
        jLabel5.setText("Tipe");

        jLabel6.setBackground(new java.awt.Color(255, 255, 255));
        jLabel6.setForeground(new java.awt.Color(0, 0, 0));
        jLabel6.setText("Tahun");

        inputtxtIdKendaraan.setBackground(new java.awt.Color(255, 255, 255));
        inputtxtIdKendaraan.setForeground(new java.awt.Color(0, 0, 0));
        inputtxtIdKendaraan.addActionListener(this::inputtxtIdKendaraanActionPerformed);

        inputtxtBrand.setBackground(new java.awt.Color(255, 255, 255));
        inputtxtBrand.setForeground(new java.awt.Color(0, 0, 0));

        inputtxtTipe.setBackground(new java.awt.Color(255, 255, 255));
        inputtxtTipe.setForeground(new java.awt.Color(0, 0, 0));

        inputtxtTahun.setBackground(new java.awt.Color(255, 255, 255));
        inputtxtTahun.setForeground(new java.awt.Color(0, 0, 0));

        jButton2.setBackground(new java.awt.Color(255, 255, 255));
        jButton2.setForeground(new java.awt.Color(0, 0, 0));
        jButton2.setText("Tambah");
        jButton2.addActionListener(this::jButton2ActionPerformed);

        jButton3.setBackground(new java.awt.Color(255, 255, 255));
        jButton3.setForeground(new java.awt.Color(0, 0, 0));
        jButton3.setText("Clear");
        jButton3.addActionListener(this::jButton3ActionPerformed);

        jLabel17.setForeground(new java.awt.Color(0, 0, 0));
        jLabel17.setText("Warna");

        jLabel19.setForeground(new java.awt.Color(0, 0, 0));
        jLabel19.setText("Harga Sewa");

        jLabel20.setForeground(new java.awt.Color(0, 0, 0));
        jLabel20.setText("Persenan Denda");

        jLabel21.setForeground(new java.awt.Color(0, 0, 0));
        jLabel21.setText("Status");

        inputtxtWarna.setForeground(new java.awt.Color(0, 0, 0));

        inputtxtHargaSewa.setForeground(new java.awt.Color(0, 0, 0));

        inputtxtPersenanDenda.setForeground(new java.awt.Color(0, 0, 0));

        inputtxtStatus.setForeground(new java.awt.Color(0, 0, 0));

        jLabel22.setBackground(new java.awt.Color(255, 255, 255));
        jLabel22.setForeground(new java.awt.Color(0, 0, 0));
        jLabel22.setText("Plat Nomor");

        inputtxtPlatNomor.setBackground(new java.awt.Color(255, 255, 255));
        inputtxtPlatNomor.setForeground(new java.awt.Color(0, 0, 0));

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addComponent(jButton2)
                        .addGap(31, 31, 31)
                        .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel4Layout.createSequentialGroup()
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addComponent(jLabel20, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jLabel1, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jLabel2, javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jLabel4, javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jLabel5, javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jLabel6, javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jLabel17, javax.swing.GroupLayout.Alignment.LEADING))
                            .addComponent(jLabel21)
                            .addComponent(jLabel19)
                            .addComponent(jLabel22))
                        .addGap(33, 33, 33)
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(inputtxtIdKendaraan)
                            .addComponent(inputtxtBrand)
                            .addComponent(inputtxtTipe)
                            .addComponent(inputtxtTahun)
                            .addComponent(inputtxtWarna)
                            .addComponent(inputtxtHargaSewa)
                            .addComponent(inputtxtPersenanDenda)
                            .addGroup(jPanel4Layout.createSequentialGroup()
                                .addComponent(inputdropboxtambahJenisKendaraan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 388, Short.MAX_VALUE))
                            .addComponent(inputtxtStatus)
                            .addComponent(inputtxtPlatNomor))))
                .addGap(321, 321, 321))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(inputdropboxtambahJenisKendaraan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel22)
                    .addComponent(inputtxtPlatNomor, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(17, 17, 17)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(inputtxtIdKendaraan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(inputtxtBrand, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(inputtxtTipe, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(inputtxtTahun, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel17)
                    .addComponent(inputtxtWarna, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel19)
                    .addComponent(inputtxtHargaSewa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel20)
                    .addComponent(inputtxtPersenanDenda, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel21)
                    .addComponent(inputtxtStatus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(28, 28, 28)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton2)
                    .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(100, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        jTabbedPane1.addTab("Tambah Kendaraan", jPanel3);

        jPanel9.setBackground(new java.awt.Color(255, 255, 255));
        jPanel9.setForeground(new java.awt.Color(0, 255, 204));

        jPanel5.setBackground(new java.awt.Color(255, 255, 255));

        jLabel7.setBackground(new java.awt.Color(255, 255, 255));
        jLabel7.setForeground(new java.awt.Color(0, 0, 0));
        jLabel7.setText("Jenis Kendaraan");

        inputdropboxreadJenisKendaraan.setBackground(new java.awt.Color(255, 255, 255));
        inputdropboxreadJenisKendaraan.setForeground(new java.awt.Color(0, 0, 0));
        inputdropboxreadJenisKendaraan.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Pilih Jenis Kendaraan", "Mobil", "Motor" }));

        jScrollPane1.setBackground(new java.awt.Color(255, 255, 255));
        jScrollPane1.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        jScrollPane1.setForeground(new java.awt.Color(0, 0, 0));

        jTable1.setBackground(new java.awt.Color(255, 255, 255));
        jTable1.setForeground(new java.awt.Color(0, 0, 0));
        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null}
            },
            new String [] {
                "Id Kendaraan", "Plat Nomor", "Brand", "Tipe", "Tahun", "Warna", "Harga Sewa", "Persenan Denda", "Status"
            }
        ));
        jScrollPane1.setViewportView(jTable1);

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addComponent(jLabel7)
                        .addGap(29, 29, 29)
                        .addComponent(inputdropboxreadJenisKendaraan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 709, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(27, 27, 27)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(inputdropboxreadJenisKendaraan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 307, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(261, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel9Layout = new javax.swing.GroupLayout(jPanel9);
        jPanel9.setLayout(jPanel9Layout);
        jPanel9Layout.setHorizontalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel9Layout.setVerticalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel5, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        jTabbedPane1.addTab("Lihat Data Kendaraan", jPanel9);

        jPanel6.setBackground(new java.awt.Color(255, 255, 255));

        jLabel8.setBackground(new java.awt.Color(255, 255, 255));
        jLabel8.setForeground(new java.awt.Color(0, 0, 0));
        jLabel8.setText("Plat Nomor");

        jLabel9.setBackground(new java.awt.Color(255, 255, 255));
        jLabel9.setForeground(new java.awt.Color(0, 0, 0));
        jLabel9.setText("Jenis Kendaraan");

        jLabel10.setBackground(new java.awt.Color(255, 255, 255));
        jLabel10.setForeground(new java.awt.Color(0, 0, 0));
        jLabel10.setText("Id Kendaraan");

        jLabel11.setBackground(new java.awt.Color(255, 255, 255));
        jLabel11.setForeground(new java.awt.Color(0, 0, 0));
        jLabel11.setText("Brand");

        jLabel12.setBackground(new java.awt.Color(255, 255, 255));
        jLabel12.setForeground(new java.awt.Color(0, 0, 0));
        jLabel12.setText("Tipe");

        jLabel13.setBackground(new java.awt.Color(255, 255, 255));
        jLabel13.setForeground(new java.awt.Color(0, 0, 0));
        jLabel13.setText("Tahun");

        jButton4.setBackground(new java.awt.Color(255, 255, 255));
        jButton4.setForeground(new java.awt.Color(0, 0, 0));
        jButton4.setText("Update");

        jButton5.setBackground(new java.awt.Color(255, 255, 255));
        jButton5.setForeground(new java.awt.Color(0, 0, 0));
        jButton5.setText("Clear");

        inputtxteditPlatNomor.setBackground(new java.awt.Color(255, 255, 255));
        inputtxteditPlatNomor.setForeground(new java.awt.Color(0, 0, 0));

        jLabel39.setBackground(new java.awt.Color(255, 255, 255));
        jLabel39.setForeground(new java.awt.Color(0, 0, 0));
        jLabel39.setText("Warna");

        jLabel40.setBackground(new java.awt.Color(255, 255, 255));
        jLabel40.setForeground(new java.awt.Color(0, 0, 0));
        jLabel40.setText("Harga Sewa");

        jLabel41.setBackground(new java.awt.Color(255, 255, 255));
        jLabel41.setForeground(new java.awt.Color(0, 0, 0));
        jLabel41.setText("Persenan Denda");

        replaceEditJenisKendaraan.setBackground(new java.awt.Color(255, 255, 255));
        replaceEditJenisKendaraan.setForeground(new java.awt.Color(0, 0, 0));

        replaceEditIdKendaraan.setBackground(new java.awt.Color(255, 255, 255));
        replaceEditIdKendaraan.setForeground(new java.awt.Color(0, 0, 0));

        replaceEditBrand.setBackground(new java.awt.Color(255, 255, 255));
        replaceEditBrand.setForeground(new java.awt.Color(0, 0, 0));

        replaceEditTipe.setBackground(new java.awt.Color(255, 255, 255));
        replaceEditTipe.setForeground(new java.awt.Color(0, 0, 0));

        replaceEditTahun.setBackground(new java.awt.Color(255, 255, 255));
        replaceEditTahun.setForeground(new java.awt.Color(0, 0, 0));

        replacEditWarna.setBackground(new java.awt.Color(255, 255, 255));
        replacEditWarna.setForeground(new java.awt.Color(0, 0, 0));

        replaceEditHargaSewa.setBackground(new java.awt.Color(255, 255, 255));
        replaceEditHargaSewa.setForeground(new java.awt.Color(0, 0, 0));

        replaceEditPersenanDenda.setBackground(new java.awt.Color(255, 255, 255));
        replaceEditPersenanDenda.setForeground(new java.awt.Color(0, 0, 0));

        jLabel42.setBackground(new java.awt.Color(255, 255, 255));
        jLabel42.setForeground(new java.awt.Color(0, 0, 0));
        jLabel42.setText("Plat Nomor Baru");

        replaceEditPlatNomorBaru.setBackground(new java.awt.Color(255, 255, 255));
        replaceEditPlatNomorBaru.setForeground(new java.awt.Color(0, 0, 0));

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel6Layout.createSequentialGroup()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jButton4)
                        .addGap(32, 32, 32)
                        .addComponent(jButton5))
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel6Layout.createSequentialGroup()
                        .addGap(14, 14, 14)
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel6Layout.createSequentialGroup()
                                    .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(jLabel8)
                                        .addComponent(jLabel9)
                                        .addComponent(jLabel10)
                                        .addComponent(jLabel11)
                                        .addComponent(jLabel12)
                                        .addComponent(jLabel13)
                                        .addComponent(jLabel39)
                                        .addComponent(jLabel40))
                                    .addGap(31, 31, 31))
                                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel6Layout.createSequentialGroup()
                                    .addComponent(jLabel41)
                                    .addGap(32, 32, 32)))
                            .addGroup(jPanel6Layout.createSequentialGroup()
                                .addComponent(jLabel42)
                                .addGap(91, 91, 91)))
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(inputtxteditPlatNomor)
                            .addComponent(replaceEditJenisKendaraan)
                            .addComponent(replaceEditIdKendaraan)
                            .addComponent(replaceEditBrand)
                            .addComponent(replaceEditTipe)
                            .addComponent(replaceEditTahun)
                            .addComponent(replacEditWarna)
                            .addComponent(replaceEditHargaSewa)
                            .addComponent(replaceEditPersenanDenda)
                            .addComponent(replaceEditPlatNomorBaru, javax.swing.GroupLayout.DEFAULT_SIZE, 418, Short.MAX_VALUE))))
                .addGap(443, 443, 443))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8)
                    .addComponent(inputtxteditPlatNomor, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel9)
                    .addComponent(replaceEditJenisKendaraan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel10)
                    .addComponent(replaceEditIdKendaraan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel11)
                    .addComponent(replaceEditBrand, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel12)
                    .addComponent(replaceEditTipe, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel13)
                    .addComponent(replaceEditTahun, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel39)
                    .addComponent(replacEditWarna, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel40)
                    .addComponent(replaceEditHargaSewa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel41)
                    .addComponent(replaceEditPersenanDenda, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel42)
                    .addComponent(replaceEditPlatNomorBaru, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(19, 19, 19)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton4)
                    .addComponent(jButton5))
                .addContainerGap(108, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel10Layout = new javax.swing.GroupLayout(jPanel10);
        jPanel10.setLayout(jPanel10Layout);
        jPanel10Layout.setHorizontalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel10Layout.setVerticalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        jTabbedPane1.addTab("Edit Data Kendaraan", jPanel10);

        jPanel8.setBackground(new java.awt.Color(255, 255, 255));
        jPanel8.setForeground(new java.awt.Color(0, 255, 204));

        jLabel14.setBackground(new java.awt.Color(255, 255, 255));
        jLabel14.setForeground(new java.awt.Color(0, 0, 0));
        jLabel14.setText("Plat Nomor");

        jButton6.setBackground(new java.awt.Color(255, 255, 255));
        jButton6.setForeground(new java.awt.Color(0, 0, 0));
        jButton6.setText("Ya");

        jLabel18.setBackground(new java.awt.Color(255, 255, 255));
        jLabel18.setForeground(new java.awt.Color(0, 0, 0));
        jLabel18.setText("Apakah Anda Yakin Ingin Menghapus?");

        jButton7.setBackground(new java.awt.Color(255, 255, 255));
        jButton7.setForeground(new java.awt.Color(0, 0, 0));
        jButton7.setText("Tidak");

        inputtxtHapusPlatNomor.setBackground(new java.awt.Color(255, 255, 255));
        inputtxtHapusPlatNomor.setForeground(new java.awt.Color(0, 0, 0));

        jLabel23.setBackground(new java.awt.Color(255, 255, 255));
        jLabel23.setForeground(new java.awt.Color(0, 0, 0));
        jLabel23.setText("Jenis Kendaraan");

        jLabel24.setBackground(new java.awt.Color(255, 255, 255));
        jLabel24.setForeground(new java.awt.Color(0, 0, 0));
        jLabel24.setText("Brand");

        jLabel25.setBackground(new java.awt.Color(255, 255, 255));
        jLabel25.setForeground(new java.awt.Color(0, 0, 0));
        jLabel25.setText("Tipe");

        jLabel26.setBackground(new java.awt.Color(255, 255, 255));
        jLabel26.setForeground(new java.awt.Color(0, 0, 0));
        jLabel26.setText("Tahun");

        jLabel15.setBackground(new java.awt.Color(255, 255, 255));
        jLabel15.setForeground(new java.awt.Color(0, 0, 0));
        jLabel15.setText("Warna");

        jLabel16.setBackground(new java.awt.Color(255, 255, 255));
        jLabel16.setForeground(new java.awt.Color(0, 0, 0));
        jLabel16.setText("Harga Sewa");

        jLabel27.setBackground(new java.awt.Color(255, 255, 255));
        jLabel27.setForeground(new java.awt.Color(0, 0, 0));
        jLabel27.setText("Persen Denda ");

        jLabel28.setBackground(new java.awt.Color(255, 255, 255));
        jLabel28.setForeground(new java.awt.Color(0, 0, 0));
        jLabel28.setText("Status");

        replaceHapusJenisKendaraan.setBackground(new java.awt.Color(255, 255, 255));
        replaceHapusJenisKendaraan.setForeground(new java.awt.Color(0, 0, 0));
        replaceHapusJenisKendaraan.setText("-");

        replaceHapusBrand.setBackground(new java.awt.Color(255, 255, 255));
        replaceHapusBrand.setForeground(new java.awt.Color(0, 0, 0));
        replaceHapusBrand.setText("-");

        replaceHapusTipe.setBackground(new java.awt.Color(255, 255, 255));
        replaceHapusTipe.setForeground(new java.awt.Color(0, 0, 0));
        replaceHapusTipe.setText("-");

        replaceHapusTahun.setBackground(new java.awt.Color(255, 255, 255));
        replaceHapusTahun.setForeground(new java.awt.Color(0, 0, 0));
        replaceHapusTahun.setText("-");

        replaceHapusWarna.setBackground(new java.awt.Color(255, 255, 255));
        replaceHapusWarna.setForeground(new java.awt.Color(0, 0, 0));
        replaceHapusWarna.setText("-");

        replaceHapusHargaSewa.setBackground(new java.awt.Color(255, 255, 255));
        replaceHapusHargaSewa.setForeground(new java.awt.Color(0, 0, 0));
        replaceHapusHargaSewa.setText("-");

        replaceHapusPersenanDenda.setBackground(new java.awt.Color(255, 255, 255));
        replaceHapusPersenanDenda.setForeground(new java.awt.Color(0, 0, 0));
        replaceHapusPersenanDenda.setText("-");

        replaceHapusStatus.setBackground(new java.awt.Color(255, 255, 255));
        replaceHapusStatus.setForeground(new java.awt.Color(0, 0, 0));
        replaceHapusStatus.setText("-");

        jLabel37.setBackground(new java.awt.Color(255, 255, 255));
        jLabel37.setForeground(new java.awt.Color(0, 0, 0));
        jLabel37.setText("Id Kendaraan");

        replaceHapusIdKendaraan.setBackground(new java.awt.Color(255, 255, 255));
        replaceHapusIdKendaraan.setForeground(new java.awt.Color(0, 0, 0));
        replaceHapusIdKendaraan.setText("-");

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jPanel8Layout.createSequentialGroup()
                        .addComponent(jLabel18)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jButton6)
                        .addGap(33, 33, 33)
                        .addComponent(jButton7))
                    .addGroup(jPanel8Layout.createSequentialGroup()
                        .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabel14)
                            .addComponent(jLabel23, javax.swing.GroupLayout.DEFAULT_SIZE, 135, Short.MAX_VALUE)
                            .addComponent(jLabel24)
                            .addComponent(jLabel25)
                            .addComponent(jLabel26)
                            .addComponent(jLabel15)
                            .addComponent(jLabel16)
                            .addComponent(jLabel27)
                            .addComponent(jLabel28)
                            .addComponent(jLabel37, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(35, 35, 35)
                        .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(replaceHapusStatus)
                            .addComponent(replaceHapusPersenanDenda)
                            .addComponent(replaceHapusHargaSewa)
                            .addComponent(replaceHapusWarna)
                            .addComponent(replaceHapusTahun)
                            .addComponent(replaceHapusTipe)
                            .addComponent(replaceHapusBrand)
                            .addComponent(replaceHapusJenisKendaraan)
                            .addComponent(inputtxtHapusPlatNomor, javax.swing.GroupLayout.PREFERRED_SIZE, 367, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(replaceHapusIdKendaraan))))
                .addContainerGap(535, Short.MAX_VALUE))
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel14)
                    .addComponent(inputtxtHapusPlatNomor, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel23)
                    .addComponent(replaceHapusJenisKendaraan))
                .addGap(18, 18, 18)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel37)
                    .addComponent(replaceHapusIdKendaraan))
                .addGap(18, 18, 18)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel24)
                    .addComponent(replaceHapusBrand))
                .addGap(18, 18, 18)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel25)
                    .addComponent(replaceHapusTipe))
                .addGap(18, 18, 18)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel26)
                    .addComponent(replaceHapusTahun))
                .addGap(18, 18, 18)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel15)
                    .addComponent(replaceHapusWarna))
                .addGap(18, 18, 18)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel16)
                    .addComponent(replaceHapusHargaSewa))
                .addGap(18, 18, 18)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel27)
                    .addComponent(replaceHapusPersenanDenda))
                .addGap(18, 18, 18)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel28)
                    .addComponent(replaceHapusStatus))
                .addGap(28, 28, 28)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel18)
                    .addComponent(jButton6)
                    .addComponent(jButton7))
                .addContainerGap(171, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel11Layout = new javax.swing.GroupLayout(jPanel11);
        jPanel11.setLayout(jPanel11Layout);
        jPanel11Layout.setHorizontalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel11Layout.setVerticalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        jTabbedPane1.addTab("Hapus Data Kendaraan", jPanel11);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addComponent(jTabbedPane1)
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addComponent(jTabbedPane1)
                .addContainerGap())
        );

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jButton1)))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(37, 37, 37)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton1)
                    .addComponent(jLabel3))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        // TODO add your handling code here:
        inputtxtIdKendaraan.setText("");
        inputtxtPlatNomor.setText("");
        inputtxtBrand.setText("");
        inputtxtTipe.setText("");
        inputtxtTahun.setText("");
        inputtxtWarna.setText("");
        inputtxtHargaSewa.setText("");
        inputtxtPersenanDenda.setText("");
        inputtxtStatus.setText("");
        inputdropboxtambahJenisKendaraan.setSelectedIndex(0);
    }//GEN-LAST:event_jButton3ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        // TODO add your handling code here:
        //GEN-FIRST:event_jButton2ActionPerformed
          try {
            int idx = inputdropboxtambahJenisKendaraan.getSelectedIndex();
            String jenis = String.valueOf(
                    inputdropboxtambahJenisKendaraan.getSelectedItem()).trim();
            if (idx == 0 || jenis.isEmpty()) {
                throw new IllegalArgumentException("Pilih jenis kendaraan dulu");
            }
            String status = inputtxtStatus.getText().trim();
            if (status.isEmpty()) status = "tersedia";

            kendaraanInterface k = new kendaraanInterface(
                    0,
                    inputtxtPlatNomor.getText(),
                    jenis.toLowerCase(),
                    inputtxtBrand.getText(),
                    inputtxtTipe.getText(),
                    keBulat(inputtxtTahun.getText(), "Tahun"),
                    inputtxtWarna.getText(),
                    keDesimal(inputtxtHargaSewa.getText(), "Harga sewa"),
                    keDesimal(inputtxtPersenanDenda.getText(), "Persenan denda"),
                    status, null);

            controller.tambah(k);
            JOptionPane.showMessageDialog(this, "Kendaraan berhasil ditambahkan");
            jButton3ActionPerformed(null);
            muatTabel();
        } catch (Exception e) {
            tampilError(e);
        }
    }//GEN-LAST:event_jButton2ActionPerformed
    //GEN-LAST:event_jButton2ActionPerformed
    
    private void inputtxtIdKendaraanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_inputtxtIdKendaraanActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_inputtxtIdKendaraanActionPerformed

    private void inputdropboxtambahJenisKendaraanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_inputdropboxtambahJenisKendaraanActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_inputdropboxtambahJenisKendaraanActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        // TODO add your handling code here:
        dispose();
    }//GEN-LAST:event_jButton1ActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new KelolaKendaraan().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JComboBox<String> inputdropboxreadJenisKendaraan;
    private javax.swing.JComboBox<String> inputdropboxtambahJenisKendaraan;
    private javax.swing.JTextField inputtxtBrand;
    private javax.swing.JTextField inputtxtHapusPlatNomor;
    private javax.swing.JTextField inputtxtHargaSewa;
    private javax.swing.JTextField inputtxtIdKendaraan;
    private javax.swing.JTextField inputtxtPersenanDenda;
    private javax.swing.JTextField inputtxtPlatNomor;
    private javax.swing.JTextField inputtxtStatus;
    private javax.swing.JTextField inputtxtTahun;
    private javax.swing.JTextField inputtxtTipe;
    private javax.swing.JTextField inputtxtWarna;
    private javax.swing.JTextField inputtxteditPlatNomor;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JButton jButton6;
    private javax.swing.JButton jButton7;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel37;
    private javax.swing.JLabel jLabel39;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel40;
    private javax.swing.JLabel jLabel41;
    private javax.swing.JLabel jLabel42;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextField replacEditWarna;
    private javax.swing.JTextField replaceEditBrand;
    private javax.swing.JTextField replaceEditHargaSewa;
    private javax.swing.JTextField replaceEditIdKendaraan;
    private javax.swing.JTextField replaceEditJenisKendaraan;
    private javax.swing.JTextField replaceEditPersenanDenda;
    private javax.swing.JTextField replaceEditPlatNomorBaru;
    private javax.swing.JTextField replaceEditTahun;
    private javax.swing.JTextField replaceEditTipe;
    private javax.swing.JLabel replaceHapusBrand;
    private javax.swing.JLabel replaceHapusHargaSewa;
    private javax.swing.JLabel replaceHapusIdKendaraan;
    private javax.swing.JLabel replaceHapusJenisKendaraan;
    private javax.swing.JLabel replaceHapusPersenanDenda;
    private javax.swing.JLabel replaceHapusStatus;
    private javax.swing.JLabel replaceHapusTahun;
    private javax.swing.JLabel replaceHapusTipe;
    private javax.swing.JLabel replaceHapusWarna;
    // End of variables declaration//GEN-END:variables
}
