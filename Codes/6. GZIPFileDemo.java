// GZIPFileDemo.java
import java.io.*; // Import File, FileInputStream, FileOutputStream, PrintWriter, IOException
import java.util.zip.*; // Import GZIPOutputStream, GZIPInputStream

public class GZIPFileDemo {
    // Compress source file into target .gz file
    public static void compressGzip(File source, File target) throws IOException {
        try (
            FileInputStream fis = new FileInputStream(source); // Read uncompressed source
            FileOutputStream fos = new FileOutputStream(target); // Write compressed target
            GZIPOutputStream gzos = new GZIPOutputStream(fos) // Apply GZIP DEFLATE compression
        ) {
            byte[] buffer = new byte[4096]; // 4KB transfer buffer
            int len;
            while ((len = fis.read(buffer)) > 0) {
                gzos.write(buffer, 0, len); // Write compressed chunks
            }
        }
    }

    // Decompress source .gz file into restored target file
    public static void decompressGzip(File source, File target) throws IOException {
        try (
            FileInputStream fis = new FileInputStream(source); // Read compressed .gz file
            GZIPInputStream gzis = new GZIPInputStream(fis); // Inflate GZIP stream
            FileOutputStream fos = new FileOutputStream(target) // Write restored output
        ) {
            byte[] buffer = new byte[4096]; // 4KB transfer buffer
            int len;
            while ((len = gzis.read(buffer)) > 0) {
                fos.write(buffer, 0, len); // Write decompressed bytes
            }
        }
    }

    public static void main(String[] args) throws IOException {
        // Create a sample 500-line text file
        File original = new File("sample_data.txt");
        try (PrintWriter pw = new PrintWriter(original)) {
            for (int i = 0; i < 500; i++) {
                pw.println("Data Communication and Networks Lab GZIP Test Line " + i);
            }
        }
        File compressed = new File("sample_data.txt.gz");
        File decompressed = new File("restored_sample_data.txt");
        compressGzip(original, compressed); // Compress file
        decompressGzip(compressed, decompressed); // Decompress file
        // Display byte sizes and compression ratio
        System.out.printf(
            "Original: %d bytes | Compressed: %d bytes | Ratio: %.2fx%n",
            original.length(), compressed.length(),
            (double) original.length() / compressed.length()
        );
    }
}
