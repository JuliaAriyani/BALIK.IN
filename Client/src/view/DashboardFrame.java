package view;

import client.UDPNotificationClient;
import client.ServerConnection;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class DashboardFrame extends JFrame {

    private Color navy = new Color(25, 55, 95);
    private Color background = new Color(245, 247, 250);

    // UDP Notification
    private UDPNotificationClient udpClient;
    private Thread udpThread;

    public DashboardFrame() {

        setTitle("BALIK.IN - Dashboard");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Menjalankan penerima notifikasi UDP
        udpClient = new UDPNotificationClient(this);

        udpThread = new Thread(udpClient);
        udpThread.setDaemon(true);
        udpThread.start();

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(background);

        // SIDEBAR
        JPanel sidebar = new JPanel();
        sidebar.setBackground(navy);
        sidebar.setPreferredSize(new Dimension(230, 700));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(
            BorderFactory.createEmptyBorder(35, 20, 25, 20)
        );

        JLabel logo = new JLabel("BALIK.IN");
        logo.setFont(new Font("Arial", Font.BOLD, 27));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel menuLabel = new JLabel("MENU UTAMA");
        menuLabel.setFont(new Font("Arial", Font.BOLD, 12));
        menuLabel.setForeground(new Color(190, 205, 225));
        menuLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(50));
        sidebar.add(menuLabel);
        sidebar.add(Box.createVerticalStrut(20));

        // Menu tanpa Panduan Online
        String[] menus = {
            "Dashboard",
            "Barang Hilang",
            "Barang Ditemukan",
            "Pencarian Barang"
        };

        // Membuat tombol menu
        for (String menu : menus) {

            JButton button = new JButton(menu);

            button.setMaximumSize(new Dimension(190, 42));
            button.setAlignmentX(Component.LEFT_ALIGNMENT);
            button.setHorizontalAlignment(SwingConstants.LEFT);
            button.setForeground(Color.WHITE);
            button.setBackground(navy);
            button.setBorderPainted(false);
            button.setFocusPainted(false);

            button.addActionListener(e -> {

                switch (menu) {

                    case "Dashboard":
                        JOptionPane.showMessageDialog(
                            this,
                            "Anda sedang berada di Dashboard."
                        );
                        break;

                    case "Barang Hilang":
                        new LostItemFrame().setVisible(true);
                        break;

                    case "Barang Ditemukan":
                        new FoundItemFrame().setVisible(true);
                        break;

                    case "Pencarian Barang":
                        new ReportListFrame().setVisible(true);
                        break;
                }
            });

            sidebar.add(button);
            sidebar.add(Box.createVerticalStrut(8));
        }

        sidebar.add(Box.createVerticalGlue());

        // Tombol Logout
        JButton logoutButton = new JButton("Logout");
        logoutButton.setMaximumSize(new Dimension(190, 42));
        logoutButton.setAlignmentX(Component.LEFT_ALIGNMENT);

        logoutButton.addActionListener(e -> {

            udpClient.stop();

            new LoginFrame().setVisible(true);
            dispose();
        });

        sidebar.add(logoutButton);

        // KONTEN UTAMA
        JPanel content = new JPanel(new BorderLayout(20, 20));
        content.setBackground(background);
        content.setBorder(
            BorderFactory.createEmptyBorder(35, 35, 35, 35)
        );

        // Header
        JPanel header = new JPanel();
        header.setBackground(background);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Dashboard");
        title.setFont(new Font("Arial", Font.BOLD, 30));
        title.setForeground(navy);

        JLabel subtitle = new JLabel(
            "Selamat datang di sistem informasi BALIK.IN"
        );
        subtitle.setFont(new Font("Arial", Font.PLAIN, 15));

        header.add(title);
        header.add(Box.createVerticalStrut(8));
        header.add(subtitle);

        // KARTU STATISTIK DARI DATABASE
        JPanel cards = new JPanel(new GridLayout(1, 3, 18, 18));
        cards.setBackground(background);

        int[] statistics = ServerConnection.getDashboardStatistics();

        cards.add(
            createCard("Barang Hilang", String.valueOf(statistics[0]))
        );

        cards.add(
            createCard("Barang Ditemukan", String.valueOf(statistics[1]))
        );

        cards.add(
            createCard("Laporan Selesai", String.valueOf(statistics[2]))
        );

        // INFORMASI APLIKASI
        JPanel center = new JPanel(new BorderLayout(15, 15));
        center.setBackground(background);

        center.add(cards, BorderLayout.NORTH);

        JPanel info = new JPanel();
        info.setBackground(Color.WHITE);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setBorder(
            BorderFactory.createEmptyBorder(25, 25, 25, 25)
        );

        JLabel infoTitle = new JLabel("Informasi BALIK.IN");
        infoTitle.setFont(new Font("Arial", Font.BOLD, 20));
        infoTitle.setForeground(navy);

        JLabel infoText = new JLabel(
            "<html>BALIK.IN merupakan aplikasi pelaporan barang "
            + "hilang dan ditemukan di lingkungan kampus.<br><br>"
            + "Melalui aplikasi ini, pengguna dapat melaporkan "
            + "barang, mencari barang, dan membantu proses "
            + "pengembalian barang kepada pemiliknya.</html>"
        );

        infoText.setFont(new Font("Arial", Font.PLAIN, 15));

        info.add(infoTitle);
        info.add(Box.createVerticalStrut(20));
        info.add(infoText);

        center.add(info, BorderLayout.CENTER);

        content.add(header, BorderLayout.NORTH);
        content.add(center, BorderLayout.CENTER);

        mainPanel.add(sidebar, BorderLayout.WEST);
        mainPanel.add(content, BorderLayout.CENTER);

        add(mainPanel);

        // Menghentikan UDP ketika jendela ditutup
        addWindowListener(new WindowAdapter() {

            @Override
            public void windowClosing(WindowEvent e) {
                udpClient.stop();
            }

        });
    }

    // METHOD KARTU STATISTIK
    private JPanel createCard(String title, String number) {

        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(
            BorderFactory.createEmptyBorder(25, 20, 25, 20)
        );

        JLabel name = new JLabel(title);
        name.setFont(new Font("Arial", Font.PLAIN, 14));

        JLabel value = new JLabel(number);
        value.setFont(new Font("Arial", Font.BOLD, 32));
        value.setForeground(navy);

        card.add(name);
        card.add(Box.createVerticalStrut(15));
        card.add(value);

        return card;
    }
}
