package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.net.URI;
import java.util.List;

import client.ServerConnection;
import client.FileDownloader;
import model.ItemReport;

public class ReportListFrame extends JFrame {

    private JTable reportTable;
    private DefaultTableModel tableModel;

    private JTextField searchField;
    private JComboBox<String> filterCombo;

    public ReportListFrame() {

        setTitle("BALIK.IN - Daftar Laporan");
        setSize(1250, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(new Color(245, 247, 250));
        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(25, 25, 25, 25)
        );

        // HEADER
        JLabel title = new JLabel("Daftar Laporan Barang");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(new Color(25, 45, 85));

        JLabel subtitle = new JLabel(
            "Cari dan filter laporan barang hilang maupun ditemukan"
        );

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(new Color(245, 247, 250));
        header.add(title);
        header.add(Box.createVerticalStrut(8));
        header.add(subtitle);

        // KOLOM PENCARIAN
        searchField = new JTextField(18);

        JButton searchButton = new JButton("Cari");
        JButton allButton = new JButton("Tampilkan Semua");

        filterCombo = new JComboBox<>(new String[] {
            "Semua Laporan",
            "Barang Hilang",
            "Barang Ditemukan"
        });

        JButton filterButton = new JButton("Filter");

        JPanel searchPanel = new JPanel(
            new FlowLayout(FlowLayout.LEFT)
        );

        searchPanel.setBackground(new Color(245, 247, 250));

        searchPanel.add(new JLabel("Nama Barang:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(new JLabel("Jenis Laporan:"));
        searchPanel.add(filterCombo);
        searchPanel.add(filterButton);
        searchPanel.add(allButton);

        JPanel topPanel = new JPanel(new BorderLayout(10, 15));
        topPanel.setBackground(new Color(245, 247, 250));
        topPanel.add(header, BorderLayout.NORTH);
        topPanel.add(searchPanel, BorderLayout.SOUTH);

        // TABEL LAPORAN
        String[] columns = {
            "ID",
            "No",
            "Jenis Laporan",
            "Nama Barang",
            "Kategori",
            "Lokasi",
            "Tanggal",
            "Deskripsi",
            "Status",
            "Link Referensi"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        reportTable = new JTable(tableModel);
        reportTable.setRowHeight(30);
        reportTable.setFont(new Font("Arial", Font.PLAIN, 12));

        reportTable.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 12)
        );

        reportTable.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        // Menyembunyikan kolom ID
        reportTable.getColumnModel().getColumn(0).setMinWidth(0);
        reportTable.getColumnModel().getColumn(0).setMaxWidth(0);
        reportTable.getColumnModel().getColumn(0).setPreferredWidth(0);

        reportTable.getColumnModel()
            .getColumn(9)
            .setPreferredWidth(220);

        JScrollPane scrollPane = new JScrollPane(reportTable);

        // TOMBOL BAWAH
        JButton openLinkButton = new JButton("Buka Link");
        JButton refreshButton = new JButton("Refresh Data");
        JButton downloadButton = new JButton("Download Bukti");
        JButton closeButton = new JButton("Tutup");

        JPanel buttonPanel = new JPanel(
            new FlowLayout(FlowLayout.RIGHT)
        );

        buttonPanel.setBackground(new Color(245, 247, 250));
        buttonPanel.add(openLinkButton);
        buttonPanel.add(downloadButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(closeButton);

        // EVENT PENCARIAN
        searchButton.addActionListener(e -> {

            String keyword = searchField.getText().trim();

            if (keyword.isEmpty()) {

                JOptionPane.showMessageDialog(
                    this,
                    "Masukkan nama barang yang ingin dicari."
                );

                return;
            }

            List<ItemReport> results =
                ServerConnection.searchReports(keyword);

            displayReports(results);
        });

        // EVENT FILTER
        filterButton.addActionListener(e -> {

            String selected =
                filterCombo.getSelectedItem().toString();

            if (selected.equals("Semua Laporan")) {
                loadReports();
            } else {

                List<ItemReport> results =
                    ServerConnection.filterReports(selected);

                displayReports(results);
            }
        });

        // TAMPILKAN SEMUA
        allButton.addActionListener(e -> {
            searchField.setText("");
            filterCombo.setSelectedIndex(0);
            loadReports();
        });

        // BUKA LINK REFERENSI
        openLinkButton.addActionListener(e -> {

            int selectedRow = reportTable.getSelectedRow();

            if (selectedRow == -1) {

                JOptionPane.showMessageDialog(
                    this,
                    "Pilih laporan terlebih dahulu."
                );

                return;
            }

            String link = String.valueOf(
                tableModel.getValueAt(selectedRow, 9)
            );

            if (link.equals("-") || link.isBlank()) {

                JOptionPane.showMessageDialog(
                    this,
                    "Laporan ini tidak memiliki link referensi."
                );

                return;
            }

            try {

                if (!Desktop.isDesktopSupported()) {
                    throw new Exception(
                        "Browser tidak didukung pada komputer ini."
                    );
                }

                Desktop.getDesktop().browse(new URI(link));

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(
                    this,
                    "Gagal membuka link: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        });

        // DOWNLOAD BUKTI
        downloadButton.addActionListener(e -> {

            int selectedRow = reportTable.getSelectedRow();

            if (selectedRow == -1) {

                JOptionPane.showMessageDialog(
                    this,
                    "Pilih laporan yang ingin diunduh buktinya terlebih dahulu."
                );

                return;
            }

            int reportId = (int) tableModel.getValueAt(
                selectedRow, 0
            );

            tampilkanProgressDownload(reportId);
        });

        refreshButton.addActionListener(e -> loadReports());
        closeButton.addActionListener(e -> dispose());

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        loadReports();
    }

    // DOWNLOAD DENGAN PROGRESS BAR
    private void tampilkanProgressDownload(int reportId) {

        JDialog progressDialog = new JDialog(
            this,
            "Download Bukti",
            false
        );

        progressDialog.setSize(420, 160);
        progressDialog.setLocationRelativeTo(this);
        progressDialog.setResizable(false);
        progressDialog.setDefaultCloseOperation(
            JDialog.DO_NOTHING_ON_CLOSE
        );

        JPanel panel = new JPanel(new BorderLayout(10, 15));
        panel.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        JLabel progressLabel = new JLabel(
            "Mencari file bukti pada Server..."
        );

        JProgressBar progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        progressBar.setValue(0);

        panel.add(progressLabel, BorderLayout.NORTH);
        panel.add(progressBar, BorderLayout.CENTER);

        progressDialog.add(panel);

        // Tampilkan dialog terlebih dahulu
        progressDialog.setVisible(true);

        // Proses pencarian file dan download di background
        SwingWorker<String, Void> worker =
            new SwingWorker<String, Void>() {

            @Override
            protected String doInBackground() {

                // Mengambil nama file bukti dari Server
                String fileName =
                    ServerConnection.getEvidenceFileName(reportId);

                if (fileName == null || fileName.isBlank()) {
                    return "NOT_FOUND";
                }

                SwingUtilities.invokeLater(() ->
                    progressLabel.setText(
                        "Mengunduh file bukti..."
                    )
                );

                // Memulai proses download
                return FileDownloader.downloadFile(
                    fileName,
                    (downloaded, total) -> {

                        int percentage = total > 0
                            ? (int) (
                                (double) downloaded / total * 100
                            )
                            : 100;

                        SwingUtilities.invokeLater(() -> {

                            progressBar.setValue(percentage);

                            progressLabel.setText(
                                "Mengunduh: " + percentage + "%"
                            );
                        });
                    }
                );
            }

            @Override
            protected void done() {

                try {

                    String result = get();

                    progressDialog.dispose();

                    if (result.equals("NOT_FOUND")) {

                        JOptionPane.showMessageDialog(
                            ReportListFrame.this,
                            "Laporan ini belum memiliki file bukti.",
                            "Bukti Tidak Ditemukan",
                            JOptionPane.INFORMATION_MESSAGE
                        );

                        return;
                    }

                    JOptionPane.showMessageDialog(
                        ReportListFrame.this,
                        result,
                        "Download Bukti",
                        result.startsWith("SUCCESS")
                            ? JOptionPane.INFORMATION_MESSAGE
                            : JOptionPane.ERROR_MESSAGE
                    );

                } catch (Exception ex) {

                    progressDialog.dispose();

                    JOptionPane.showMessageDialog(
                        ReportListFrame.this,
                        "Download gagal: " + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };

        worker.execute();
    }

    // Mengambil seluruh laporan
    private void loadReports() {

        List<ItemReport> reports =
            ServerConnection.getAllReports();

        displayReports(reports);
    }

    // Menampilkan data ke tabel
    private void displayReports(List<ItemReport> reports) {

        tableModel.setRowCount(0);

        int nomor = 1;

        for (ItemReport report : reports) {

            String link = report.getLinkReferensi();

            if (link == null || link.isBlank()) {
                link = "-";
            }

            tableModel.addRow(new Object[] {
                report.getId(),
                nomor++,
                report.getJenisLaporan(),
                report.getNamaBarang(),
                report.getKategori(),
                report.getLokasi(),
                report.getTanggal(),
                report.getDeskripsi(),
                report.getStatus(),
                link
            });
        }

        if (reports.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Data laporan tidak ditemukan.",
                "Informasi",
                JOptionPane.INFORMATION_MESSAGE
            );
        }
    }
}
