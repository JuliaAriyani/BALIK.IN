package server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import handler.ClientHandler;

public class Server {

    public static void main(String[] args) {

        int port = 1234;

        ExecutorService pool =
                Executors.newFixedThreadPool(10);

        try (ServerSocket server = new ServerSocket(port)) {

            System.out.println("==============================");
            System.out.println("       SERVER BALIK.IN");
            System.out.println("==============================");

            System.out.println(
                "Server berjalan pada port: " + port
            );

            System.out.println(
                "Menunggu koneksi dari client...\n"
            );

            while (true) {

                // Menerima koneksi dari client
                Socket client = server.accept();

                System.out.println(
                    "Client berhasil terhubung: "
                    + client.getInetAddress()
                );

                // Menjalankan ClientHandler menggunakan thread pool
                pool.execute(new ClientHandler(client));
            }

        } catch (IOException e) {

            System.out.println("Server mengalami kesalahan:");
            e.printStackTrace();

        } finally {
            pool.shutdown();
        }
    }
}
