// UDPTimeServer.java
import java.net.*; // Import DatagramSocket, DatagramPacket
import java.time.ZonedDateTime; // Import timezone-aware date/time
import java.time.format.DateTimeFormatter; // Import RFC_1123_DATE_TIME formatter

public class UDPTimeServer {
    public static void main(String[] args) throws Exception {
        DatagramSocket socket = new DatagramSocket(6002); // Listen on UDP port 6002
        byte[] buf = new byte[256];
        System.out.println("UDP Time Server active on port 6002...");
        while (true) {
            DatagramPacket req = new DatagramPacket(buf, buf.length);
            socket.receive(req); // Receive client time request
            // Format current server timestamp per RFC 1123 standard
            String timestamp = ZonedDateTime.now().format(DateTimeFormatter.RFC_1123_DATE_TIME);
            byte[] respBytes = timestamp.getBytes();
            // Send formatted timestamp back to client
            socket.send(new DatagramPacket(respBytes, respBytes.length, req.getAddress(), req.getPort()));
        }
    }
}