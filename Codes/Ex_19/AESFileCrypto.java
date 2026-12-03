// AESFileCrypto.java
import javax.crypto.*; // Import Cipher, KeyGenerator, SecretKey, CipherInputStream, CipherOutputStream
import javax.crypto.spec.IvParameterSpec; // Import IvParameterSpec
import java.io.*; // Import File, FileInputStream, FileOutputStream, PrintWriter, IOException
import java.security.SecureRandom; // Import SecureRandom

public class AESFileCrypto {
    // Generate a 128-bit AES symmetric key
    public static SecretKey generateKey() throws Exception {
        KeyGenerator keyGen = KeyGenerator.getInstance("AES");
        keyGen.init(128);
        return keyGen.generateKey();
    }

    // Encrypt inputFile into outputFile and prepend the random 16-byte IV
    public static void encryptFile(File inputFile, File outputFile, SecretKey key) throws Exception {
        byte[] iv = new byte[16]; // 128-bit AES block size IV
        new SecureRandom().nextBytes(iv); // Fill IV with cryptographically random bytes
        IvParameterSpec ivSpec = new IvParameterSpec(iv);
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, key, ivSpec);

        try (
            FileOutputStream fos = new FileOutputStream(outputFile);
            FileInputStream fis = new FileInputStream(inputFile)
        ) {
            fos.write(iv); // Store unencrypted IV at start of file for receiver
            try (CipherOutputStream cos = new CipherOutputStream(fos, cipher)) {
                byte[] buffer = new byte[4096];
                int read;
                while ((read = fis.read(buffer)) != -1) {
                    cos.write(buffer, 0, read); // Encrypt and write chunks
                }
            }
        }
    }

    // Read prepended 16-byte IV and decrypt ciphertext into decryptedFile
    public static void decryptFile(File encryptedFile, File decryptedFile, SecretKey key) throws Exception {
        try (FileInputStream fis = new FileInputStream(encryptedFile)) {
            byte[] iv = new byte[16];
            if (fis.read(iv) != 16) throw new IOException("Invalid IV header"); // Extract IV
            IvParameterSpec ivSpec = new IvParameterSpec(iv);
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, key, ivSpec);

            try (
                CipherInputStream cis = new CipherInputStream(fis, cipher);
                FileOutputStream fos = new FileOutputStream(decryptedFile)
            ) {
                byte[] buffer = new byte[4096];
                int read;
                while ((read = cis.read(buffer)) != -1) {
                    fos.write(buffer, 0, read); // Decrypt and write plaintext
                }
            }
        }
    }

    public static void main(String[] args) throws Exception {
        File plain = new File("plaintext.txt");
        try (PrintWriter pw = new PrintWriter(plain)) {
            pw.println("Confidential Network Security Payload - Lab 19.");
        }
        File enc = new File("encrypted.dat");
        File dec = new File("decrypted.txt");
        SecretKey key = generateKey();
        encryptFile(plain, enc, key);
        System.out.println("Encrypted file created: " + enc.getName());
        decryptFile(enc, dec, key);
        System.out.println("Decrypted file created: " + dec.getName());
    }
}