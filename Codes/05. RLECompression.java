// RLECompression.java (JDK 8 Compatible)
public class RLECompression {
    // Compress consecutive repeating characters into <character><count> pairs
    public static String compress(String input) {
        StringBuilder encoded = new StringBuilder(); // Buffer for compressed output
        int i = 0; // Pointer to traverse input string
        while (i < input.length()) {
            char ch = input.charAt(i); // Current character being counted
            int count = 1; // Initialize run length to 1
            // Count how many adjacent characters match 'ch'
            while (i + 1 < input.length() && input.charAt(i + 1) == ch) {
                count++;
                i++;
            }
            // Append character and its run length to encoded result
            encoded.append(ch).append(count);
            i++; // Move to next distinct character
        }
        return encoded.toString();
    }

    // Reconstruct original string from <character><count> pairs using JDK 8 loop
    public static String decompress(String encoded) {
        StringBuilder decoded = new StringBuilder(); // Buffer for restored text
        // Step by 2 since each run consists of 1 character + 1 digit
        for (int i = 0; i < encoded.length(); i += 2) {
            char ch = encoded.charAt(i); // Extract character
            int count = Character.getNumericValue(encoded.charAt(i + 1)); // Extract run length
            // Append 'ch' 'count' times (replaces Java 11 String.repeat for JDK 8 compatibility)
            for (int j = 0; j < count; j++) {
                decoded.append(ch);
            }
        }
        return decoded.toString();
    }

    public static void main(String[] args) {
        String data = "AAAAABBBCCCCCCDD"; // Highly repetitive test string
        String comp = compress(data); // Perform RLE compression
        // Display compression metrics and verify lossless restoration
        System.out.println("Original    : " + data + " (Length: " + data.length() + ")");
        System.out.println("Compressed  : " + comp + " (Length: " + comp.length() + ")");
        System.out.println("Decompressed: " + decompress(comp));
    }
}
