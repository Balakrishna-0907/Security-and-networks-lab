// UDPEchoClient.java
import java.net.*; // Import DatagramSocket, DatagramPacket, InetAddress
import java.util.Scanner; // Import Scanner

public class UDPEchoClient {
    public static void main(String[] args) throws Exception {
        DatagramSocket socket = new DatagramSocket(); // Bind to any available ephemeral port
        InetAddress serverAddr = InetAddress.getByName("127.0.0.1");
        Scanner sc = new Scanner(System.in);
        System.out.println("Enter UDP message (type EXIT to quit):");
        while (true) {
            String msg = sc.nextLine();
            if ("EXIT".equalsIgnoreCase(msg)) break; // Exit on keyword
            byte[] data = msg.getBytes();
            // Send datagram to server on port 6000
            socket.send(new DatagramPacket(data, data.length, serverAddr, 6000));
            byte[] buf = new byte[1024];
            DatagramPacket reply = new DatagramPacket(buf, buf.length);
            socket.receive(reply); // Wait for server reply
            System.out.println(new String(reply.getData(), 0, reply.getLength()));
        }
        socket.close();
    }
}