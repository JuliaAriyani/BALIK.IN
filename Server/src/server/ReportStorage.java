package server;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import model.ItemReport;

public class ReportStorage {

    // Menyimpan laporan dan mengembalikan ID laporan
    public static synchronized int addReport(ItemReport report) {

        String sql = "INSERT INTO laporan_barang "
            + "(jenis_laporan, nama_barang, kategori, lokasi, "
            + "tanggal, deskripsi, status, link_referensi) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement =
                connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)
        ) {

            statement.setString(1, report.getJenisLaporan());
            statement.setString(2, report.getNamaBarang());
            statement.setString(3, report.getKategori());
            statement.setString(4, report.getLokasi());
            statement.setString(5, report.getTanggal());
            statement.setString(6, report.getDeskripsi());
            statement.setString(7, report.getStatus());
            statement.setString(8, report.getLinkReferensi());

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);

                    System.out.println("Laporan berhasil disimpan!");
                    System.out.println("ID laporan  : " + id);
                    System.out.println("Nama barang : " + report.getNamaBarang());
                    System.out.println("Link        : " + report.getLinkReferensi());

                    return id;
                }
            }

        } catch (SQLException | NullPointerException e) {
            System.out.println("Gagal menyimpan laporan!");
            e.printStackTrace();
        }

        return -1;
    }

    // Mengambil seluruh laporan
    public static synchronized List<ItemReport> getAllReports() {

        List<ItemReport> reports = new ArrayList<>();
        String sql = "SELECT * FROM laporan_barang ORDER BY id DESC";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet result = statement.executeQuery()
        ) {

            while (result.next()) {
                ItemReport report = new ItemReport(
                    result.getInt("id"),
                    result.getString("jenis_laporan"),
                    result.getString("nama_barang"),
                    result.getString("kategori"),
                    result.getString("lokasi"),
                    result.getString("tanggal"),
                    result.getString("deskripsi"),
                    result.getString("status"),
                    result.getString("link_referensi")
                );

                reports.add(report);
            }

        } catch (SQLException | NullPointerException e) {
            System.out.println("Gagal mengambil laporan!");
            e.printStackTrace();
        }

        return reports;
    }

    // Menghitung seluruh laporan
    public static synchronized int getTotalReports() {

        String sql = "SELECT COUNT(*) AS total FROM laporan_barang";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet result = statement.executeQuery()
        ) {

            if (result.next()) {
                return result.getInt("total");
            }

        } catch (SQLException | NullPointerException e) {
            e.printStackTrace();
        }

        return 0;
    }

    // Menghitung laporan yang menunggu verifikasi
    public static synchronized int getPendingVerificationReports() {

        String sql =
            "SELECT COUNT(*) AS total FROM laporan_barang "
            + "WHERE LOWER(TRIM(status)) = 'menunggu verifikasi'";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet result = statement.executeQuery()
        ) {

            if (result.next()) {
                return result.getInt("total");
            }

        } catch (SQLException | NullPointerException e) {
            System.out.println(
                "Gagal menghitung laporan menunggu verifikasi!"
            );
            e.printStackTrace();
        }

        return 0;
    }

    // Menghitung jumlah laporan berdasarkan jenis
    public static synchronized int getTotalReportsByType(String jenisLaporan) {

        String sql =
            "SELECT COUNT(*) AS total FROM laporan_barang "
            + "WHERE LOWER(jenis_laporan) = LOWER(?)";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setString(1, jenisLaporan);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return result.getInt("total");
                }
            }

        } catch (SQLException | NullPointerException e) {
            System.out.println(
                "Gagal menghitung laporan berdasarkan jenis!"
            );
            e.printStackTrace();
        }

        return 0;
    }

    // Menghitung jumlah laporan yang sudah selesai
    public static synchronized int getCompletedReports() {

        String sql =
            "SELECT COUNT(*) AS total FROM laporan_barang "
            + "WHERE LOWER(status) = 'selesai'";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet result = statement.executeQuery()
        ) {

            if (result.next()) {
                return result.getInt("total");
            }

        } catch (SQLException | NullPointerException e) {
            System.out.println("Gagal menghitung laporan selesai!");
            e.printStackTrace();
        }

        return 0;
    }

    // Mencari laporan menggunakan Java Stream API
    public static synchronized List<ItemReport> searchReports(String keyword) {

        return getAllReports().stream()
            .filter(report ->
                report.getNamaBarang().toLowerCase()
                    .contains(keyword.toLowerCase())
            )
            .collect(Collectors.toList());
    }

    // Filter laporan berdasarkan jenis
    public static synchronized List<ItemReport> filterReports(String jenisLaporan) {

        return getAllReports().stream()
            .filter(report ->
                report.getJenisLaporan().equalsIgnoreCase(jenisLaporan)
            )
            .collect(Collectors.toList());
    }

    // Mengubah status laporan
    public static synchronized boolean updateStatus(int id, String status) {

        String sql = "UPDATE laporan_barang SET status = ? WHERE id = ?";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setString(1, status);
            statement.setInt(2, id);

            int affectedRows = statement.executeUpdate();

            if (affectedRows > 0) {
                System.out.println(
                    "Status laporan ID " + id
                    + " berhasil diubah menjadi " + status
                );
                return true;
            }

        } catch (SQLException | NullPointerException e) {
            System.out.println("Gagal mengubah status laporan!");
            e.printStackTrace();
        }

        return false;
    }

    // Menyimpan informasi file bukti ke database
    public static synchronized boolean addEvidence(int reportId, String fileName) {

        String sql =
            "INSERT INTO bukti_laporan "
            + "(laporan_id, nama_file, lokasi_file) "
            + "VALUES (?, ?, ?)";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setInt(1, reportId);
            statement.setString(2, fileName);
            statement.setString(3, "Server/uploads/" + fileName);

            int result = statement.executeUpdate();

            if (result > 0) {
                System.out.println("Bukti laporan berhasil dicatat!");
                System.out.println("ID laporan: " + reportId);
                System.out.println("Nama file : " + fileName);

                return true;
            }

        } catch (SQLException | NullPointerException e) {
            System.out.println("Gagal menyimpan informasi bukti!");
            e.printStackTrace();
        }

        return false;
    }

    // Mengambil nama file bukti berdasarkan ID laporan
    public static synchronized String getEvidenceFileName(int reportId) {

        String sql =
            "SELECT nama_file FROM bukti_laporan WHERE laporan_id = ?";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setInt(1, reportId);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return result.getString("nama_file");
                }
            }

        } catch (SQLException e) {
            System.out.println(
                "Gagal mengambil nama file bukti: " + e.getMessage()
            );
        }

        return null;
    }
}
