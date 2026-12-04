package client;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

import model.ItemReport;

public class ServerConnection {

    private static final String HOST = "localhost";
    private static final int PORT = 1234;

    // Login melalui TCP Socket
    public static String[] login(String username, String password) {

        try (
            Socket socket = new Socket(HOST, PORT);
            DataOutputStream output = new DataOutputStream(socket.getOutputStream());
            DataInputStream input = new DataInputStream(socket.getInputStream())
        ) {

            output.writeUTF("LOGIN");
            output.writeUTF(username);
            output.writeUTF(password);
            output.flush();

            String status = input.readUTF();
            String usernameServer = input.readUTF();
            String namaLengkap = input.readUTF();
            String role = input.readUTF();

            return new String[] {status, usernameServer, namaLengkap, role};

        } catch (IOException e) {

            return new String[] {
                "ERROR", "", "",
                "Tidak dapat terhubung ke server: " + e.getMessage()
            };
        }
    }

    // Registrasi akun pengguna
    public static String register(String nama, String username, String password) {

        try (
            Socket socket = new Socket(HOST, PORT);
            DataOutputStream output = new DataOutputStream(socket.getOutputStream());
            DataInputStream input = new DataInputStream(socket.getInputStream())
        ) {

            output.writeUTF("REGISTER");
            output.writeUTF(nama);
            output.writeUTF(username);
            output.writeUTF(password);
            output.flush();

            return input.readUTF();

        } catch (IOException e) {

            return "ERROR: Tidak dapat mendaftar. " + e.getMessage();
        }
    }

    // Mengirim laporan tanpa file bukti
    public static String sendReport(ItemReport report) {

        try (
            Socket socket = new Socket(HOST, PORT);
            DataOutputStream output = new DataOutputStream(socket.getOutputStream());
            DataInputStream input = new DataInputStream(socket.getInputStream())
        ) {

            output.writeUTF("KIRIM_LAPORAN");
            output.writeUTF(report.getJenisLaporan());
            output.writeUTF(report.getNamaBarang());
            output.writeUTF(report.getKategori());
            output.writeUTF(report.getLokasi());
            output.writeUTF(report.getTanggal());
            output.writeUTF(report.getDeskripsi());
            output.writeUTF(
                report.getLinkReferensi() == null
                    ? ""
                    : report.getLinkReferensi()
            );
            output.flush();

            return input.readUTF();

        } catch (IOException e) {

            return "ERROR: Tidak dapat terhubung ke server. " + e.getMessage();
        }
    }

    // Method lama: tetap dipertahankan untuk kompatibilitas
    public static String sendReportWithEvidence(
        ItemReport report,
        File evidenceFile
    ) {
        return sendReportWithEvidence(
            report,
            evidenceFile,
            report.getLinkReferensi()
        );
    }

    // Mengirim laporan beserta file bukti dan link referensi
    public static String sendReportWithEvidence(
        ItemReport report,
        File evidenceFile,
        String linkReferensi
    ) {

        if (evidenceFile == null
            || !evidenceFile.exists()
            || !evidenceFile.isFile()) {
            return "ERROR: File bukti tidak ditemukan.";
        }

        if (!evidenceFile.canRead()) {
            return "ERROR: File bukti tidak dapat dibaca.";
        }

        try (
            Socket socket = new Socket(HOST, PORT);
            DataOutputStream output = new DataOutputStream(socket.getOutputStream());
            DataInputStream input = new DataInputStream(socket.getInputStream());
            FileInputStream fileInput = new FileInputStream(evidenceFile)
        ) {

            output.writeUTF("KIRIM_LAPORAN_DENGAN_BUKTI");

            output.writeUTF(report.getJenisLaporan());
            output.writeUTF(report.getNamaBarang());
            output.writeUTF(report.getKategori());
            output.writeUTF(report.getLokasi());
            output.writeUTF(report.getTanggal());
            output.writeUTF(report.getDeskripsi());

            output.writeUTF(
                linkReferensi == null ? "" : linkReferensi
            );

            output.writeUTF(evidenceFile.getName());
            output.writeLong(evidenceFile.length());
            output.flush();

            byte[] buffer = new byte[4096];
            int bytesRead;

            while ((bytesRead = fileInput.read(buffer)) != -1) {
                output.write(buffer, 0, bytesRead);
            }

            output.flush();

            return input.readUTF();

        } catch (IOException e) {

            return "ERROR: Upload bukti gagal. " + e.getMessage();
        }
    }

    // Mengambil seluruh laporan
    public static List<ItemReport> getAllReports() {
        return requestReports("AMBIL_LAPORAN", null);
    }

    // Mencari laporan
    public static List<ItemReport> searchReports(String keyword) {
        return requestReports("CARI_LAPORAN", keyword);
    }

    // Filter laporan
    public static List<ItemReport> filterReports(String jenisLaporan) {
        return requestReports("FILTER_LAPORAN", jenisLaporan);
    }

    // Mengubah status laporan oleh Admin
    public static String updateReportStatus(
        String username,
        String password,
        int id,
        String status
    ) {

        try (
            Socket socket = new Socket(HOST, PORT);
            DataOutputStream output = new DataOutputStream(socket.getOutputStream());
            DataInputStream input = new DataInputStream(socket.getInputStream())
        ) {

            output.writeUTF("UPDATE_STATUS");
            output.writeUTF(username);
            output.writeUTF(password);
            output.writeInt(id);
            output.writeUTF(status);
            output.flush();

            return input.readUTF();

        } catch (IOException e) {

            return "ERROR: Tidak dapat mengubah status. " + e.getMessage();
        }
    }

    // Mengirim permintaan dan menerima daftar laporan
    private static List<ItemReport> requestReports(
        String perintah,
        String parameter
    ) {

        List<ItemReport> reports = new ArrayList<>();

        try (
            Socket socket = new Socket(HOST, PORT);
            DataOutputStream output = new DataOutputStream(socket.getOutputStream());
            DataInputStream input = new DataInputStream(socket.getInputStream())
        ) {

            output.writeUTF(perintah);

            if (parameter != null) {
                output.writeUTF(parameter);
            }

            output.flush();

            int totalLaporan = input.readInt();

            for (int i = 0; i < totalLaporan; i++) {

                int id = input.readInt();

                String jenisLaporan = input.readUTF();
                String namaBarang = input.readUTF();
                String kategori = input.readUTF();
                String lokasi = input.readUTF();
                String tanggal = input.readUTF();
                String deskripsi = input.readUTF();
                String status = input.readUTF();
                String linkReferensi = input.readUTF();

                ItemReport report = new ItemReport(
                    id,
                    jenisLaporan,
                    namaBarang,
                    kategori,
                    lokasi,
                    tanggal,
                    deskripsi,
                    status,
                    linkReferensi
                );

                reports.add(report);
            }

        } catch (IOException e) {

            System.out.println("Gagal mengambil laporan: " + e.getMessage());
        }

        return reports;
    }

    // Statistik Dashboard User
    public static int[] getDashboardStatistics() {

        try (
            Socket socket = new Socket(HOST, PORT);
            DataOutputStream output = new DataOutputStream(socket.getOutputStream());
            DataInputStream input = new DataInputStream(socket.getInputStream())
        ) {

            output.writeUTF("AMBIL_STATISTIK");
            output.flush();

            int totalHilang = input.readInt();
            int totalDitemukan = input.readInt();
            int totalSelesai = input.readInt();

            return new int[] {totalHilang, totalDitemukan, totalSelesai};

        } catch (IOException e) {

            System.out.println(
                "Gagal mengambil statistik dashboard: " + e.getMessage()
            );

            return new int[] {0, 0, 0};
        }
    }

    // Statistik Dashboard Admin
    public static int[] getAdminDashboardStatistics() {

        try (
            Socket socket = new Socket(HOST, PORT);
            DataOutputStream output = new DataOutputStream(socket.getOutputStream());
            DataInputStream input = new DataInputStream(socket.getInputStream())
        ) {

            output.writeUTF("AMBIL_STATISTIK_ADMIN");
            output.flush();

            int totalLaporan = input.readInt();
            int menungguVerifikasi = input.readInt();

            return new int[] {totalLaporan, menungguVerifikasi};

        } catch (IOException e) {

            System.out.println(
                "Gagal mengambil statistik admin: " + e.getMessage()
            );

            return new int[] {0, 0};
        }
    }

    // Mengambil nama file bukti berdasarkan ID laporan
    public static String getEvidenceFileName(int reportId) {

        try (
            Socket socket = new Socket(HOST, PORT);
            DataOutputStream output = new DataOutputStream(socket.getOutputStream());
            DataInputStream input = new DataInputStream(socket.getInputStream())
        ) {

            output.writeUTF("AMBIL_BUKTI");
            output.writeInt(reportId);
            output.flush();

            boolean ditemukan = input.readBoolean();

            if (ditemukan) {
                return input.readUTF();
            }

            return null;

        } catch (IOException e) {

            System.out.println(
                "Gagal mengambil nama file bukti: " + e.getMessage()
            );

            return null;
        }
    }
}
