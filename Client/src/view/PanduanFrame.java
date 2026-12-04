package view;

import javax.swing.*;
import java.awt.*;
import client.URLConnectionHelper;

public class PanduanFrame extends JFrame {

    private JEditorPane panduanArea;
    private JButton muatButton;

    public PanduanFrame() {

        setTitle("BALIK.IN - Panduan Pelaporan Online");
        setSize(700, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        JLabel titleLabel = new JLabel("Panduan Pelaporan Online");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));

        JLabel descriptionLabel = new JLabel(
            "Informasi tata cara pelaporan barang hilang dan ditemukan."
        );

        JPanel headerPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        headerPanel.setBackground(Color.WHITE);
        headerPanel.add(titleLabel);
        headerPanel.add(descriptionLabel);

        // Area untuk menampilkan konten HTML
        panduanArea = new JEditorPane();
        panduanArea.setContentType("text/html");
        panduanArea.setEditable(false);
        panduanArea.setText(
            "<html><body style='font-family:Arial; padding:15px;'>"
            + "<h2>Selamat Datang di Panduan BALIK.IN</h2>"
            + "<p>Klik tombol Muat Panduan Online untuk mengambil "
            + "informasi dari internet.</p>"
            + "</body></html>"
        );

        JScrollPane scrollPane = new JScrollPane(panduanArea);

        muatButton = new JButton("Muat Panduan Online");
        muatButton.addActionListener(e -> muatPanduan());

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(muatButton, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void muatPanduan() {

        muatButton.setEnabled(false);
        panduanArea.setText("Sedang mengambil panduan online...");

        SwingWorker<String, Void> worker = new SwingWorker<>() {

            @Override
            protected String doInBackground() {
                return URLConnectionHelper.getOnlineGuide(
                    "https://example.com"
                );
            }

            @Override
            protected void done() {

                try {
                    String html = get();

                    panduanArea.setContentType("text/html");
                    panduanArea.setText(html);
                    panduanArea.setCaretPosition(0);

                } catch (Exception e) {
                    panduanArea.setText(
                        "Gagal menampilkan panduan: " + e.getMessage()
                    );
                }

                muatButton.setEnabled(true);
            }
        };

        worker.execute();
    }
}
