package server;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.UUID;

public class FileStorage {

    private static final String UPLOAD_DIR =
        "Server/uploads/";

    // Menyimpan file berdasarkan ukuran yang dikirim Client
    public static String saveFile(
        InputStream input,
        String originalFileName,
        long fileSize
    ) throws IOException {

        if (fileSize <= 0) {
            throw new IOException("Ukuran file tidak valid.");
        }

        if (fileSize > 20L * 1024 * 1024) {
            throw new IOException("Ukuran file maksimal 20 MB.");
        }

        File folder = new File(UPLOAD_DIR);

        if (!folder.exists() && !folder.mkdirs()) {
            throw new IOException(
                "Gagal membuat folder penyimpanan."
            );
        }

        // Mengambil ekstensi file
        String extension = "";
        int dot = originalFileName.lastIndexOf(".");

        if (dot >= 0) {
            extension = originalFileName.substring(dot);

            if (!extension.matches("\\.[a-zA-Z0-9]{1,10}")) {
                extension = "";
            }
        }

        // Membuat nama file unik
        String fileName = UUID.randomUUID() + extension;

        File destination = new File(folder, fileName);

        long remaining = fileSize;

        try (
            OutputStream output =
                new FileOutputStream(destination)
        ) {

            byte[] buffer = new byte[4096];

            while (remaining > 0) {

                int bytesRead = input.read(
                    buffer,
                    0,
                    (int) Math.min(buffer.length, remaining)
                );

                if (bytesRead == -1) {
                    throw new IOException(
                        "Pengiriman file terputus."
                    );
                }

                output.write(buffer, 0, bytesRead);

                remaining -= bytesRead;
            }

        } catch (IOException e) {

            destination.delete();
            throw e;
        }

        System.out.println("File berhasil disimpan!");
        System.out.println("Nama file: " + fileName);
        System.out.println("Ukuran   : " + fileSize + " byte");

        return fileName;
    }

    // Membaca file bukti secara bertahap
    public static InputStream getFile(
        String fileName
    ) throws IOException {

        if (!isValidFileName(fileName)) {
            throw new IOException("Nama file tidak valid.");
        }

        File file = new File(UPLOAD_DIR, fileName);

        if (!file.exists() || !file.isFile()) {
            throw new IOException("File tidak ditemukan!");
        }

        return new FileInputStream(file);
    }

    // Menghapus file bukti
    public static boolean deleteFile(String fileName) {

        if (!isValidFileName(fileName)) {
            return false;
        }

        File file = new File(UPLOAD_DIR, fileName);

        return file.exists() && file.isFile() && file.delete();
    }

    // Validasi nama file
    public static boolean isValidFileName(String fileName) {

        return fileName != null
            && !fileName.isBlank()
            && !fileName.contains("..")
            && !fileName.contains("/")
            && !fileName.contains("\\");
    }
}
