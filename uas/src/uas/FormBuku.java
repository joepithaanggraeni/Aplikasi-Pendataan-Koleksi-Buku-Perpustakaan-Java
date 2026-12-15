package uas;

import com.toedter.calendar.JDateChooser;
import java.awt.*;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import javax.swing.table.*;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.view.JasperViewer;

public class FormBuku extends JFrame {

    private static final Color NAVY    = new Color(0x1E3A5F);
    private static final Color GOLD    = new Color(0xC9A227);
    private static final Color BG      = new Color(0xF4F7FB);
    private static final Color ROW_ALT = new Color(0xEAF0F8);
    private static final Color SELECT  = new Color(0xFFF3C4);
    private static final Color HIJAU   = new Color(0x2E7D32);
    private static final Color ORANYE  = new Color(0xEF6C00);
    private static final Color MERAH   = new Color(0xC62828);
    private static final Color ABU     = new Color(0x607D8B);
    private static final Color BIRU    = new Color(0x1565C0);
    private static final Color UNGU    = new Color(0x6A1B9A);

    private JTextField txtKode, txtJudul, txtPengarang, txtPenerbit, txtCari;
    private JRadioButton rbBaik, rbRusak;
    private final ButtonGroup grpKondisi = new ButtonGroup();
    private JDateChooser dcTglMasuk;
    private JComboBox<String> cmbKategori, cmbStatus;
    private JTextArea txtKeterangan;
    private JButton btnSimpan, btnUbah, btnHapus, btnReset, btnCari, btnCetak;
    private JTable tblBuku;
    private DefaultTableModel model;

    private String kodeDipilih = null;

    public FormBuku() {
        super("Form Input Data Buku Perpustakaan");
        initKomponen();
        tampilData("");
    }

    // ===================== DESAIN GUI =====================
    private void initKomponen() {
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        JPanel root = new JPanel(null);
        root.setBackground(BG);
        root.setPreferredSize(new Dimension(1000, 570));
        setContentPane(root);

        JPanel header = new JPanel(null);
        header.setBackground(NAVY);
        header.setBounds(0, 0, 1000, 52);
        JLabel judul = new JLabel("APLIKASI PENDATAAN KOLEKSI BUKU PERPUSTAKAAN");
        judul.setFont(new Font("Segoe UI", Font.BOLD, 18));
        judul.setForeground(Color.WHITE);
        judul.setBounds(20, 0, 800, 52);
        header.add(judul);
        root.add(header);

        JPanel strip = new JPanel();
        strip.setBackground(GOLD);
        strip.setBounds(0, 52, 1000, 4);
        root.add(strip);

        JPanel pnlForm = new JPanel(null);
        pnlForm.setBackground(Color.WHITE);
        TitledBorder tb = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(NAVY, 1), "Form Input Data Buku");
        tb.setTitleColor(NAVY);
        tb.setTitleFont(new Font("Segoe UI", Font.BOLD, 13));
        pnlForm.setBorder(tb);
        pnlForm.setBounds(15, 70, 300, 480);
        root.add(pnlForm);

        int y = 30;
        tambahLabel(pnlForm, "Kode Buku", y);
        txtKode = new JTextField();
        txtKode.setBounds(105, y, 180, 26);
        pnlForm.add(txtKode);

        y += 40;
        tambahLabel(pnlForm, "Judul", y);
        txtJudul = new JTextField();
        txtJudul.setBounds(105, y, 180, 26);
        pnlForm.add(txtJudul);

        y += 40;
        tambahLabel(pnlForm, "Pengarang", y);
        txtPengarang = new JTextField();
        txtPengarang.setBounds(105, y, 180, 26);
        pnlForm.add(txtPengarang);

        y += 40;
        tambahLabel(pnlForm, "Penerbit", y);
        txtPenerbit = new JTextField();
        txtPenerbit.setBounds(105, y, 180, 26);
        pnlForm.add(txtPenerbit);

        y += 40;
        tambahLabel(pnlForm, "Kondisi", y);
        rbBaik = new JRadioButton("Baik");
        rbRusak = new JRadioButton("Rusak");
        rbBaik.setBackground(Color.WHITE);
        rbRusak.setBackground(Color.WHITE);
        rbBaik.setBounds(105, y, 70, 26);
        rbRusak.setBounds(180, y, 80, 26);
        grpKondisi.add(rbBaik);
        grpKondisi.add(rbRusak);
        pnlForm.add(rbBaik);
        pnlForm.add(rbRusak);

        y += 40;
        tambahLabel(pnlForm, "Tgl Masuk", y);
        dcTglMasuk = new JDateChooser();
        dcTglMasuk.setDateFormatString("yyyy/MM/dd");
        dcTglMasuk.setBounds(105, y, 180, 26);
        pnlForm.add(dcTglMasuk);

        y += 40;
        tambahLabel(pnlForm, "Kategori", y);
        cmbKategori = new JComboBox<>(new String[]{
            "-- Pilih Kategori --", "Fiksi", "Non-Fiksi", "Ilmu Komputer",
            "Sains", "Sejarah", "Agama", "Pendidikan"});
        cmbKategori.setBounds(105, y, 180, 26);
        pnlForm.add(cmbKategori);

        y += 40;
        tambahLabel(pnlForm, "Status", y);
        cmbStatus = new JComboBox<>(new String[]{"Tersedia", "Dipinjam", "Hilang"});
        cmbStatus.setBounds(105, y, 180, 26);
        pnlForm.add(cmbStatus);

        y += 40;
        tambahLabel(pnlForm, "Keterangan", y);
        txtKeterangan = new JTextArea();
        txtKeterangan.setLineWrap(true);
        txtKeterangan.setWrapStyleWord(true);
        JScrollPane spKet = new JScrollPane(txtKeterangan);
        spKet.setBounds(105, y, 180, 90);
        pnlForm.add(spKet);

        btnSimpan = tombol("Simpan", HIJAU);
        btnSimpan.setBounds(330, 70, 80, 30);
        btnUbah = tombol("Ubah", ORANYE);
        btnUbah.setBounds(415, 70, 80, 30);
        btnHapus = tombol("Hapus", MERAH);
        btnHapus.setBounds(500, 70, 80, 30);
        btnReset = tombol("Reset", ABU);
        btnReset.setBounds(585, 70, 80, 30);

        txtCari = new JTextField();
        txtCari.setToolTipText("Ketik untuk mencari (otomatis)");
        txtCari.setBounds(680, 70, 165, 30);
        txtCari.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x9FB1C7)),
                BorderFactory.createEmptyBorder(0, 6, 0, 6)));

        btnCari = tombol("Cari", BIRU);
        btnCari.setBounds(850, 70, 60, 30);
        btnCetak = tombol("Cetak", UNGU);
        btnCetak.setBounds(915, 70, 70, 30);

        root.add(btnSimpan);
        root.add(btnUbah);
        root.add(btnHapus);
        root.add(btnReset);
        root.add(txtCari);
        root.add(btnCari);
        root.add(btnCetak);

        model = new DefaultTableModel(new Object[]{
            "Kode", "Judul", "Pengarang", "Penerbit", "Kondisi",
            "Tgl Masuk", "Kategori", "Status", "Keterangan"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        tblBuku = new JTable(model);
        tblBuku.setRowHeight(24);
        tblBuku.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        tblBuku.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblBuku.setGridColor(new Color(0xD0D9E6));
        int[] lebar = {60, 170, 120, 110, 60, 85, 100, 70, 160};
        for (int i = 0; i < lebar.length; i++) {
            tblBuku.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }
        tblBuku.getTableHeader().setBackground(NAVY);
        tblBuku.getTableHeader().setForeground(Color.WHITE);
        tblBuku.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tblBuku.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                if (sel) {
                    comp.setBackground(SELECT);
                    comp.setForeground(Color.BLACK);
                } else {
                    comp.setBackground(r % 2 == 0 ? Color.WHITE : ROW_ALT);
                    comp.setForeground(new Color(0x1B2733));
                }
                return comp;
            }
        });
        JScrollPane spTabel = new JScrollPane(tblBuku);
        spTabel.setBorder(BorderFactory.createLineBorder(NAVY, 1));
        spTabel.getViewport().setBackground(Color.WHITE);
        spTabel.setBounds(330, 110, 655, 440);
        root.add(spTabel);

        pasangEvent();

        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private void tambahLabel(JPanel p, String teks, int y) {
        JLabel l = new JLabel(teks);
        l.setForeground(NAVY);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        l.setBounds(15, y, 85, 26);
        p.add(l);
    }

    private JButton tombol(String teks, Color warna) {
        JButton b = new JButton(teks);
        b.setBackground(warna);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // ===================== EVENT =====================
    private void pasangEvent() {
        btnSimpan.addActionListener(e -> simpan());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnReset.addActionListener(e -> resetForm());
        btnCari.addActionListener(e -> tampilData(txtCari.getText().trim()));
        btnCetak.addActionListener(e -> cetak());

        txtCari.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e)  { tampilData(txtCari.getText().trim()); }
            @Override public void removeUpdate(DocumentEvent e)  { tampilData(txtCari.getText().trim()); }
            @Override public void changedUpdate(DocumentEvent e) { tampilData(txtCari.getText().trim()); }
        });

        tblBuku.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int r = tblBuku.getSelectedRow();
                if (r >= 0) {
                    isiFormDariTabel(r);
                }
            }
        });
    }

    // ===================== LOGIKA DATA =====================
    private void tampilData(String keyword) {
        model.setRowCount(0);
        String sql = "SELECT * FROM tb_buku WHERE kode_buku LIKE ? OR judul_buku LIKE ? "
                + "OR pengarang LIKE ? OR penerbit LIKE ? OR kategori LIKE ? OR status LIKE ? "
                + "ORDER BY kode_buku";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            String k = "%" + keyword + "%";
            for (int i = 1; i <= 6; i++) {
                ps.setString(i, k);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getString("kode_buku"),
                        rs.getString("judul_buku"),
                        rs.getString("pengarang"),
                        rs.getString("penerbit"),
                        rs.getString("kondisi"),
                        rs.getString("tgl_masuk"),
                        rs.getString("kategori"),
                        rs.getString("status"),
                        rs.getString("keterangan")
                    });
                }
            }
        } catch (SQLException ex) {
            errorKoneksi(ex);
        }
    }

    private void isiFormDariTabel(int r) {
        kodeDipilih = model.getValueAt(r, 0).toString();
        txtKode.setText(kodeDipilih);
        txtKode.setEditable(false);
        txtJudul.setText(model.getValueAt(r, 1).toString());
        txtPengarang.setText(model.getValueAt(r, 2).toString());
        txtPenerbit.setText(model.getValueAt(r, 3).toString());

        String kondisi = model.getValueAt(r, 4).toString();
        rbBaik.setSelected(kondisi.equals("Baik"));
        rbRusak.setSelected(kondisi.equals("Rusak"));

        dcTglMasuk.setDate(java.sql.Date.valueOf(model.getValueAt(r, 5).toString()));
        cmbKategori.setSelectedItem(model.getValueAt(r, 6).toString());
        cmbStatus.setSelectedItem(model.getValueAt(r, 7).toString());
        Object ket = model.getValueAt(r, 8);
        txtKeterangan.setText(ket == null ? "" : ket.toString());
    }

    private boolean inputValid() {
        if (txtKode.getText().trim().isEmpty()
                || txtJudul.getText().trim().isEmpty()
                || txtPengarang.getText().trim().isEmpty()
                || txtPenerbit.getText().trim().isEmpty()
                || (!rbBaik.isSelected() && !rbRusak.isSelected())
                || dcTglMasuk.getDate() == null
                || cmbKategori.getSelectedIndex() == 0) {
            JOptionPane.showMessageDialog(this,
                    "Data belum lengkap! Semua kolom wajib diisi\n(kecuali Keterangan).",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private String kondisiTerpilih() {
        return rbBaik.isSelected() ? "Baik" : "Rusak";
    }

    private java.sql.Date tanggalTerpilih() {
        return new java.sql.Date(dcTglMasuk.getDate().getTime());
    }

    private void simpan() {
        if (!inputValid()) {
            return;
        }
        int p = JOptionPane.showConfirmDialog(this, "Simpan data buku ini?",
                "Konfirmasi Simpan", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (p != JOptionPane.YES_OPTION) {
            return;
        }
        String sql = "INSERT INTO tb_buku (kode_buku, judul_buku, pengarang, penerbit, "
                + "kondisi, tgl_masuk, kategori, status, keterangan) VALUES (?,?,?,?,?,?,?,?,?)";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, txtKode.getText().trim());
            ps.setString(2, txtJudul.getText().trim());
            ps.setString(3, txtPengarang.getText().trim());
            ps.setString(4, txtPenerbit.getText().trim());
            ps.setString(5, kondisiTerpilih());
            ps.setDate(6, tanggalTerpilih());
            ps.setString(7, cmbKategori.getSelectedItem().toString());
            ps.setString(8, cmbStatus.getSelectedItem().toString());
            ps.setString(9, txtKeterangan.getText().trim());
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data berhasil disimpan!",
                    "Informasi", JOptionPane.INFORMATION_MESSAGE);
            resetForm();
        } catch (SQLIntegrityConstraintViolationException ex) {
            JOptionPane.showMessageDialog(this, "Kode buku sudah terdaftar, gunakan kode lain!",
                    "Gagal Simpan", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            errorKoneksi(ex);
        }
    }

    private void ubah() {
        if (kodeDipilih == null) {
            JOptionPane.showMessageDialog(this, "Pilih dulu data pada tabel yang akan diubah!",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!inputValid()) {
            return;
        }
        int p = JOptionPane.showConfirmDialog(this, "Ubah data buku " + kodeDipilih + "?",
                "Konfirmasi Ubah", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (p != JOptionPane.YES_OPTION) {
            return;
        }
        String sql = "UPDATE tb_buku SET judul_buku=?, pengarang=?, penerbit=?, kondisi=?, "
                + "tgl_masuk=?, kategori=?, status=?, keterangan=? WHERE kode_buku=?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, txtJudul.getText().trim());
            ps.setString(2, txtPengarang.getText().trim());
            ps.setString(3, txtPenerbit.getText().trim());
            ps.setString(4, kondisiTerpilih());
            ps.setDate(5, tanggalTerpilih());
            ps.setString(6, cmbKategori.getSelectedItem().toString());
            ps.setString(7, cmbStatus.getSelectedItem().toString());
            ps.setString(8, txtKeterangan.getText().trim());
            ps.setString(9, kodeDipilih);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data berhasil diubah!",
                    "Informasi", JOptionPane.INFORMATION_MESSAGE);
            resetForm();
        } catch (SQLException ex) {
            errorKoneksi(ex);
        }
    }

    private void hapus() {
        if (kodeDipilih == null) {
            JOptionPane.showMessageDialog(this, "Pilih dulu data pada tabel yang akan dihapus!",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int p = JOptionPane.showConfirmDialog(this,
                "Yakin ingin menghapus buku " + kodeDipilih + "?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (p != JOptionPane.YES_OPTION) {
            return;
        }
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM tb_buku WHERE kode_buku=?")) {
            ps.setString(1, kodeDipilih);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data berhasil dihapus!",
                    "Informasi", JOptionPane.INFORMATION_MESSAGE);
            resetForm();
        } catch (SQLException ex) {
            errorKoneksi(ex);
        }
    }

    private void resetForm() {
        txtKode.setText("");
        txtKode.setEditable(true);
        txtJudul.setText("");
        txtPengarang.setText("");
        txtPenerbit.setText("");
        grpKondisi.clearSelection();
        dcTglMasuk.setDate(null);
        cmbKategori.setSelectedIndex(0);
        cmbStatus.setSelectedIndex(0);
        txtKeterangan.setText("");
        kodeDipilih = null;
        txtCari.setText("");
        tampilData("");
        tblBuku.clearSelection();
        txtKode.requestFocus();
    }

    // ===================== CETAK (JasperReports) =====================
    private void cetak() {
        try (Connection c = Koneksi.getConnection()) {
            JasperReport laporan = JasperCompileManager.compileReport("laporan_buku.xml");
            Map<String, Object> param = new HashMap<>();
            JasperPrint print = JasperFillManager.fillReport(laporan, param, c);
            JasperViewer.viewReport(print, false);
        } catch (SQLException ex) {
            errorKoneksi(ex);
        } catch (JRException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal membuat laporan!\n" + ex.getMessage(),
                    "Error Laporan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void errorKoneksi(SQLException ex) {
        JOptionPane.showMessageDialog(this,
                "Terjadi kesalahan database/koneksi!\n" + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
    }
}