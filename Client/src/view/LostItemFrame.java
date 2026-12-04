package view;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.net.HttpURLConnection;
import java.util.concurrent.ExecutionException;

import model.ItemReport;
import client.ServerConnection;

public class LostItemFrame extends JFrame {

    private JTextField namaField;
    private JTextField kategoriField;
    private JTextField lokasiField;
    private JTextField tanggalField;
    private JTextField linkField;
    private JTextArea deskripsiArea;

    private JLabel fileLabel;
    private JButton pilihFileButton;

    private File evidenceFile;

    public LostItemFrame() {

        setTitle("BALIK.IN - Laporan Barang Hilang");
        setSize(650, 800);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(
            BorderFactory.createEmptyBorder(30, 40, 30, 40)
        );
        panel.setBackground(Color.WHITE);

        JLabel title = new JLabel("Laporan Barang Hilang");
        title.setFont(new Font("Arial", Font.BOLD, 25));
        title.setForeground(new Color(25, 55, 95));

        namaField = new JTextField();
        kategoriField = new JTextField();
        lokasiField = new JTextField();
        tanggalField = new JTextField();
        linkField = new JTextField();
        deskripsiArea = new JTextArea(5, 20);

        deskripsiArea.setLineWrap(true);
        deskripsiArea.setWrapStyleWord(true);

        panel.add(title);
        panel.add(Box.createVerticalStrut(25));

        addField(panel, "Nama Barang", namaField);
        addField(panel, "Kategori Barang", kategoriField);
        addField(panel, "Lokasi Kehilangan", lokasiField);
        addField(panel, "Tanggal Kehilangan", tanggalField);

        JLabel deskripsiLabel =
            new JLabel("Deskripsi Barang");

        panel.add(deskripsiLabel);
        panel.add(Box.createVerticalStrut(8));

        deskripsiArea.setBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY)
        );

        panel.add(new JScrollPane(deskripsiArea));
        panel.add(Box.createVerticalStrut(20));

        // Link referensi opsional
        addField(
            panel,
            "Link Foto/Referensi (Opsional)",
            linkField
        );

        JLabel linkInfo = new JLabel(
            "Contoh: link Google Drive atau website"
        );
        linkInfo.setFont(new Font("Arial", Font.ITALIC, 11));
        linkInfo.setForeground(Color.GRAY);

        panel.add(linkInfo);
        panel.add(Box.createVerticalStrut(20));

        // Bagian memilih foto bukti
        JLabel buktiLabel =
            new JLabel("Foto Bukti Barang");

        panel.add(buktiLabel);
        panel.add(Box.createVerticalStrut(8));

        pilihFileButton =
            new JButton("Pilih Foto Bukti");

        pilihFileButton.addActionListener(
            e -> pilihFoto()
        );

        panel.add(pilihFileButton);
        panel.add(Box.createVerticalStrut(8));

        fileLabel = new JLabel("Belum ada foto yang dipilih");
        fileLabel.setForeground(Color.GRAY);

        panel.add(fileLabel);
        panel.add(Box.createVerticalStrut(25));

        // Tombol kirim
        JButton submitButton =
            new JButton("Kirim Laporan");

        submitButton.setBackground(new Color(25, 55, 95));
        submitButton.setForeground(Color.WHITE);
        submitButton.setFocusPainted(false);

        submitButton.addActionListener(
            e -> kirimLaporan(submitButton)
        );

        panel.add(submitButton);

        add(new JScrollPane(panel));
    }

    private void addField(
        JPanel panel,
        String label,
        JTextField field
    ) {

        panel.add(new JLabel(label));
        panel.add(Box.createVerticalStrut(7));

        field.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 35)
        );

        panel.add(field);
        panel.add(Box.createVerticalStrut(15));
    }

    // Memilih foto bukti
    private void pilihFoto() {

        JFileChooser chooser = new JFileChooser();

        FileNameExtensionFilter filter =
            new FileNameExtensionFilter(
                "File Gambar (JPG, JPEG, PNG, WEBP)",
                "jpg",
                "jpeg",
                "png",
                "webp"
            );

        chooser.setFileFilter(filter);

        int result = chooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {

            File selectedFile = chooser.getSelectedFile();

            String name =
                selectedFile.getName().toLowerCase();

            if (
                !name.endsWith(".jpg")
                && !name.endsWith(".jpeg")
                && !name.endsWith(".png")
                && !name.endsWith(".webp")
            ) {

                JOptionPane.showMessageDialog(
                    this,
                    "Pilih file JPG, JPEG, PNG, atau WEBP!",
                    "Format Tidak Valid",
                    JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            if (selectedFile.length() > 20L * 1024 * 1024) {

                JOptionPane.showMessageDialog(
                    this,
                    "Ukuran foto maksimal 20 MB!",
                    "Ukuran File Terlalu Besar",
                    JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            if (selectedFile.length() == 0) {

                JOptionPane.showMessageDialog(
                    this,
                    "File foto kosong!",
                    "File Tidak Valid",
                    JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            evidenceFile = selectedFile;

            fileLabel.setText(
                "Foto dipilih: " + evidenceFile.getName()
            );

            fileLabel.setForeground(
                new Color(25, 120, 60)
            );
        }
    }

    // Validasi link menggunakan URLConnection
    private String validasiLink(String link) {

        if (link == null || link.isBlank()) {
            return null;
        }

        HttpURLConnection connection = null;

        try {

            URL url = new URL(link);

            String protocol = url.getProtocol();

            if (
                !protocol.equalsIgnoreCase("http")
                && !protocol.equalsIgnoreCase("https")
            ) {
                return "Link harus menggunakan HTTP atau HTTPS.";
            }

            if (
                url.getHost() == null
                || url.getHost().isBlank()
                || url.getUserInfo() != null
            ) {
                return "Format link tidak valid.";
            }

            connection =
                (HttpURLConnection) url.openConnection();

            connection.setRequestMethod("HEAD");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);
            connection.setInstanceFollowRedirects(true);

            int responseCode = connection.getResponseCode();

            // Beberapa website tidak mendukung HEAD.
            // Coba GET tanpa membaca atau menyimpan isi file.
            if (
                responseCode == HttpURLConnection.HTTP_BAD_METHOD
                || responseCode == HttpURLConnection.HTTP_NOT_IMPLEMENTED
            ) {

                connection.disconnect();

                connection =
                    (HttpURLConnection) url.openConnection();

                connection.setRequestMethod("GET");
                connection.setConnectTimeout(5000);
                connection.setReadTimeout(5000);
                connection.setInstanceFollowRedirects(true);

                responseCode = connection.getResponseCode();

                connection.getInputStream().close();
            }

            if (responseCode >= 200 && responseCode < 400) {
                return null;
            }

            return "Link tidak dapat diakses. Kode respons: "
                + responseCode;

        } catch (Exception e) {

            return "Link tidak dapat diperiksa. "
                + "Pastikan URL benar dan dapat diakses.";

        } finally {

            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    // Mengirim laporan beserta foto bukti
    private void kirimLaporan(JButton submitButton) {

        String nama = namaField.getText().trim();
        String kategori = kategoriField.getText().trim();
        String lokasi = lokasiField.getText().trim();
        String tanggal = tanggalField.getText().trim();
        String deskripsi = deskripsiArea.getText().trim();
        String linkReferensi = linkField.getText().trim();

        if (
            nama.isEmpty()
            || kategori.isEmpty()
            || lokasi.isEmpty()
            || tanggal.isEmpty()
            || deskripsi.isEmpty()
        ) {

            JOptionPane.showMessageDialog(
                this,
                "Semua data harus diisi!",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        if (evidenceFile == null) {

            JOptionPane.showMessageDialog(
                this,
                "Silakan pilih foto bukti terlebih dahulu!",
                "Foto Belum Dipilih",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        ItemReport report = new ItemReport(
            "Barang Hilang",
            nama,
            kategori,
            lokasi,
            tanggal,
            deskripsi,
            linkReferensi.isEmpty() ? null : linkReferensi
        );

        submitButton.setEnabled(false);
        pilihFileButton.setEnabled(false);
        submitButton.setText("Memeriksa Link...");

        SwingWorker<String, Void> worker =
            new SwingWorker<String, Void>() {

            @Override
            protected String doInBackground() {

                // Periksa link terlebih dahulu jika diisi
                String errorLink = validasiLink(linkReferensi);

                if (errorLink != null) {
                    return "LINK_ERROR: " + errorLink;
                }

                submitButton.setText("Mengirim Laporan...");

                return ServerConnection.sendReportWithEvidence(
                    report,
                    evidenceFile,
                    linkReferensi
                );
            }

            @Override
            protected void done() {

                try {

                    String response = get();

                    if (response.startsWith("SUCCESS")) {

                        JOptionPane.showMessageDialog(
                            LostItemFrame.this,
                            response,
                            "Berhasil",
                            JOptionPane.INFORMATION_MESSAGE
                        );

                        namaField.setText("");
                        kategoriField.setText("");
                        lokasiField.setText("");
                        tanggalField.setText("");
                        deskripsiArea.setText("");
                        linkField.setText("");

                        evidenceFile = null;

                        fileLabel.setText(
                            "Belum ada foto yang dipilih"
                        );

                        fileLabel.setForeground(Color.GRAY);

                    } else if (response.startsWith("LINK_ERROR:")) {

                        JOptionPane.showMessageDialog(
                            LostItemFrame.this,
                            response.substring("LINK_ERROR:".length()).trim(),
                            "Link Tidak Valid",
                            JOptionPane.WARNING_MESSAGE
                        );

                    } else {

                        JOptionPane.showMessageDialog(
                            LostItemFrame.this,
                            response,
                            "Gagal Mengirim Laporan",
                            JOptionPane.ERROR_MESSAGE
                        );
                    }

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();

                    JOptionPane.showMessageDialog(
                        LostItemFrame.this,
                        "Proses upload terganggu.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                    );

                } catch (ExecutionException e) {

                    JOptionPane.showMessageDialog(
                        LostItemFrame.this,
                        "Terjadi kesalahan: " + e.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                    );

                } finally {

                    submitButton.setEnabled(true);
                    pilihFileButton.setEnabled(true);
                    submitButton.setText("Kirim Laporan");
                }
            }
        };

        worker.execute();
    }
}
