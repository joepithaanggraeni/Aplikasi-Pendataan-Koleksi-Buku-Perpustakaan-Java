package uas;

import java.awt.*;
import java.sql.*;
import javax.swing.*;

public class FormLogin extends JFrame {

    private static final Color NAVY  = new Color(0x1E3A5F);
    private static final Color GOLD  = new Color(0xC9A227);
    private static final Color CREAM = new Color(0xF4F1EA);

    private JTextField txtUser;
    private JPasswordField txtPass;
    private JButton btnLogin, btnCancel;

    public FormLogin() {
        super("Form Login");
        initKomponen();
    }

    private void initKomponen() {
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        JPanel root = new JPanel(null);
        root.setBackground(CREAM);
        root.setPreferredSize(new Dimension(420, 330));
        setContentPane(root);

        JPanel strip = new JPanel();
        strip.setBackground(GOLD);
        strip.setBounds(0, 0, 420, 5);
        root.add(strip);

        JPanel logo = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(NAVY);
                g2.fillOval(0, 0, 50, 50);
                g2.setColor(GOLD);
                g2.setFont(new Font("Serif", Font.BOLD, 26));
                g2.drawString("B", 17, 34);
            }
        };
        logo.setOpaque(false);
        logo.setBounds(185, 18, 50, 50);
        root.add(logo);

        JLabel l1 = new JLabel("Selamat Datang di Aplikasi", SwingConstants.CENTER);
        l1.setFont(new Font("Segoe UI", Font.BOLD, 16));
        l1.setForeground(NAVY);
        l1.setBounds(0, 75, 420, 22);
        root.add(l1);

        JLabel l2 = new JLabel("Perpustakaan Buku", SwingConstants.CENTER);
        l2.setFont(new Font("Segoe UI", Font.BOLD, 16));
        l2.setForeground(NAVY);
        l2.setBounds(0, 97, 420, 22);
        root.add(l2);

        JLabel l3 = new JLabel("Pemrograman Java II", SwingConstants.CENTER);
        l3.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        l3.setForeground(new Color(0x5B6B7F));
        l3.setBounds(0, 120, 420, 18);
        root.add(l3);

        JLabel lu = new JLabel("Username");
        lu.setForeground(NAVY);
        lu.setBounds(60, 160, 80, 28);
        root.add(lu);

        txtUser = new JTextField();
        txtUser.setBounds(145, 160, 210, 28);
        root.add(txtUser);

        JLabel lp = new JLabel("Password");
        lp.setForeground(NAVY);
        lp.setBounds(60, 200, 80, 28);
        root.add(lp);

        txtPass = new JPasswordField();
        txtPass.setBounds(145, 200, 210, 28);
        root.add(txtPass);

        btnLogin = tombol("Login", NAVY);
        btnLogin.setBounds(120, 255, 85, 32);
        btnLogin.addActionListener(e -> prosesLogin());
        root.add(btnLogin);

        btnCancel = tombol("Cancel", new Color(0x7A8794));
        btnCancel.setBounds(215, 255, 85, 32);
        btnCancel.addActionListener(e -> prosesCancel());
        root.add(btnCancel);

        getRootPane().setDefaultButton(btnLogin);
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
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

    private void prosesLogin() {
        String user = txtUser.getText().trim();
        String pass = new String(txtPass.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username dan Password tidak boleh kosong!",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String sql = "SELECT username FROM tb_login WHERE username = ? AND password = ?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, user);
            ps.setString(2, pass);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    JOptionPane.showMessageDialog(this, "Login berhasil! Selamat datang, " + user + ".",
                            "Informasi", JOptionPane.INFORMATION_MESSAGE);
                    new FormBuku().setVisible(true);
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Username atau Password salah!",
                            "Login Gagal", JOptionPane.ERROR_MESSAGE);
                    txtPass.setText("");
                    txtPass.requestFocus();
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Koneksi database gagal!\n" + ex.getMessage(),
                    "Error Koneksi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void prosesCancel() {
        int p = JOptionPane.showConfirmDialog(this, "Yakin ingin keluar dari aplikasi?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (p == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FormLogin().setVisible(true));
    }
}