// UDPTimeClient.java
import java.net.*; // Import DatagramSocket, DatagramPacket, InetAddress

public class UDPTimeClient {
    public static void main(String[] args) throws Exception {
        DatagramSocket socket = new DatagramSocket();
        socket.setSoTimeout(3000); // Timeout after 3 seconds if server is unreachable
        byte[] reqData = "TIME_REQ".getBytes();
        long start = System.nanoTime(); // Record high-precision start timestamp
        socket.send(new DatagramPacket(reqData, reqData.length, InetAddress.getByName("127.0.0.1"), 6002));
        byte[] respBuf = new byte[256];
        DatagramPacket resp = new DatagramPacket(respBuf, respBuf.length);
        socket.receive(resp); // Receive server timestamp
        long rttMicros = (System.nanoTime() - start) / 1000; // Compute RTT in microseconds
        System.out.println("Server Timestamp: " + new String(resp.getData(), 0, resp.getLength()));
        System.out.println("Round-Trip Time (RTT): " + rttMicros + " μs");
        socket.close();
    }
}