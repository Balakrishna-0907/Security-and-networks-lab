// RSAKeyGenDemo.java
import java.io.*; // Import PrintWriter, IOException
import java.security.*; // Import KeyPairGenerator, KeyPair
import java.util.Base64; // Import Base64

public class RSAKeyGenDemo {
    // Format DER-encoded key bytes into standard 64-character wrapped PEM text
    public static void savePemKey(String fileName, String header, byte[] encoded) throws IOException {
        String base64 = Base64.getMimeEncoder(64, "\n".getBytes()).encodeToString(encoded);
        try (PrintWriter out = new PrintWriter(fileName)) {
            out.println("-----BEGIN " + header + "-----");
            out.println(base64);
            out.println("-----END " + header + "-----");
        }
    }

    public static void main(String[] args) throws Exception {
        KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA"); // Initialize RSA generator
        keyGen.initialize(2048); // Set key size to 2048 bits
        KeyPair pair = keyGen.generateKeyPair(); // Generate public and private key pair
        // Persist keys to PEM files on disk
        savePemKey("public_key.pem", "PUBLIC KEY", pair.getPublic().getEncoded());
        savePemKey("private_key.pem", "PRIVATE KEY", pair.getPrivate().getEncoded());
        System.out.println("RSA-2048 Key Pair successfully saved to public_key.pem and private_key.pem.");
    }
}