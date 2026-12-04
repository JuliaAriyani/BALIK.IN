package view;

import client.ServerConnection;

import javax.swing.*;
import java.awt.*;

public class RegisterFrame extends JFrame {

    private JTextField namaField;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JButton registerButton;

    public RegisterFrame() {

        setTitle("BALIK.IN - Daftar Akun");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new GridLayout(1, 2));

        // PANEL KIRI
        JPanel leftPanel = new JPanel();
        leftPanel.setBackground(new Color(25, 55, 95));
        leftPanel.setLayout(
            new BoxLayout(leftPanel, BoxLayout.Y_AXIS)
        );

        JLabel logo = new JLabel("BALIK.IN");
        logo.setFont(new Font("Arial", Font.BOLD, 38));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel tagline = new JLabel(
            "Temukan Kembali Barang Berhargamu"
        );
        tagline.setFont(new Font("Arial", Font.PLAIN, 15));
        tagline.setForeground(Color.WHITE);
        tagline.setAlignmentX(Component.CENTER_ALIGNMENT);

        leftPanel.add(Box.createVerticalGlue());
        leftPanel.add(logo);
        leftPanel.add(Box.createVerticalStrut(15));
        leftPanel.add(tagline);
        leftPanel.add(Box.createVerticalGlue());

        // PANEL KANAN
        JPanel rightPanel = new JPanel();
        rightPanel.setBackground(Color.WHITE);
        rightPanel.setLayout(
            new BoxLayout(rightPanel, BoxLayout.Y_AXIS)
        );

        rightPanel.setBorder(
            BorderFactory.createEmptyBorder(45, 55, 45, 55)
        );

        JLabel title = new JLabel("Buat Akun Baru");
        title.setFont(new Font("Arial", Font.BOLD, 27));
        title.setForeground(new Color(25, 55, 95));

        JLabel subtitle = new JLabel(
            "Daftar untuk menggunakan BALIK.IN"
        );
        subtitle.setFont(new Font("Arial", Font.PLAIN, 13));

        // NAMA LENGKAP
        JLabel namaLabel = new JLabel("Nama Lengkap");
        namaLabel.setFont(new Font("Arial", Font.BOLD, 13));

        namaField = new JTextField();
        namaField.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 36)
        );

        // USERNAME
        JLabel usernameLabel = new JLabel("Username");
        usernameLabel.setFont(new Font("Arial", Font.BOLD, 13));

        usernameField = new JTextField();
        usernameField.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 36)
        );

        // PASSWORD
        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setFont(new Font("Arial", Font.BOLD, 13));

        passwordField = new JPasswordField();
        passwordField.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 36)
        );

        // KONFIRMASI PASSWORD
        JLabel confirmLabel = new JLabel("Konfirmasi Password");
        confirmLabel.setFont(new Font("Arial", Font.BOLD, 13));

        confirmPasswordField = new JPasswordField();
        confirmPasswordField.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 36)
        );

        // TOMBOL REGISTER
        registerButton = new JButton("DAFTAR SEKARANG");
        registerButton.setBackground(new Color(25, 55, 95));
        registerButton.setForeground(Color.WHITE);
        registerButton.setFocusPainted(false);
        registerButton.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 42)
        );

        registerButton.addActionListener(e -> register());

        // TOMBOL KEMBALI
        JButton backButton = new JButton("KEMBALI KE LOGIN");
        backButton.setBackground(Color.WHITE);
        backButton.setForeground(new Color(25, 55, 95));
        backButton.setFocusPainted(false);
        backButton.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 38)
        );

        backButton.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });

        // SUSUNAN KOMPONEN
        rightPanel.add(title);
        rightPanel.add(Box.createVerticalStrut(8));
        rightPanel.add(subtitle);
        rightPanel.add(Box.createVerticalStrut(20));

        rightPanel.add(namaLabel);
        rightPanel.add(Box.createVerticalStrut(5));
        rightPanel.add(namaField);
        rightPanel.add(Box.createVerticalStrut(12));

        rightPanel.add(usernameLabel);
        rightPanel.add(Box.createVerticalStrut(5));
        rightPanel.add(usernameField);
        rightPanel.add(Box.createVerticalStrut(12));

        rightPanel.add(passwordLabel);
        rightPanel.add(Box.createVerticalStrut(5));
        rightPanel.add(passwordField);
        rightPanel.add(Box.createVerticalStrut(12));

        rightPanel.add(confirmLabel);
        rightPanel.add(Box.createVerticalStrut(5));
        rightPanel.add(confirmPasswordField);
        rightPanel.add(Box.createVerticalStrut(20));

        rightPanel.add(registerButton);
        rightPanel.add(Box.createVerticalStrut(10));
        rightPanel.add(backButton);

        mainPanel.add(leftPanel);
        mainPanel.add(rightPanel);

        add(mainPanel);
    }

    // PROSES REGISTER
    private void register() {

        String nama = namaField.getText().trim();
        String username = usernameField.getText().trim();

        String password = new String(
            passwordField.getPassword()
        );

        String confirmPassword = new String(
            confirmPasswordField.getPassword()
        );

        if (nama.isEmpty() || username.isEmpty()
            || password.isEmpty() || confirmPassword.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Semua kolom harus diisi!",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        if (password.length() < 6) {

            JOptionPane.showMessageDialog(
                this,
                "Password minimal 6 karakter!",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        if (!password.equals(confirmPassword)) {

            JOptionPane.showMessageDialog(
                this,
                "Konfirmasi password tidak sesuai!",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        registerButton.setEnabled(false);
        registerButton.setText("MENDAFTARKAN...");

        SwingWorker<String, Void> worker =
            new SwingWorker<String, Void>() {

            @Override
            protected String doInBackground() {

                return ServerConnection.register(
                    nama, username, password
                );
            }

            @Override
            protected void done() {

                registerButton.setEnabled(true);
                registerButton.setText("DAFTAR SEKARANG");

                try {

                    String result = get();

                    if (result.startsWith("SUCCESS")) {

                        JOptionPane.showMessageDialog(
                            RegisterFrame.this,
                            "Pendaftaran berhasil! Silakan login."
                        );

                        new LoginFrame().setVisible(true);
                        dispose();

                    } else {

                        JOptionPane.showMessageDialog(
                            RegisterFrame.this,
                            result,
                            "Pendaftaran Gagal",
                            JOptionPane.ERROR_MESSAGE
                        );
                    }

                } catch (Exception e) {

                    JOptionPane.showMessageDialog(
                        RegisterFrame.this,
                        "Terjadi kesalahan: " + e.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };

        worker.execute();
    }
}
