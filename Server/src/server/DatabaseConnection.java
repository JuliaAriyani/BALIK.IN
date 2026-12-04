package server;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL =
        "jdbc:mysql://localhost:3306/balikin_db";

    private static final String USER = "root";

    private static final String PASSWORD = "";

    public static Connection getConnection() {

        try {
            Connection connection = DriverManager.getConnection(
                URL, USER, PASSWORD
            );

            System.out.println("Berhasil terhubung ke database BALIK.IN!");

            return connection;

        } catch (SQLException e) {

            System.out.println("Gagal terhubung ke database!");
            e.printStackTrace();

            return null;
        }
    }
}
