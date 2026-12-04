package view;

import client.ServerConnection;
import model.ItemReport;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AdminReportFrame extends JFrame {

    private String username;
    private String password;

    private JTable reportTable;
    private DefaultTableModel tableModel;

    private Color navy = new Color(25, 55, 95);
    private Color background = new Color(245, 247, 250);

    public AdminReportFrame(String username, String password) {

        this.username = username;
        this.password = password;

        setTitle("BALIK.IN - Kelola Laporan");
        setSize(1100, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(background);
        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(25, 25, 25, 25)
        );

        // Header
        JLabel title = new JLabel("Kelola Laporan Barang");
        title.setFont(new Font("Arial", Font.BOLD, 25));
        title.setForeground(navy);

        JLabel subtitle = new JLabel(
            "Periksa dan verifikasi laporan barang dari pengguna."
        );
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));

        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(background);
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));

        headerPanel.add(title);
        headerPanel.add(Box.createVerticalStrut(8));
        headerPanel.add(subtitle);

        // Tabel laporan
        String[] columns = {
            "ID", "Jenis Laporan", "Nama Barang",
            "Kategori", "Lokasi", "Tanggal",
            "Deskripsi", "Status"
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

        JScrollPane scrollPane = new JScrollPane(reportTable);

        // Tombol aksi
        JButton verifyButton = new JButton("Terverifikasi");
        JButton rejectButton = new JButton("Ditolak");
        JButton completeButton = new JButton("Selesai");
        JButton refreshButton = new JButton("Muat Ulang");
        JButton backButton = new JButton("Kembali");

        verifyButton.setBackground(new Color(40, 130, 80));
        verifyButton.setForeground(Color.WHITE);

        rejectButton.setBackground(new Color(180, 55, 55));
        rejectButton.setForeground(Color.WHITE);

        completeButton.setBackground(new Color(35, 125, 160));
        completeButton.setForeground(Color.WHITE);

        refreshButton.setBackground(navy);
        refreshButton.setForeground(Color.WHITE);

        backButton.setBackground(Color.GRAY);
        backButton.setForeground(Color.WHITE);

        JButton[] buttons = {
            verifyButton,
            rejectButton,
            completeButton,
            refreshButton,
            backButton
        };

        for (JButton button : buttons) {
            button.setFocusPainted(false);
            button.setFont(new Font("Arial", Font.BOLD, 12));
        }

        JPanel buttonPanel = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 10, 5)
        );
        buttonPanel.setBackground(background);

        buttonPanel.add(verifyButton);
        buttonPanel.add(rejectButton);
        buttonPanel.add(completeButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(backButton);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        // Aksi tombol
        verifyButton.addActionListener(e ->
            updateSelectedReport("Terverifikasi")
        );

        rejectButton.addActionListener(e ->
            updateSelectedReport("Ditolak")
        );

        completeButton.addActionListener(e ->
            updateSelectedReport("Selesai")
        );

        refreshButton.addActionListener(e -> loadReports());

        backButton.addActionListener(e -> dispose());

        loadReports();
    }

    // Mengambil seluruh laporan dari Server
    private void loadReports() {

        tableModel.setRowCount(0);

        SwingWorker<List<ItemReport>, Void> worker =
            new SwingWorker<List<ItemReport>, Void>() {

            @Override
            protected List<ItemReport> doInBackground() {
                return ServerConnection.getAllReports();
            }

            @Override
            protected void done() {
                try {
                    List<ItemReport> reports = get();

                    for (ItemReport report : reports) {
                        tableModel.addRow(new Object[] {
                            report.getId(),
                            report.getJenisLaporan(),
                            report.getNamaBarang(),
                            report.getKategori(),
                            report.getLokasi(),
                            report.getTanggal(),
                            report.getDeskripsi(),
                            report.getStatus()
                        });
                    }

                } catch (Exception e) {
                    JOptionPane.showMessageDialog(
                        AdminReportFrame.this,
                        "Gagal mengambil laporan: " + e.getMessage()
                    );
                }
            }
        };

        worker.execute();
    }

    // Mengubah status laporan
    private void updateSelectedReport(String status) {

        int selectedRow = reportTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                this,
                "Silakan pilih laporan terlebih dahulu!"
            );
            return;
        }

        int id = (int) tableModel.getValueAt(selectedRow, 0);

        int pilihan = JOptionPane.showConfirmDialog(
            this,
            "Apakah Anda yakin ingin mengubah status laporan menjadi "
                + status + "?",
            "Konfirmasi",
            JOptionPane.YES_NO_OPTION
        );

        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }

        SwingWorker<String, Void> worker =
            new SwingWorker<String, Void>() {

            @Override
            protected String doInBackground() {
                return ServerConnection.updateReportStatus(
                    username, password, id, status
                );
            }

            @Override
            protected void done() {
                try {
                    String result = get();

                    JOptionPane.showMessageDialog(
                        AdminReportFrame.this,
                        result
                    );

                    if (result.startsWith("SUCCESS")) {
                        loadReports();
                    }

                } catch (Exception e) {
                    JOptionPane.showMessageDialog(
                        AdminReportFrame.this,
                        "Gagal mengubah status: " + e.getMessage()
                    );
                }
            }
        };

        worker.execute();
    }
}
