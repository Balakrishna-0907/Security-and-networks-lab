// SecureCompressedServer.java (JDK 8 Compatible)
import javax.crypto.*; // Import Cipher
import javax.crypto.spec.*; // Import SecretKeySpec, IvParameterSpec
import java.io.*; // Import DataInputStream, DataOutputStream, ByteArrayOutputStream, File
import java.net.*; // Import ServerSocket, Socket
import java.nio.charset.StandardCharsets; // Import StandardCharsets.UTF_8
import java.nio.file.Files; // Import Files
import java.security.*; // Import SecureRandom
import java.util.zip.GZIPOutputStream; // Import GZIPOutputStream

public class SecureCompressedServer {
    private static final byte[] KEY_BYTES = "SecNetLab2026Key".getBytes(StandardCharsets.UTF_8);

    public static void main(String[] args) throws Exception {
        // Create sample confidential file on server using JDK 8 Files.write()
        String reportContent = "TOP SECRET NETWORK REPORT:\nAll nodes operational.\nEnd of transmission.";
        Files.write(new File("secret_report.txt").toPath(), reportContent.getBytes(StandardCharsets.UTF_8));

        ServerSocket serverSocket = new ServerSocket(5050);
        System.out.println("Secure Compressed File Server listening on port 5050...");
        while (true) {
            try (
                Socket socket = serverSocket.accept();
                DataInputStream dis = new DataInputStream(socket.getInputStream());
                DataOutputStream dos = new DataOutputStream(socket.getOutputStream())
            ) {
                String requestedFile = dis.readUTF(); // Read requested filename
                File file = new File(requestedFile);
                if (!file.exists()) {
                    dos.writeBoolean(false); // Notify client file does not exist
                    continue;
                }
                dos.writeBoolean(true);

                // Step 1: Compress file bytes in memory using GZIP
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                try (GZIPOutputStream gzos = new GZIPOutputStream(baos)) {
                    gzos.write(Files.readAllBytes(file.toPath()));
                }
                byte[] compressedData = baos.toByteArray();

                // Step 2: Encrypt compressed bytes with fresh 16-byte IV
                byte[] iv = new byte[16];
                new SecureRandom().nextBytes(iv);
                Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
                cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(KEY_BYTES, "AES"), new IvParameterSpec(iv));
                byte[] encryptedPayload = cipher.doFinal(compressedData);

                // Step 3: Transmit [16-byte IV] + [Length] + [Encrypted-Compressed Bytes]
                dos.write(iv);
                dos.writeInt(encryptedPayload.length);
                dos.write(encryptedPayload);
                dos.flush();
                System.out.println("Sent encrypted-compressed file: " + requestedFile);
            }
        }
    }
}