package client;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.Socket;
import java.util.Scanner;

public class Client {

    public static void main(String[] args) {

        String host = "localhost";
        int port = 1234;

        try (
            Socket socket = new Socket(host, port);

            DataOutputStream output =
                new DataOutputStream(socket.getOutputStream());

            DataInputStream input =
                new DataInputStream(socket.getInputStream());

            Scanner scanner = new Scanner(System.in)
        ) {

            System.out.println("==============================");
            System.out.println("       CLIENT BALIK.IN");
            System.out.println("==============================");

            System.out.println("Berhasil terhubung ke Server!");

            System.out.print("Masukkan pesan: ");
            String pesan = scanner.nextLine();

            output.writeUTF(pesan);
            output.flush();

            System.out.println("Pesan berhasil dikirim.");

            String balasan = input.readUTF();

            System.out.println("Balasan Server: " + balasan);

        } catch (Exception e) {

            System.out.println("Gagal terhubung ke Server.");
            e.printStackTrace();
        }
    }
}
