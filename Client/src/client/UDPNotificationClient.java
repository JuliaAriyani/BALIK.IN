package client;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.nio.charset.StandardCharsets;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JDialog;
import javax.swing.SwingUtilities;

public class UDPNotificationClient implements Runnable {

    private static final int UDP_PORT = 5000;

    private volatile boolean running = true;
    private DatagramSocket socket;

    private final JFrame parent;

    public UDPNotificationClient(JFrame parent) {
        this.parent = parent;
    }

    @Override
    public void run() {

        try {
            socket = new DatagramSocket(UDP_PORT);

            System.out.println(
                "Client menunggu notifikasi UDP pada port " + UDP_PORT
            );

            while (running) {

                byte[] buffer = new byte[1024];

                DatagramPacket packet =
                    new DatagramPacket(buffer, buffer.length);

                socket.receive(packet);

                String message = new String(
                    packet.getData(),
                    packet.getOffset(),
                    packet.getLength(),
                    StandardCharsets.UTF_8
                );

                System.out.println("Notifikasi diterima: " + message);

                SwingUtilities.invokeLater(() -> {

                    JOptionPane pane = new JOptionPane(
                        message,
                        JOptionPane.INFORMATION_MESSAGE
                    );

                    JDialog dialog = pane.createDialog(
                        parent,
                        "Notifikasi BALIK.IN"
                    );

                    dialog.setAlwaysOnTop(true);
                    dialog.setVisible(true);

                });
            }

        } catch (Exception e) {

            if (running) {
                System.out.println(
                    "UDP Client error: " + e.getMessage()
                );
                e.printStackTrace();
            }

        } finally {

            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        }
    }

    public void stop() {

        running = false;

        if (socket != null && !socket.isClosed()) {
            socket.close();
        }
    }
}
