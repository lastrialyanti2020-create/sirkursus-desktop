package view;

import dao.PesertaDAO;
import model.Peserta;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class MasterPeserta extends JFrame {

    // Komponen Form Input
    private JTextField txtNim, txtNama, txtProdi, txtNoHp, txtEmail, txtCari;
    private JRadioButton rbLaki, rbPerempuan;
    private ButtonGroup buttonGroupJenisKelamin;
    private JButton btnSimpan, btnUbah, btnHapus, btnReset, btnCetak, btnCari;
    private JTable tblPeserta;
    private DefaultTableModel tableModel;

    // Object DAO & State ID
    private final PesertaDAO dao = new PesertaDAO();
    private int selectedId = -1;

    public MasterPeserta() {
        Tema.pasang();
        initComponents();
        configureTable();
        loadTable();
        clearForm();
    }

    private void initComponents() {
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setTitle("Master Data Peserta - SIKURSUS Desktop");

        // ----- kolom isian -----
        txtNim = Tema.gayaField(new JTextField());
        txtNama = Tema.gayaField(new JTextField());
        txtProdi = Tema.gayaField(new JTextField());
        txtNoHp = Tema.gayaField(new JTextField());
        txtEmail = Tema.gayaField(new JTextField());
        txtCari = Tema.gayaField(new JTextField());
        txtCari.setToolTipText("Cari berdasarkan NIM, nama, atau prodi");

        // ----- jenis kelamin -----
        rbLaki = Tema.gayaPilihan(new JRadioButton("Laki-laki"));
        rbPerempuan = Tema.gayaPilihan(new JRadioButton("Perempuan"));
        buttonGroupJenisKelamin = new ButtonGroup();
        buttonGroupJenisKelamin.add(rbLaki);
        buttonGroupJenisKelamin.add(rbPerempuan);

        JPanel panelJenis = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panelJenis.setOpaque(false);
        rbLaki.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 18));
        panelJenis.add(rbLaki);
        panelJenis.add(rbPerempuan);

        // ----- tombol aksi -----
        btnSimpan = Tema.tombolUtama("Simpan");
        btnUbah = Tema.tombolUtama("Ubah");
        btnHapus = Tema.tombolBahaya("Hapus");
        btnReset = Tema.tombolSekunder("Reset");
        btnCetak = Tema.tombolSekunder("Cetak Semua");
        btnCari = Tema.tombolUtama("Cari");

        JPanel kartuForm = Tema.kartuForm("Form Peserta",
                new String[]{"NIM", "Nama Peserta", "Jenis Kelamin", "Program Studi", "Nomor HP", "Email"},
                new JComponent[]{txtNim, txtNama, panelJenis, txtProdi, txtNoHp, txtEmail},
                btnSimpan, btnUbah, btnHapus, btnReset, btnCetak);

        // ----- tabel + pencarian -----
        tblPeserta = new JTable();

        JPanel bilahCari = Tema.bilahCari(txtCari, btnCari);

        // Popup Menu Master Peserta
        javax.swing.JPopupMenu popupMenu = new javax.swing.JPopupMenu();
        javax.swing.JMenuItem menuUbah = new javax.swing.JMenuItem("Ubah Data");
        javax.swing.JMenuItem menuHapus = new javax.swing.JMenuItem("Hapus Data");
        popupMenu.add(menuUbah);
        popupMenu.add(menuHapus);
        tblPeserta.setComponentPopupMenu(popupMenu);

        JPanel kartuTabel = Tema.kartuTabel("Data Peserta", tblPeserta, bilahCari);

        Tema.susunHalaman(this, "Master Data Peserta",
                "Kelola data peserta: tambah, ubah, hapus, cari, dan cetak laporan",
                kartuForm, kartuTabel);

        // Event Listener Tombol
        btnSimpan.addActionListener(e -> btnSimpanActionPerformed());
        btnUbah.addActionListener(e -> btnUbahActionPerformed());
        btnHapus.addActionListener(e -> btnHapusActionPerformed());
        btnReset.addActionListener(e -> btnResetActionPerformed());
        btnCari.addActionListener(e -> btnCariActionPerformed());
        txtCari.addActionListener(e -> btnCariActionPerformed());
        btnCetak.addActionListener(e -> report.ReportService.tampilkanLaporanPeserta());

        // Event Klik Baris Tabel
        tblPeserta.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                tblPesertaMouseClicked();
            }
        });
    }

    private void configureTable() {
        tableModel = new DefaultTableModel(
                new Object[]{"ID", "NIM", "Nama", "JK", "Prodi", "No. HP", "Email"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblPeserta.setModel(tableModel);
        tblPeserta.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        //                     ID  NIM  Nama  JK  Prodi No.HP Email
        Tema.aturKolom(tblPeserta, 50, 100, 170, 50, 150, 120, 200);
    }

    private void fillTable(List<Peserta> data) {
        tableModel.setRowCount(0);
        for (Peserta p : data) {
            tableModel.addRow(new Object[]{
                p.getId(),
                p.getNim(),
                p.getNama(),
                p.getJenisKelamin(),
                p.getProdi(),
                p.getNoHp(),
                p.getEmail()
            });
        }
    }

    private void loadTable() {
        try {
            fillTable(dao.findAll());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshData() {
        loadTable();
        clearForm();
        txtCari.setText("");
    }

    private String getJenisKelamin() {
        if (rbLaki.isSelected()) return "L";
        if (rbPerempuan.isSelected()) return "P";
        return null;
    }

    private boolean validateForm() {
        if (txtNim.getText().trim().isEmpty() ||
            txtNama.getText().trim().isEmpty() ||
            txtProdi.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "NIM, Nama, dan Prodi wajib diisi.", 
                    "Validasi Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (getJenisKelamin() == null) {
            JOptionPane.showMessageDialog(this, "Pilih jenis kelamin.", 
                    "Validasi Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private Peserta getFormData() {
        Peserta p = new Peserta();
        p.setId(selectedId);
        p.setNim(txtNim.getText().trim());
        p.setNama(txtNama.getText().trim());
        p.setJenisKelamin(getJenisKelamin());
        p.setProdi(txtProdi.getText().trim());
        p.setNoHp(txtNoHp.getText().trim());
        p.setEmail(txtEmail.getText().trim());
        return p;
    }

    private void clearForm() {
        selectedId = -1;
        txtNim.setText("");
        txtNama.setText("");
        buttonGroupJenisKelamin.clearSelection();
        txtProdi.setText("");
        txtNoHp.setText("");
        txtEmail.setText("");
        tblPeserta.clearSelection();
        
        btnUbah.setEnabled(false);
        btnHapus.setEnabled(false);
        txtNim.requestFocus();
    }

    private void tblPesertaMouseClicked() {
        int row = tblPeserta.getSelectedRow();
        if (row == -1) return;

        selectedId = Integer.parseInt(tblPeserta.getValueAt(row, 0).toString());
        txtNim.setText(tblPeserta.getValueAt(row, 1).toString());
        txtNama.setText(tblPeserta.getValueAt(row, 2).toString());
        
        String jk = tblPeserta.getValueAt(row, 3).toString();
        rbLaki.setSelected("L".equalsIgnoreCase(jk));
        rbPerempuan.setSelected("P".equalsIgnoreCase(jk));

        txtProdi.setText(tblPeserta.getValueAt(row, 4).toString());
        txtNoHp.setText(tblPeserta.getValueAt(row, 5) != null ? tblPeserta.getValueAt(row, 5).toString() : "");
        txtEmail.setText(tblPeserta.getValueAt(row, 6) != null ? tblPeserta.getValueAt(row, 6).toString() : "");

        btnUbah.setEnabled(true);
        btnHapus.setEnabled(true);
    }

    private void btnSimpanActionPerformed() {
        if (!validateForm()) return;

        try {
            Peserta p = getFormData();
            if (dao.insert(p)) {
                JOptionPane.showMessageDialog(this, "Data peserta berhasil disimpan.", 
                        "Sukses", JOptionPane.INFORMATION_MESSAGE);
                refreshData();
            } else {
                JOptionPane.showMessageDialog(this, "Data tidak tersimpan.", 
                        "Informasi", JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan data:\n" + ex.getMessage(), 
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btnUbahActionPerformed() {
        if (selectedId <= 0) {
            JOptionPane.showMessageDialog(this, "Pilih data peserta pada tabel terlebih dahulu.", 
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!validateForm()) return;

        try {
            Peserta p = getFormData();
            if (dao.update(p)) {
                JOptionPane.showMessageDialog(this, "Data peserta berhasil diubah.", 
                        "Sukses", JOptionPane.INFORMATION_MESSAGE);
                refreshData();
            } else {
                JOptionPane.showMessageDialog(this, "Data tidak ditemukan atau tidak berubah.", 
                        "Informasi", JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal mengubah data:\n" + ex.getMessage(), 
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btnHapusActionPerformed() {
        if (selectedId <= 0) {
            JOptionPane.showMessageDialog(this, "Pilih data peserta yang akan dihapus.", 
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String nama = txtNama.getText().trim();
        int jawab = JOptionPane.showConfirmDialog(
                this,
                "Yakin menghapus peserta: " + nama + "?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (jawab != JOptionPane.YES_OPTION) return;

        try {
            if (dao.delete(selectedId)) {
                JOptionPane.showMessageDialog(this, "Data peserta berhasil dihapus.", 
                        "Sukses", JOptionPane.INFORMATION_MESSAGE);
                refreshData();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menghapus data:\n" + ex.getMessage(), 
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btnCariActionPerformed() {
        String keyword = txtCari.getText().trim();
        try {
            if (keyword.isEmpty()) {
                loadTable();
            } else {
                fillTable(dao.search(keyword));
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Pencarian gagal:\n" + ex.getMessage(), 
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btnResetActionPerformed() {
        int jawab = JOptionPane.showConfirmDialog(
                this,
                "Apakah Anda yakin ingin mereset form dan pencarian?",
                "Konfirmasi Reset",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (jawab != JOptionPane.YES_OPTION) {
            return;
        }

        txtCari.setText("");
        loadTable();
        clearForm();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MasterPeserta().setVisible(true));
    }
}