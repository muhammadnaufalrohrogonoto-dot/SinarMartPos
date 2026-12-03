
package com.sinarmart.view;

import com.sinarmart.model.Pengguna;
import com.sinarmart.model.Pemilik;
import com.sinarmart.model.Kasir;
import com.sinarmart.model.AdminGudang;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class LoginFrame extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;

    private final List<Pengguna> daftarPengguna = new ArrayList<>();

    public LoginFrame() {
        isiAkunDemo();
        buatTampilan();

        setTitle("Login - Sinar Mart POS");
        setSize(420, 430);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
    }

    private void isiAkunDemo() {
        daftarPengguna.add(new Pemilik("pemilik", "pemilik123"));
        daftarPengguna.add(new Kasir("kasir", "kasir123"));
        daftarPengguna.add(new AdminGudang("gudang", "gudang123"));
    }

    private void buatTampilan() {
        JPanel panel = new JPanel();
        panel.setBackground(new Color(245, 247, 250));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel judul = new JLabel("SINAR MART POS");
        judul.setFont(new Font("Arial", Font.BOLD, 25));
        judul.setForeground(new Color(25, 55, 100));
        judul.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subjudul = new JLabel("Silakan login ke akun Anda");
        subjudul.setFont(new Font("Arial", Font.PLAIN, 13));
        subjudul.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel usernameLabel = new JLabel("Username");
        usernameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        usernameField = new JTextField();
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        passwordField = new JPasswordField();
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        JButton tombolLogin = new JButton("LOGIN");
        tombolLogin.setBackground(new Color(37, 99, 235));
        tombolLogin.setForeground(Color.WHITE);
        tombolLogin.setFocusPainted(false);
        tombolLogin.setFont(new Font("Arial", Font.BOLD, 14));
        tombolLogin.setAlignmentX(Component.CENTER_ALIGNMENT);
        tombolLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        tombolLogin.addActionListener(e -> prosesLogin());
        passwordField.addActionListener(e -> prosesLogin());

        panel.add(judul);
        panel.add(Box.createVerticalStrut(8));
        panel.add(subjudul);
        panel.add(Box.createVerticalStrut(35));

        panel.add(usernameLabel);
        panel.add(Box.createVerticalStrut(6));
        panel.add(usernameField);
        panel.add(Box.createVerticalStrut(18));

        panel.add(passwordLabel);
        panel.add(Box.createVerticalStrut(6));
        panel.add(passwordField);
        panel.add(Box.createVerticalStrut(25));

        panel.add(tombolLogin);

        add(panel);
    }

    private void prosesLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Username dan password wajib diisi!"
            );
            return;
        }

        for (Pengguna pengguna : daftarPengguna) {
            if (pengguna.cocokLogin(username, password)) {
                JOptionPane.showMessageDialog(
                    this,
                    "Login berhasil!\nSelamat datang, "
                    + pengguna.getPeran()
                );

                new MenuUtamaFrame(pengguna).setVisible(true);
                dispose();
                return;
            }
        }

        JOptionPane.showMessageDialog(
            this,
            "Username atau password salah!",
            "Login Gagal",
            JOptionPane.ERROR_MESSAGE
        );

        passwordField.setText("");
    }
}
