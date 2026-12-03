// FramingStuffing.java
public class FramingStuffing {
    // Bit-oriented stuffing: inserts '0' after five consecutive '1' bits
    public static String bitStuff(String data) {
        StringBuilder stuffed = new StringBuilder();
        int onesCount = 0; // Tracks consecutive '1's
        for (char bit : data.toCharArray()) {
            stuffed.append(bit);
            if (bit == '1') {
                onesCount++;
                // Stuff a '0' bit after five consecutive '1's to avoid mimicking 01111110 flag
                if (onesCount == 5) {
                    stuffed.append('0');
                    onesCount = 0;
                }
            } else {
                onesCount = 0; // Reset counter on '0'
            }
        }
        return "01111110 " + stuffed + " 01111110"; // Delimit with HDLC flags
    }

    // Character-oriented byte stuffing: escapes in-band FLAG or ESC characters
    public static String byteStuff(String payload, char flag, char esc) {
        StringBuilder framed = new StringBuilder().append(flag); // Start FLAG
        for (char c : payload.toCharArray()) {
            // Prefix payload occurrences of FLAG or ESC with ESC
            if (c == flag || c == esc) {
                framed.append(esc);
            }
            framed.append(c);
        }
        return framed.append(flag).toString(); // End FLAG
    }

    public static void main(String[] args) {
        String rawBits = "0111111011111010";
        System.out.println("Original Bits : " + rawBits);
        System.out.println("Bit Stuffed   : " + bitStuff(rawBits));
        String rawText = "HELLO$WORLD\\END";
        System.out.println("\nOriginal Text : " + rawText);
        System.out.println("Byte Stuffed  : " + byteStuff(rawText, '$', '\\'));
    }
}
