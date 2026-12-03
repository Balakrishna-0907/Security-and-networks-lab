// UDPBroadcastClient.java
import java.net.*; // Import DatagramSocket, DatagramPacket, InetSocketAddress

public class UDPBroadcastClient {
    public static void main(String[] args) throws Exception {
        DatagramSocket socket = new DatagramSocket(null); // Create unbound socket
        socket.setReuseAddress(true); // Allow multiple processes to bind to port 6001 simultaneously
        socket.bind(new InetSocketAddress(6001)); // Bind to wildcard 0.0.0.0:6001
        byte[] buffer = new byte[1024];
        System.out.println("Listening for UDP Broadcasts on port 6001...");
        while (true) {
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
            socket.receive(packet); // Capture broadcast datagram
            String received = new String(packet.getData(), 0, packet.getLength());
            System.out.println("From " + packet.getAddress() + " -> " + received);
        }
    }
}