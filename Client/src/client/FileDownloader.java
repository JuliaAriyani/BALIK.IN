package client;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.Socket;

public class FileDownloader {

    private static final String HOST = "localhost";
    private static final int PORT = 1234;

    private static final String DOWNLOAD_DIR =
        "Client/uploads/";

    // Interface untuk melaporkan progres download
    public interface ProgressListener {
        void onProgress(long downloaded, long total);
    }

    // Download tanpa menampilkan progres
    public static String downloadFile(String fileName) {
        return downloadFile(fileName, null);
    }

    // Download dengan progres
    public static String downloadFile(
        String fileName,
        ProgressListener listener
    ) {

        // Validasi nama file
        if (fileName == null
            || fileName.isBlank()
            || fileName.contains("..")
            || fileName.contains("/")
            || fileName.contains("\\")) {

            return "ERROR: Nama file tidak valid.";
        }

        File folder = new File(DOWNLOAD_DIR);

        if (!folder.exists() && !folder.mkdirs()) {
            return "ERROR: Folder download gagal dibuat.";
        }

        File destination = new File(folder, fileName);

        try (
            Socket socket = new Socket(HOST, PORT);
            DataOutputStream output =
                new DataOutputStream(socket.getOutputStream());
            DataInputStream input =
                new DataInputStream(socket.getInputStream())
        ) {

            socket.setSoTimeout(30000);

            // Meminta file kepada Server
            output.writeUTF("DOWNLOAD_FILE");
            output.writeUTF(fileName);
            output.flush();

            boolean success = input.readBoolean();

            if (!success) {
                return "ERROR: File tidak ditemukan di Server.";
            }

            long fileSize = input.readLong();
            long downloaded = 0;

            // Mengunduh file secara bertahap
            try (
                FileOutputStream fileOutput =
                    new FileOutputStream(destination)
            ) {

                byte[] buffer = new byte[4096];

                while (downloaded < fileSize) {

                    int bytesRead = input.read(
                        buffer,
                        0,
                        (int) Math.min(
                            buffer.length,
                            fileSize - downloaded
                        )
                    );

                    if (bytesRead == -1) {
                        throw new IOException(
                            "Download terputus."
                        );
                    }

                    fileOutput.write(
                        buffer,
                        0,
                        bytesRead
                    );

                    downloaded += bytesRead;

                    // Mengirim informasi progres
                    if (listener != null) {
                        listener.onProgress(
                            downloaded,
                            fileSize
                        );
                    }
                }

                fileOutput.flush();
            }

            return "SUCCESS: File berhasil diunduh ke "
                + destination.getAbsolutePath();

        } catch (Exception e) {

            // Menghapus file yang tidak selesai diunduh
            if (destination.exists()) {
                destination.delete();
            }

            return "ERROR: " + e.getMessage();
        }
    }
}
