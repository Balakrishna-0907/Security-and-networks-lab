// PacketSwitchingSim.java
import java.util.*; // Import List, ArrayList, Collections, Comparator

public class PacketSwitchingSim {
    // Standard JDK 8 static class representing a datagram fragment (replaces Java 16 record)
    static class Packet {
        private final int seqNo;
        private final String payload;
        private final boolean moreFragments;

        public Packet(int seqNo, String payload, boolean moreFragments) {
            this.seqNo = seqNo;
            this.payload = payload;
            this.moreFragments = moreFragments;
        }

        public int getSeqNo() { return seqNo; }
        public String getPayload() { return payload; }

        @Override
        public String toString() {
            return "Packet[seqNo=" + seqNo + ", payload=" + payload + ", moreFragments=" + moreFragments + "]";
        }
    }

    public static void main(String[] args) {
        String message = "DATA_COMMUNICATION_AND_NETWORKS_PACKET_SWITCHING";
        int mtu = 10; // Maximum Transmission Unit (10 bytes per packet payload)
        List<Packet> networkQueue = new ArrayList<>();

        // Sender Fragmentation: Divide message into MTU-sized chunks
        int seq = 0;
        for (int i = 0; i < message.length(); i += mtu) {
            int end = Math.min(i + mtu, message.length());
            boolean mf = end < message.length(); // True if additional fragments follow
            networkQueue.add(new Packet(seq++, message.substring(i, end), mf));
        }

        // Simulate dynamic routing delays causing out-of-order arrival
        Collections.shuffle(networkQueue);
        System.out.println("Packets arriving at destination (Out-of-Order):");
        for (Packet p : networkQueue) {
            System.out.println(p);
        }

        // Receiver Reassembly: Sort packets in ascending sequence number order
        networkQueue.sort(Comparator.comparingInt(Packet::getSeqNo));
        StringBuilder reassembled = new StringBuilder();
        for (Packet p : networkQueue) {
            reassembled.append(p.getPayload()); // Append ordered payloads
        }
        System.out.println("\nReassembled Message: " + reassembled);
    }
}
