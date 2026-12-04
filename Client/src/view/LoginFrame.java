package view;

import client.ServerConnection;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;

    public LoginFrame() {

        setTitle("BALIK.IN - Login");
        setSize(900, 550);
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
            BorderFactory.createEmptyBorder(75, 55, 75, 55)
        );

        JLabel title = new JLabel("Selamat Datang!");
        title.setFont(new Font("Arial", Font.BOLD, 27));
        title.setForeground(new Color(25, 55, 95));

        JLabel subtitle = new JLabel(
            "Silakan login ke akun BALIK.IN"
        );
        subtitle.setFont(new Font("Arial", Font.PLAIN, 13));

        JLabel usernameLabel = new JLabel("Username");
        usernameLabel.setFont(new Font("Arial", Font.BOLD, 13));

        usernameField = new JTextField();
        usernameField.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 38)
        );

        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setFont(new Font("Arial", Font.BOLD, 13));

        passwordField = new JPasswordField();
        passwordField.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 38)
        );

        // TOMBOL LOGIN
        loginButton = new JButton("LOGIN");
        loginButton.setBackground(new Color(25, 55, 95));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        loginButton.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 42)
        );

        loginButton.addActionListener(e -> login());

        // TOMBOL REGISTER
        JButton registerButton = new JButton("DAFTAR AKUN");
        registerButton.setBackground(Color.WHITE);
        registerButton.setForeground(new Color(25, 55, 95));
        registerButton.setFocusPainted(false);
        registerButton.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 42)
        );

        registerButton.addActionListener(e -> {
            RegisterFrame registerFrame = new RegisterFrame();
            registerFrame.setVisible(true);
            dispose();
        });

        JLabel registerLabel = new JLabel(
            "Belum punya akun?"
        );
        registerLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        registerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // SUSUNAN KOMPONEN
        rightPanel.add(title);
        rightPanel.add(Box.createVerticalStrut(10));
        rightPanel.add(subtitle);
        rightPanel.add(Box.createVerticalStrut(35));

        rightPanel.add(usernameLabel);
        rightPanel.add(Box.createVerticalStrut(8));
        rightPanel.add(usernameField);
        rightPanel.add(Box.createVerticalStrut(20));

        rightPanel.add(passwordLabel);
        rightPanel.add(Box.createVerticalStrut(8));
        rightPanel.add(passwordField);
        rightPanel.add(Box.createVerticalStrut(30));

        rightPanel.add(loginButton);
        rightPanel.add(Box.createVerticalStrut(20));
        rightPanel.add(registerLabel);
        rightPanel.add(Box.createVerticalStrut(8));
        rightPanel.add(registerButton);

        mainPanel.add(leftPanel);
        mainPanel.add(rightPanel);

        add(mainPanel);
    }

    // PROSES LOGIN MELALUI TCP SOCKET
    private void login() {

        String username = usernameField.getText().trim();

        String password = new String(
            passwordField.getPassword()
        );

        if (username.isEmpty() || password.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Username dan password harus diisi!",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        loginButton.setEnabled(false);
        loginButton.setText("MEMERIKSA...");

        SwingWorker<String[], Void> worker =
            new SwingWorker<String[], Void>() {

            @Override
            protected String[] doInBackground() {
                return ServerConnection.login(username, password);
            }

            @Override
            protected void done() {

                loginButton.setEnabled(true);
                loginButton.setText("LOGIN");

                try {

                    String[] result = get();

                    if (result[0].equals("SUCCESS")) {

                        JOptionPane.showMessageDialog(
                            LoginFrame.this,
                            "Selamat datang, " + result[2] + "!"
                        );

                        if (result[3].equals("ADMIN")) {

                            AdminDashboardFrame dashboard =
                                new AdminDashboardFrame(
                                    username, password
                                );

                            dashboard.setVisible(true);

                        } else if (result[3].equals("USER")) {

                            DashboardFrame dashboard =
                                new DashboardFrame();

                            dashboard.setVisible(true);

                        } else {

                            JOptionPane.showMessageDialog(
                                LoginFrame.this,
                                "Role akun tidak dikenali."
                            );

                            return;
                        }

                        dispose();

                    } else if (result[0].equals("FAILED")) {

                        JOptionPane.showMessageDialog(
                            LoginFrame.this,
                            "Username atau password salah!",
                            "Login Gagal",
                            JOptionPane.ERROR_MESSAGE
                        );

                    } else {

                        JOptionPane.showMessageDialog(
                            LoginFrame.this,
                            result[3],
                            "Koneksi Gagal",
                            JOptionPane.ERROR_MESSAGE
                        );
                    }

                } catch (Exception e) {

                    JOptionPane.showMessageDialog(
                        LoginFrame.this,
                        "Terjadi kesalahan: " + e.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };

        worker.execute();
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }
}
