package view;

import javax.swing.*;
import java.awt.*;
import client.ServerConnection;

public class AdminDashboardFrame extends JFrame {

    private Color navy = new Color(25, 55, 95);
    private Color background = new Color(245, 247, 250);
    private String username;
    private String password;

    public AdminDashboardFrame(String username, String password) {
        this.username = username;
        this.password = password;

        setTitle("BALIK.IN - Admin Dashboard");
        setSize(1100, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(background);

        // Sidebar
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(230, 650));
        sidebar.setBackground(navy);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(
            BorderFactory.createEmptyBorder(30, 20, 30, 20)
        );

        JLabel logo = new JLabel("BALIK.IN");
        logo.setFont(new Font("Arial", Font.BOLD, 27));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel adminLabel = new JLabel("ADMIN PANEL");
        adminLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        adminLabel.setForeground(Color.LIGHT_GRAY);
        adminLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(adminLabel);
        sidebar.add(Box.createVerticalStrut(50));

        JButton dashboardButton = createButton("Dashboard");
        JButton reportButton = createButton("Kelola Laporan");
        JButton logoutButton = createButton("Logout");

        sidebar.add(dashboardButton);
        sidebar.add(Box.createVerticalStrut(15));
        sidebar.add(reportButton);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(logoutButton);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(
            BorderFactory.createEmptyBorder(20, 30, 20, 30)
        );

        JLabel headerTitle = new JLabel("Dashboard Admin");
        headerTitle.setFont(new Font("Arial", Font.BOLD, 23));
        headerTitle.setForeground(navy);

        JLabel welcomeLabel = new JLabel("Administrator BALIK.IN");
        welcomeLabel.setFont(new Font("Arial", Font.PLAIN, 13));

        header.add(headerTitle, BorderLayout.WEST);
        header.add(welcomeLabel, BorderLayout.EAST);

        // Konten utama
        JPanel content = new JPanel();
        content.setBackground(background);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(
            BorderFactory.createEmptyBorder(30, 30, 30, 30)
        );

        JLabel greeting = new JLabel("Selamat Datang, Admin!");
        greeting.setFont(new Font("Arial", Font.BOLD, 25));
        greeting.setForeground(navy);

        JLabel description = new JLabel(
            "Kelola dan verifikasi laporan barang dari pengguna BALIK.IN."
        );
        description.setFont(new Font("Arial", Font.PLAIN, 14));

        // Mengambil statistik dari database melalui server
        int[] statistics = ServerConnection.getAdminDashboardStatistics();

        int totalLaporan = statistics[0];
        int menungguVerifikasi = statistics[1];

        // Kartu statistik
        JPanel infoPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        infoPanel.setBackground(background);
        infoPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));

        infoPanel.add(createInfoCard(
            "Total Laporan",
            String.valueOf(totalLaporan),
            "Seluruh laporan barang dari pengguna"
        ));

        infoPanel.add(createInfoCard(
            "Menunggu Verifikasi",
            String.valueOf(menungguVerifikasi),
            "Laporan yang perlu diperiksa admin"
        ));

        content.add(greeting);
        content.add(Box.createVerticalStrut(10));
        content.add(description);
        content.add(Box.createVerticalStrut(35));
        content.add(infoPanel);

        // Aksi tombol
        dashboardButton.addActionListener(e -> {
            JOptionPane.showMessageDialog(
                this,
                "Anda sedang berada di Dashboard Admin."
            );
        });

        reportButton.addActionListener(e -> {
            AdminReportFrame reportFrame =
                new AdminReportFrame(username, password);

            reportFrame.setVisible(true);
        });

        logoutButton.addActionListener(e -> {
            int pilihan = JOptionPane.showConfirmDialog(
                this,
                "Apakah Anda yakin ingin logout?",
                "Konfirmasi Logout",
                JOptionPane.YES_NO_OPTION
            );

            if (pilihan == JOptionPane.YES_OPTION) {
                new LoginFrame().setVisible(true);
                dispose();
            }
        });

        mainPanel.add(sidebar, BorderLayout.WEST);

        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.add(header, BorderLayout.NORTH);
        rightPanel.add(content, BorderLayout.CENTER);

        mainPanel.add(rightPanel, BorderLayout.CENTER);

        add(mainPanel);
    }

    private JButton createButton(String text) {

        JButton button = new JButton(text);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        button.setBackground(new Color(40, 75, 115));
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);

        return button;
    }

    private JPanel createInfoCard(
        String title,
        String value,
        String description
    ) {

        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(navy);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 32));
        valueLabel.setForeground(new Color(40, 100, 160));

        JLabel descriptionLabel = new JLabel(description);
        descriptionLabel.setFont(new Font("Arial", Font.PLAIN, 12));

        card.add(titleLabel);
        card.add(Box.createVerticalStrut(8));
        card.add(valueLabel);
        card.add(Box.createVerticalStrut(5));
        card.add(descriptionLabel);

        return card;
    }
}
