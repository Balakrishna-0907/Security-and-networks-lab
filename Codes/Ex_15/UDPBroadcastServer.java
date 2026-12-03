// UDPBroadcastServer.java
import java.net.*; // Import DatagramSocket, DatagramPacket, InetAddress

public class UDPBroadcastServer {
    public static void main(String[] args) throws Exception {
        DatagramSocket socket = new DatagramSocket();
        socket.setBroadcast(true); // Enable OS broadcast permission (SO_BROADCAST)
        InetAddress broadcastAddr = InetAddress.getByName("255.255.255.255"); // Limited broadcast IP
        int seq = 1;
        System.out.println("Broadcasting packets to 255.255.255.255:6001...");
        while (true) {
            String message = "BEACON_PKT #" + seq++;
            byte[] buffer = message.getBytes();
            // Send datagram to all listening hosts on subnet port 6001
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length, broadcastAddr, 6001);
            socket.send(packet);
            System.out.println("Sent: " + message);
            Thread.sleep(2000); // Wait 2 seconds between beacons
        }
    }
}