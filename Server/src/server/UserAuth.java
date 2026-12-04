package server;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserAuth {

    // Login pengguna
    public static String[] login(String username, String password) {

        String sql = "SELECT username, password, nama_lengkap, role "
                   + "FROM pengguna WHERE username = ?";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setString(1, username);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    String storedPassword =
                        result.getString("password");

                    boolean valid =
                        PasswordUtil.verifyPassword(
                            password,
                            storedPassword
                        );

                    if (valid) {

                        return new String[] {
                            "SUCCESS",
                            result.getString("username"),
                            result.getString("nama_lengkap"),
                            result.getString("role")
                        };
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return new String[] {
            "FAILED",
            "",
            "",
            ""
        };
    }

    // Registrasi akun pengguna baru
    public static String register(
        String nama,
        String username,
        String password
    ) {

        String sql = "INSERT INTO pengguna "
                   + "(username, password, nama_lengkap, role) "
                   + "VALUES (?, ?, ?, 'USER')";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            String hashedPassword =
                PasswordUtil.hashPassword(password);

            statement.setString(1, username);
            statement.setString(2, hashedPassword);
            statement.setString(3, nama);

            statement.executeUpdate();

            return "SUCCESS: Registrasi berhasil! Silakan login.";

        } catch (SQLException e) {

            if (e.getErrorCode() == 1062) {
                return "ERROR: Username sudah digunakan!";
            }

            e.printStackTrace();

            return "ERROR: Registrasi gagal. "
                + e.getMessage();

        } catch (Exception e) {

            e.printStackTrace();

            return "ERROR: Terjadi kesalahan saat registrasi.";
        }
    }
}
