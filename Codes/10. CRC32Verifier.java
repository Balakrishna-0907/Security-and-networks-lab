// CRC32Verifier.java
import java.util.zip.CRC32; // Import built-in IEEE 802.3 CRC-32 implementation

public class CRC32Verifier {
    // Compute 32-bit CRC Frame Check Sequence (FCS) for input bytes
    public static long calculateCRC(byte[] data) {
        CRC32 crc = new CRC32(); // Instantiate CRC-32 engine
        crc.update(data); // Feed frame bytes into polynomial division
        return crc.getValue(); // Return 32-bit unsigned CRC value
    }

    public static void main(String[] args) {
        byte[] originalFrame = "FramePayload_Unit3".getBytes();
        // Sender calculates CRC-32 before transmission
        long senderCRC = calculateCRC(originalFrame);
        System.out.printf("Transmitted CRC-32: 0x%08X%n", senderCRC);

        // Simulate a 1-bit channel error by flipping the LSB of byte index 5
        byte[] corruptedFrame = originalFrame.clone();
        corruptedFrame[5] ^= 0x01;

        // Receiver recalculates CRC-32 and checks for integrity mismatch
        long receiverCRC = calculateCRC(corruptedFrame);
        System.out.printf("Received CRC-32   : 0x%08X%n", receiverCRC);
        System.out.println("Frame Integrity   : " + (senderCRC == receiverCRC ? "VALID" : "CORRUPTED (DISCARD)"));
    }
}
