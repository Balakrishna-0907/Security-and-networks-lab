// UDPEchoServer.java
import java.net.*; // Import DatagramSocket, DatagramPacket

public class UDPEchoServer {
    public static void main(String[] args) throws Exception {
        DatagramSocket socket = new DatagramSocket(6000); // Bind UDP socket to port 6000
        byte[] buffer = new byte[1024]; // Receive buffer
        System.out.println("UDP Echo Server running on port 6000...");
        while (true) {
            DatagramPacket request = new DatagramPacket(buffer, buffer.length);
            socket.receive(request); // Block until a datagram arrives
            // Decode only the valid received bytes (0 to request.getLength())
            String msg = new String(request.getData(), 0, request.getLength());
            System.out.println("Client [" + request.getAddress() + ":" + request.getPort() + "]: " + msg);
            byte[] replyBytes = ("ECHO: " + msg).getBytes();
            // Address response datagram back to sender's IP and ephemeral port
            DatagramPacket reply = new DatagramPacket(
                replyBytes, replyBytes.length, request.getAddress(), request.getPort()
            );
            socket.send(reply); // Transmit UDP echo response
        }
    }
}