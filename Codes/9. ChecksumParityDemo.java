// ChecksumParityDemo.java
public class ChecksumParityDemo {
    // Compute even parity bit ('0' if number of 1s is even, '1' if odd)
    public static char computeEvenParity(String bits) {
        long ones = bits.chars().filter(c -> c == '1').count(); // Count '1' bits
        return (ones % 2 == 0) ? '0' : '1';
    }

    // Compute 16-bit one's complement Internet Checksum (RFC 1071)
    public static int computeInternetChecksum(byte[] data) {
        int sum = 0;
        // Iterate through byte array in 16-bit (2-byte) pairs
        for (int i = 0; i < data.length; i += 2) {
            // Combine two consecutive bytes into a 16-bit unsigned word (pad with 0 if odd length)
            int word = ((data[i] & 0xFF) << 8) + ((i + 1 < data.length) ? (data[i + 1] & 0xFF) : 0);
            sum += word;
            // Wrap around any carry bit beyond 16 bits
            if ((sum & 0xFFFF0000) != 0) {
                sum = (sum & 0xFFFF) + 1;
            }
        }
        // Return bitwise one's complement masked to 16 bits
        return ~sum & 0xFFFF;
    }

    public static void main(String[] args) {
        String frame = "1011001";
        System.out.println("Data: " + frame + " | Even Parity Bit: " + computeEvenParity(frame));
        byte[] packet = "NetworkPacket".getBytes();
        int checksum = computeInternetChecksum(packet);
        System.out.printf("16-bit Internet Checksum: 0x%04X%n", checksum);
    }
}
