package server;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class UDPNotificationServer {

    private static final int UDP_PORT = 5000;

    // Menyimpan ID laporan dan IP pemilik laporan
    private static final Map<Integer, String> reportOwners =
        new ConcurrentHashMap<>();

    // Mencatat IP pengguna yang mengirim laporan
    public static void registerReport(int reportId, String clientIP) {

        reportOwners.put(reportId, clientIP);

        System.out.println("Pemilik laporan berhasil dicatat!");
        System.out.println("ID laporan : " + reportId);
        System.out.println("IP pengguna: " + clientIP);
    }

    // Mengambil IP pemilik laporan
    public static String getReportOwner(int reportId) {
        return reportOwners.get(reportId);
    }

    // Mengirim notifikasi UDP kepada pengguna
    public static void sendNotification(
        String clientIP,
        String message
    ) {

        try (DatagramSocket socket = new DatagramSocket()) {

            byte[] data = message.getBytes(StandardCharsets.UTF_8);

            InetAddress address = InetAddress.getByName(clientIP);

            DatagramPacket packet = new DatagramPacket(
                data,
                data.length,
                address,
                UDP_PORT
            );

            socket.send(packet);

            System.out.println("Notifikasi UDP berhasil dikirim!");
            System.out.println("Tujuan : " + clientIP);
            System.out.println("Pesan  : " + message);

        } catch (Exception e) {

            System.out.println(
                "Gagal mengirim notifikasi UDP: " + e.getMessage()
            );
        }
    }
}
