// SHA256HashDemo.java
import java.io.*; // Import File, FileInputStream
import java.nio.charset.StandardCharsets; // Import UTF-8 charset
import java.security.*; // Import MessageDigest
import java.util.Scanner; // Import Scanner

public class SHA256HashDemo {
    // Convert a 32-byte digest array into a 64-character lowercase hex string
    public static String bytesToHex(byte[] hash) {
        StringBuilder hexString = new StringBuilder(2 * hash.length);
        for (byte b : hash) {
            String hex = Integer.toHexString(0xff & b); // Convert signed byte to unsigned hex
            if (hex.length() == 1) {
                hexString.append('0'); // Pad single-digit hex values with leading zero
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }

    // Compute SHA-256 digest of a file using an 8KB streaming buffer
    public static String hashFile(File file) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256"); // Initialize SHA-256
        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] buffer = new byte[8192]; // 8KB buffer
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                digest.update(buffer, 0, bytesRead); // Update hash state with file chunk
            }
        }
        return bytesToHex(digest.digest()); // Finalize and convert to hex
    }

    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        System.out.println("1. Hash String  2. Hash File");
        int choice = Integer.parseInt(sc.nextLine());
        if (choice == 1) {
            System.out.print("Enter text: ");
            String text = sc.nextLine();
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            System.out.println("SHA-256: " + bytesToHex(md.digest(text.getBytes(StandardCharsets.UTF_8))));
        } else {
            System.out.print("Enter file path: ");
            File f = new File(sc.nextLine());
            System.out.println("SHA-256: " + hashFile(f));
        }
    }
}