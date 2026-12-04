package handler;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.File;
import java.net.Socket;
import java.util.List;

import model.ItemReport;
import server.ReportStorage;
import server.UDPNotificationServer;
import server.UserAuth;
import server.FileStorage;

public class ClientHandler implements Runnable {

    private Socket client;

    public ClientHandler(Socket client) {
        this.client = client;
    }

    @Override
    public void run() {

        try (
            Socket connection = client;
            DataInputStream input =
                new DataInputStream(connection.getInputStream());
            DataOutputStream output =
                new DataOutputStream(connection.getOutputStream())
        ) {

            System.out.println(
                "Client dilayani oleh thread: "
                + Thread.currentThread().getName()
            );

            String perintah = input.readUTF();

            // LOGIN
            if (perintah.equals("LOGIN")) {

                String username = input.readUTF();
                String password = input.readUTF();

                String[] result = UserAuth.login(username, password);

                output.writeUTF(result[0]);
                output.writeUTF(result[1]);
                output.writeUTF(result[2]);
                output.writeUTF(result[3]);
                output.flush();

                if (result[0].equals("SUCCESS")) {
                    System.out.println(
                        "Login berhasil: " + result[1]
                        + " | Role: " + result[3]
                    );
                } else {
                    System.out.println(
                        "Login gagal untuk username: " + username
                    );
                }

            // REGISTER
            } else if (perintah.equals("REGISTER")) {

                String nama = input.readUTF();
                String username = input.readUTF();
                String password = input.readUTF();

                String result = UserAuth.register(nama, username, password);

                output.writeUTF(result);
                output.flush();

                if (result.startsWith("SUCCESS")) {
                    System.out.println("Registrasi berhasil: " + username);
                } else {
                    System.out.println(
                        "Registrasi gagal: " + username + " | " + result
                    );
                }

            // KIRIM LAPORAN BIASA
            } else if (perintah.equals("KIRIM_LAPORAN")) {

                String jenisLaporan = input.readUTF();
                String namaBarang = input.readUTF();
                String kategori = input.readUTF();
                String lokasi = input.readUTF();
                String tanggal = input.readUTF();
                String deskripsi = input.readUTF();
                String linkReferensi = input.readUTF();

                ItemReport report = new ItemReport(
                    jenisLaporan,
                    namaBarang,
                    kategori,
                    lokasi,
                    tanggal,
                    deskripsi,
                    linkReferensi.isBlank() ? null : linkReferensi
                );

                int reportId = ReportStorage.addReport(report);

                if (reportId > 0) {

                    String clientIP =
                        connection.getInetAddress().getHostAddress();

                    UDPNotificationServer.registerReport(reportId, clientIP);

                    output.writeUTF(
                        "SUCCESS: Laporan berhasil diterima server!"
                    );

                } else {
                    output.writeUTF(
                        "ERROR: Laporan gagal disimpan ke database."
                    );
                }

                output.flush();

            // KIRIM LAPORAN DENGAN BUKTI
            } else if (perintah.equals("KIRIM_LAPORAN_DENGAN_BUKTI")) {

                String jenisLaporan = input.readUTF();
                String namaBarang = input.readUTF();
                String kategori = input.readUTF();
                String lokasi = input.readUTF();
                String tanggal = input.readUTF();
                String deskripsi = input.readUTF();
                String linkReferensi = input.readUTF();

                String originalFileName = input.readUTF();
                long fileSize = input.readLong();

                if (
                    !isValidOriginalFileName(originalFileName)
                    || fileSize <= 0
                    || fileSize > 20L * 1024 * 1024
                ) {
                    output.writeUTF(
                        "ERROR: Nama atau ukuran file tidak valid. "
                        + "Maksimal ukuran file adalah 20 MB."
                    );
                    output.flush();
                    return;
                }

                ItemReport report = new ItemReport(
                    jenisLaporan,
                    namaBarang,
                    kategori,
                    lokasi,
                    tanggal,
                    deskripsi,
                    linkReferensi.isBlank() ? null : linkReferensi
                );

                int reportId = ReportStorage.addReport(report);

                if (reportId <= 0) {
                    output.writeUTF("ERROR: Laporan gagal disimpan.");
                    output.flush();
                    return;
                }

                String savedFileName = null;

                try {

                    savedFileName = FileStorage.saveFile(
                        input, originalFileName, fileSize
                    );

                    boolean evidenceSaved = ReportStorage.addEvidence(
                        reportId, savedFileName
                    );

                    if (!evidenceSaved) {
                        FileStorage.deleteFile(savedFileName);

                        output.writeUTF(
                            "ERROR: Informasi bukti gagal disimpan."
                        );
                        output.flush();
                        return;
                    }

                    String clientIP =
                        connection.getInetAddress().getHostAddress();

                    UDPNotificationServer.registerReport(reportId, clientIP);

                    System.out.println(
                        "Laporan dengan bukti berhasil diterima!"
                    );
                    System.out.println("ID laporan: " + reportId);
                    System.out.println("File bukti : " + savedFileName);
                    System.out.println("Link       : " + linkReferensi);

                    output.writeUTF(
                        "SUCCESS: Laporan dan bukti berhasil dikirim!"
                    );

                } catch (IOException e) {

                    if (savedFileName != null) {
                        FileStorage.deleteFile(savedFileName);
                    }

                    System.out.println(
                        "Upload bukti gagal: " + e.getMessage()
                    );

                    output.writeUTF(
                        "ERROR: Upload bukti gagal: " + e.getMessage()
                    );
                }

                output.flush();

            // AMBIL LAPORAN
            } else if (perintah.equals("AMBIL_LAPORAN")) {

                List<ItemReport> reports = ReportStorage.getAllReports();
                sendReports(output, reports);

            // CARI LAPORAN
            } else if (perintah.equals("CARI_LAPORAN")) {

                String keyword = input.readUTF();
                List<ItemReport> reports =
                    ReportStorage.searchReports(keyword);

                sendReports(output, reports);

                System.out.println("Pencarian laporan: " + keyword);

            // FILTER LAPORAN
            } else if (perintah.equals("FILTER_LAPORAN")) {

                String jenisLaporan = input.readUTF();
                List<ItemReport> reports =
                    ReportStorage.filterReports(jenisLaporan);

                sendReports(output, reports);

                System.out.println("Filter laporan: " + jenisLaporan);

            // UPDATE STATUS OLEH ADMIN
            } else if (perintah.equals("UPDATE_STATUS")) {

                String username = input.readUTF();
                String password = input.readUTF();
                int id = input.readInt();
                String status = input.readUTF();

                String[] user = UserAuth.login(username, password);

                if (
                    !user[0].equals("SUCCESS")
                    || !user[3].equals("ADMIN")
                ) {

                    output.writeUTF(
                        "ERROR: Hanya Admin yang boleh mengubah status."
                    );

                } else if (
                    !status.equals("Terverifikasi")
                    && !status.equals("Ditolak")
                    && !status.equals("Selesai")
                ) {

                    output.writeUTF("ERROR: Status tidak valid.");

                } else {

                    boolean berhasil = ReportStorage.updateStatus(id, status);

                    if (berhasil) {

                        output.writeUTF(
                            "SUCCESS: Status laporan berhasil diperbarui."
                        );

                        String clientIP =
                            UDPNotificationServer.getReportOwner(id);

                        if (clientIP != null) {

                            String message =
                                "Laporan BALIK.IN Anda telah diperbarui.\n"
                                + "ID Laporan: " + id + "\n"
                                + "Status: " + status;

                            UDPNotificationServer.sendNotification(
                                clientIP, message
                            );

                        } else {

                            System.out.println(
                                "IP pemilik laporan ID " + id
                                + " tidak ditemukan."
                            );
                        }

                    } else {

                        output.writeUTF(
                            "ERROR: Laporan tidak ditemukan "
                            + "atau gagal diperbarui."
                        );
                    }
                }

                output.flush();

            // AMBIL STATISTIK DASHBOARD USER
            } else if (perintah.equals("AMBIL_STATISTIK")) {

                int totalHilang =
                    ReportStorage.getTotalReportsByType("Barang Hilang");

                int totalDitemukan =
                    ReportStorage.getTotalReportsByType("Barang Ditemukan");

                int totalSelesai =
                    ReportStorage.getCompletedReports();

                output.writeInt(totalHilang);
                output.writeInt(totalDitemukan);
                output.writeInt(totalSelesai);
                output.flush();

                System.out.println("Statistik dashboard dikirim:");
                System.out.println("Barang Hilang: " + totalHilang);
                System.out.println("Barang Ditemukan: " + totalDitemukan);
                System.out.println("Laporan Selesai: " + totalSelesai);

            // AMBIL STATISTIK DASHBOARD ADMIN
            } else if (perintah.equals("AMBIL_STATISTIK_ADMIN")) {

                int totalLaporan = ReportStorage.getTotalReports();

                int menungguVerifikasi =
                    ReportStorage.getPendingVerificationReports();

                output.writeInt(totalLaporan);
                output.writeInt(menungguVerifikasi);
                output.flush();

                System.out.println("Statistik dashboard admin dikirim:");
                System.out.println("Total Laporan: " + totalLaporan);
                System.out.println(
                    "Menunggu Verifikasi: " + menungguVerifikasi
                );

            // AMBIL NAMA FILE BUKTI BERDASARKAN ID LAPORAN
            } else if (perintah.equals("AMBIL_BUKTI")) {

                int reportId = input.readInt();

                String evidenceFileName =
                    ReportStorage.getEvidenceFileName(reportId);

                if (evidenceFileName != null) {
                    output.writeBoolean(true);
                    output.writeUTF(evidenceFileName);
                } else {
                    output.writeBoolean(false);
                }

                output.flush();

            // DOWNLOAD FILE BUKTI
            } else if (perintah.equals("DOWNLOAD_FILE")) {

                String downloadFileName = input.readUTF();

                if (!FileStorage.isValidFileName(downloadFileName)) {
                    output.writeBoolean(false);
                    output.flush();
                    return;
                }

                File downloadFile = new File(
                    "Server/uploads/",
                    downloadFileName
                );

                if (
                    !downloadFile.exists()
                    || !downloadFile.isFile()
                ) {

                    output.writeBoolean(false);
                    output.flush();

                } else {

                    output.writeBoolean(true);
                    output.writeLong(downloadFile.length());
                    output.flush();

                    try (
                        InputStream fileInput =
                            FileStorage.getFile(downloadFileName)
                    ) {

                        byte[] buffer = new byte[4096];
                        int bytesRead;

                        while ((bytesRead = fileInput.read(buffer)) != -1) {
                            output.write(buffer, 0, bytesRead);
                        }

                        output.flush();

                        System.out.println(
                            "File berhasil dikirim ke client: "
                            + downloadFileName
                        );
                    }
                }

            } else {

                output.writeUTF("ERROR: Perintah tidak dikenal.");
                output.flush();
            }

        } catch (IOException e) {

            System.out.println(
                "Koneksi client terputus: " + e.getMessage()
            );
        }
    }

    // Validasi nama file asli
    private boolean isValidOriginalFileName(String fileName) {

        return fileName != null
            && !fileName.isBlank()
            && fileName.length() <= 255
            && !fileName.contains("..")
            && !fileName.contains("/")
            && !fileName.contains("\\");
    }

    // Mengirim daftar laporan kepada client
    private void sendReports(
        DataOutputStream output,
        List<ItemReport> reports
    ) throws IOException {

        output.writeInt(reports.size());

        for (ItemReport report : reports) {

            output.writeInt(report.getId());

            output.writeUTF(report.getJenisLaporan());
            output.writeUTF(report.getNamaBarang());
            output.writeUTF(report.getKategori());
            output.writeUTF(report.getLokasi());
            output.writeUTF(report.getTanggal());
            output.writeUTF(report.getDeskripsi());
            output.writeUTF(report.getStatus());
            output.writeUTF(
                report.getLinkReferensi() == null
                    ? ""
                    : report.getLinkReferensi()
            );
        }

        output.flush();
    }
}
