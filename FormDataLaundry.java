/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package TugasAkhir;

import java.awt.Window;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;


/**
 *
 * @author gumga
 */
public class FormDataLaundry extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FormDataLaundry.class.getName());

    /**
     * Creates new form FormDataLaundry
     */
    public FormDataLaundry() {
        initComponents();
        
        new LaundryController(
        txtNama,
        txtAlamat,
        cmbLayanan,
        txtHarga,
        txtBerat,
        tblTraksaksi,
        btnSimpan,
        btnHapus,
        btnHitung,
        btnKeluar
   );
    }
    
    public final class LaundryController {

    private final JTextField txtNamaCustomer;
    private final JTextField txtAlamatCustomer;
    private final JComboBox<?> cmbJenisLayanan;
    private final JTextField txtHarga;
    private final JTextField txtBerat;
    private final JTable tblTransaksi;
    private final JButton btnSimpan;
    private final JButton btnHapus;
    private final JButton btnHitung;
    private final JButton btnKeluar;

    private DefaultTableModel model;

    private final NumberFormat formatRupiah =
            NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

    public LaundryController(
            JTextField txtNamaCustomer,
            JTextField txtAlamatCustomer,
            JComboBox<?> cmbJenisLayanan,
            JTextField txtHarga,
            JTextField txtBerat,
            JTable tblTransaksi,
            JButton btnSimpan,
            JButton btnHapus,
            JButton btnHitung,
            JButton btnKeluar) {

        this.txtNamaCustomer = txtNamaCustomer;
        this.txtAlamatCustomer = txtAlamatCustomer;
        this.cmbJenisLayanan = cmbJenisLayanan;
        this.txtHarga = txtHarga;
        this.txtBerat = txtBerat;
        this.tblTransaksi = tblTransaksi;
        this.btnSimpan = btnSimpan;
        this.btnHapus = btnHapus;
        this.btnHitung = btnHitung;
        this.btnKeluar = btnKeluar;

        aturTabel();
        pasangAksiTombol();
        tampilkanData();
    }

    private void aturTabel() {
        model = new DefaultTableModel(
                new Object[]{
                    "No", "Nama", "Alamat", "Jenis Layanan",
                    "Berat Laundry", "TotalHarga", "ID_INTERNAL"
                }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            
        };

        tblTransaksi.setModel(model);
        tblTransaksi.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblTransaksi.setAutoCreateRowSorter(true);

        int kolomId = 6;
        tblTransaksi.getColumnModel().getColumn(kolomId).setMinWidth(0);
        tblTransaksi.getColumnModel().getColumn(kolomId).setMaxWidth(0);
        tblTransaksi.getColumnModel().getColumn(kolomId).setPreferredWidth(0);
        tblTransaksi.getColumnModel().getColumn(kolomId).setResizable(false);

        tblTransaksi.getColumnModel().getColumn(0).setPreferredWidth(45);
        tblTransaksi.getColumnModel().getColumn(1).setPreferredWidth(150);
        tblTransaksi.getColumnModel().getColumn(2).setPreferredWidth(190);
        tblTransaksi.getColumnModel().getColumn(3).setPreferredWidth(130);
        tblTransaksi.getColumnModel().getColumn(4).setPreferredWidth(110);
        tblTransaksi.getColumnModel().getColumn(5).setPreferredWidth(140);
    }

    private void pasangAksiTombol() {
        btnHitung.addActionListener(e -> hitungDanTampilkan());
        btnSimpan.addActionListener(e -> simpanTransaksi());
        btnHapus.addActionListener(e -> hapusTransaksi());
        btnKeluar.addActionListener(e -> keluarAplikasi());
    }
    
    private BigDecimal ambilHarga() {
        String teks = txtHarga.getText().trim();
        if (teks.isEmpty()) {
            throw new IllegalArgumentException("Harga per kg harus diisi.");
        }
        if (teks.startsWith("-")) {
            throw new IllegalArgumentException("Harga tidak boleh negatif.");
        }

        // Titik/koma/spasi boleh digunakan sebagai pemisah ribuan.
        String angka = teks.replaceAll("[^0-9]", "");
        if (angka.isEmpty()) {
            throw new IllegalArgumentException("Harga harus berupa angka, contoh: 10000.");
        }

        BigDecimal harga = new BigDecimal(angka);
        if (harga.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Harga per kg harus lebih dari 0.");
        }
        return harga;
    }

    private BigDecimal ambilBerat() {
        String teks = txtBerat.getText().trim().replace(',', '.');
        if (teks.isEmpty()) {
            throw new IllegalArgumentException("Berat laundry harus diisi.");
        }
        if (!teks.matches("[0-9]+(\\.[0-9]{1,3})?")) {
            throw new IllegalArgumentException(
                    "Berat harus berupa angka. Contoh: 2 atau 2,5.");
        }

        BigDecimal berat = new BigDecimal(teks);
        if (berat.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Berat laundry harus lebih dari 0 kg.");
        }
        return berat;
    }

    private DataTransaksi ambilDataDanHitung() {
        String nama = txtNamaCustomer.getText().trim();
        String alamat = txtAlamatCustomer.getText().trim();
        Object pilihanLayanan = cmbJenisLayanan.getSelectedItem();
        String layanan = pilihanLayanan == null ? "" : pilihanLayanan.toString().trim();

        if (nama.isEmpty()) {
            throw new IllegalArgumentException("Nama customer harus diisi.");
        }
        if (alamat.isEmpty()) {
            throw new IllegalArgumentException("Alamat customer harus diisi.");
        }
        if (layanan.isEmpty()) {
            throw new IllegalArgumentException("Pilih jenis layanan terlebih dahulu.");
        }

        BigDecimal harga = ambilHarga();
        BigDecimal berat = ambilBerat();
        BigDecimal total = harga.multiply(berat).setScale(0, RoundingMode.HALF_UP);

        return new DataTransaksi(nama, alamat, layanan, harga, berat, total);
    }

    private void hitungDanTampilkan() {
        try {
            DataTransaksi data = ambilDataDanHitung();
            JOptionPane.showMessageDialog(
                    tblTransaksi,
                    "Nama Customer : " + data.nama
                    + "\nJenis Layanan : " + data.layanan
                    + "\nHarga per Kg  : " + formatRupiah.format(data.harga)
                    + "\nBerat Laundry : " + data.berat.toPlainString() + " kg"
                    + "\n\nTOTAL HARGA  : " + formatRupiah.format(data.total),
                    "Hasil Perhitungan",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException ex) {
            tampilkanPeringatan(ex.getMessage());
        }
    }

    private void simpanTransaksi() {
        final DataTransaksi data;
        try {
            // Hitung ulang agar data yang disimpan selalu sesuai dengan input terakhir.
            data = ambilDataDanHitung();
        } catch (IllegalArgumentException ex) {
            tampilkanPeringatan(ex.getMessage());
            return;
        }

        String sql = "INSERT INTO transaksi_laundry "
                + "(nama_customer, alamat_customer, jenis_layanan, harga_per_kg, berat_kg, total_harga) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, data.nama);
            ps.setString(2, data.alamat);
            ps.setString(3, data.layanan);
            ps.setBigDecimal(4, data.harga);
            ps.setBigDecimal(5, data.berat);
            ps.setBigDecimal(6, data.total);

            ps.executeUpdate();
            tampilkanData();
            bersihkanForm();

            JOptionPane.showMessageDialog(
                    tblTransaksi,
                    "Transaksi berhasil disimpan ke database.\nTotal: "
                    + formatRupiah.format(data.total),
                    "Simpan Berhasil",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (SQLException ex) {
            tampilkanErrorDatabase("Gagal menyimpan transaksi", ex);
        }
    }

    private void tampilkanData() {
        String sql = "SELECT id, nama_customer, alamat_customer, jenis_layanan, "
                + "berat_kg, total_harga FROM transaksi_laundry ORDER BY id DESC";

        model.setRowCount(0);
        int nomor = 1;

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                BigDecimal berat = rs.getBigDecimal("berat_kg");
                BigDecimal total = rs.getBigDecimal("total_harga");

                model.addRow(new Object[]{
                    nomor++,
                    rs.getString("nama_customer"),
                    rs.getString("alamat_customer"),
                    rs.getString("jenis_layanan"),
                    berat.stripTrailingZeros().toPlainString() + " kg",
                    formatRupiah.format(total),
                    rs.getInt("id") // ID disimpan di kolom tersembunyi.
                });
            }
        } catch (SQLException ex) {
            tampilkanErrorDatabase("Gagal mengambil data transaksi", ex);
        }
    }

    private void hapusTransaksi() {
        int barisTampilan = tblTransaksi.getSelectedRow();
        if (barisTampilan == -1) {
            tampilkanPeringatan("Pilih satu transaksi pada tabel terlebih dahulu.");
            return;
        }

        int barisModel = tblTransaksi.convertRowIndexToModel(barisTampilan);
        int id = Integer.parseInt(model.getValueAt(barisModel, 6).toString());
        String nama = model.getValueAt(barisModel, 1).toString();

        int pilihan = JOptionPane.showConfirmDialog(
                tblTransaksi,
                "Hapus transaksi milik " + nama + "?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "DELETE FROM transaksi_laundry WHERE id = ?";
        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            int jumlahTerhapus = ps.executeUpdate();
            if (jumlahTerhapus > 0) {
                tampilkanData();
                JOptionPane.showMessageDialog(
                        tblTransaksi, "Transaksi berhasil dihapus dari database.",
                        "Hapus Berhasil", JOptionPane.INFORMATION_MESSAGE);
            } else {
                tampilkanPeringatan("Data tidak ditemukan. Silakan muat ulang aplikasi.");
                tampilkanData();
            }
        } catch (SQLException ex) {
            tampilkanErrorDatabase("Gagal menghapus transaksi", ex);
        }
    }

    private void bersihkanForm() {
        txtNamaCustomer.setText("");
        txtAlamatCustomer.setText("");
        txtHarga.setText("");
        txtBerat.setText("");
        txtNamaCustomer.requestFocusInWindow();
    }

    private void keluarAplikasi() {
        int pilihan = JOptionPane.showConfirmDialog(
                tblTransaksi,
                "Apakah kamu yakin ingin keluar dari aplikasi?",
                "Konfirmasi Keluar",
                JOptionPane.YES_NO_OPTION);

        if (pilihan == JOptionPane.YES_OPTION) {
            Window window = SwingUtilities.getWindowAncestor(tblTransaksi);
            if (window != null) {
                window.dispose();
            }
        }
    }

    private void tampilkanPeringatan(String pesan) {
        JOptionPane.showMessageDialog(
                tblTransaksi, pesan, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }

    private void tampilkanErrorDatabase(String operasi, SQLException ex) {
        JOptionPane.showMessageDialog(
                tblTransaksi,
                operasi + ".\nPeriksa koneksi MySQL, nama database, tabel, dan password.\n\nDetail: "
                + ex.getMessage(),
                "Kesalahan Database",
                JOptionPane.ERROR_MESSAGE);
    }
    
    private static final class DataTransaksi {
        private final String nama;
        private final String alamat;
        private final String layanan;
        private final BigDecimal harga;
        private final BigDecimal berat;
        private final BigDecimal total;

        private DataTransaksi(String nama, String alamat, String layanan,
                BigDecimal harga, BigDecimal berat, BigDecimal total) {
            this.nama = nama;
            this.alamat = alamat;
            this.layanan = layanan;
            this.harga = harga;
            this.berat = berat;
            this.total = total;
        }
    }
    
    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> {
            new FormDataLaundry().setVisible(true);
        });
    }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        cmbLayanan = new javax.swing.JComboBox<>();
        btnKeluar = new javax.swing.JButton();
        lblHarga = new javax.swing.JLabel();
        txtHarga = new javax.swing.JTextField();
        lblBerat = new javax.swing.JLabel();
        txtBerat = new javax.swing.JTextField();
        btnSimpan = new javax.swing.JButton();
        btnHapus = new javax.swing.JButton();
        btnHitung = new javax.swing.JButton();
        txtNama = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();
        lblNama = new javax.swing.JLabel();
        lblAlamat = new javax.swing.JLabel();
        txtAlamat = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblTraksaksi = new javax.swing.JTable();
        lblLayanan = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(255, 255, 0));

        cmbLayanan.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Cuci Kering", "Cuci Basah", "Cuci Kering Setrika", "Setrika saja", "Cuci Express" }));

        btnKeluar.setBackground(new java.awt.Color(255, 255, 153));
        btnKeluar.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnKeluar.setText("Keluar");

        lblHarga.setText("Harga (per Kg)");

        txtHarga.addActionListener(this::txtHargaActionPerformed);

        lblBerat.setText("Berat Laundry  (Kg)");

        txtBerat.addActionListener(this::txtBeratActionPerformed);

        btnSimpan.setBackground(new java.awt.Color(255, 255, 153));
        btnSimpan.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnSimpan.setText("Simpan");
        btnSimpan.addActionListener(this::btnSimpanActionPerformed);

        btnHapus.setBackground(new java.awt.Color(255, 255, 153));
        btnHapus.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnHapus.setText("Hapus");
        btnHapus.addActionListener(this::btnHapusActionPerformed);

        btnHitung.setBackground(new java.awt.Color(255, 255, 153));
        btnHitung.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnHitung.setText("Hitung");
        btnHitung.addActionListener(this::btnHitungActionPerformed);

        txtNama.addActionListener(this::txtNamaActionPerformed);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setText("DATA TRANSAKSI");

        lblNama.setText("Nama ");

        lblAlamat.setText("Alamat Customer");

        tblTraksaksi.setAutoCreateRowSorter(true);
        tblTraksaksi.setBackground(new java.awt.Color(255, 255, 0));
        tblTraksaksi.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "No", "Nama", "Alamat", "Jenis Layanan", "Berat Laundry", "TotalHarga"
            }
        ));
        jScrollPane1.setViewportView(tblTraksaksi);

        lblLayanan.setText("Jenis Layanan");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(4, 4, 4)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 833, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(btnSimpan)
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                        .addComponent(lblAlamat, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(lblNama, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(lblLayanan, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(lblBerat, javax.swing.GroupLayout.DEFAULT_SIZE, 222, Short.MAX_VALUE)
                                        .addComponent(lblHarga, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addGap(60, 60, 60)
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                            .addComponent(txtAlamat)
                                            .addComponent(cmbLayanan, 0, 370, Short.MAX_VALUE)
                                            .addComponent(txtHarga)
                                            .addComponent(txtBerat)
                                            .addComponent(txtNama)))
                                    .addGroup(layout.createSequentialGroup()
                                        .addGap(42, 42, 42)
                                        .addComponent(btnHapus)
                                        .addGap(39, 39, 39)
                                        .addComponent(btnHitung)
                                        .addGap(41, 41, 41)
                                        .addComponent(btnKeluar))))
                            .addGroup(layout.createSequentialGroup()
                                .addGap(357, 357, 357)
                                .addComponent(jLabel1)))
                        .addGap(181, 181, 181)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblNama)
                    .addComponent(txtNama, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblAlamat)
                    .addComponent(txtAlamat, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblLayanan, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(cmbLayanan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(15, 15, 15)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtHarga, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblHarga))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblBerat)
                    .addComponent(txtBerat, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSimpan)
                    .addComponent(btnHapus)
                    .addComponent(btnHitung)
                    .addComponent(btnKeluar))
                .addGap(61, 61, 61)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 378, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtHargaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtHargaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtHargaActionPerformed

    private void txtBeratActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtBeratActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtBeratActionPerformed

    private void btnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanActionPerformed

    }//GEN-LAST:event_btnSimpanActionPerformed

    private void btnHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnHapusActionPerformed

    private void btnHitungActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHitungActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnHitungActionPerformed

    private void txtNamaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNamaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNamaActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new FormDataLaundry().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnHitung;
    private javax.swing.JButton btnKeluar;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JComboBox<String> cmbLayanan;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblAlamat;
    private javax.swing.JLabel lblBerat;
    private javax.swing.JLabel lblHarga;
    private javax.swing.JLabel lblLayanan;
    private javax.swing.JLabel lblNama;
    private javax.swing.JTable tblTraksaksi;
    private javax.swing.JTextField txtAlamat;
    private javax.swing.JTextField txtBerat;
    private javax.swing.JTextField txtHarga;
    private javax.swing.JTextField txtNama;
    // End of variables declaration//GEN-END:variables
}
