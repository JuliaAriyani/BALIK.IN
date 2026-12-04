package server;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class AdminSetup {

    public static void main(String[] args) {

        String sql = "INSERT INTO pengguna "
            + "(username, password, nama_lengkap, role) "
            + "VALUES (?, ?, ?, 'ADMIN')";

        String username = "admin";
        String password = PasswordUtil.hashPassword("admin123");
        String namaLengkap = "Administrator BALIK.IN";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setString(1, username);
            statement.setString(2, password);
            statement.setString(3, namaLengkap);

            statement.executeUpdate();

            System.out.println("Akun Admin berhasil dibuat!");
            System.out.println("Username : admin");
            System.out.println("Password : admin123");

        } catch (SQLException e) {
            System.out.println("Gagal membuat akun Admin.");
            System.out.println("Kemungkinan username admin sudah tersedia.");
            e.printStackTrace();
        }
    }
}