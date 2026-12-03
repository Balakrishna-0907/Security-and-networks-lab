// FileReceiverServer.java
import java.io.*; // Import DataInputStream, FileOutputStream, IOException
import java.net.*; // Import ServerSocket, Socket

public class FileReceiverServer {
    public static void main(String[] args) throws IOException {
        ServerSocket serverSocket = new ServerSocket(5001); // Listen on TCP port 5001
        System.out.println("File Server listening on port 5001...");
        try (
            Socket socket = serverSocket.accept();
            DataInputStream dis = new DataInputStream(socket.getInputStream())
        ) {
            String fileName = dis.readUTF(); // Read metadata: original filename
            long fileSize = dis.readLong(); // Read metadata: exact byte length
            try (FileOutputStream fos = new FileOutputStream("received_" + fileName)) {
                byte[] buffer = new byte[4096]; // 4KB chunk buffer
                int read;
                long remaining = fileSize;
                // Read exact byte count specified by fileSize
                while ((read = dis.read(buffer, 0, (int) Math.min(buffer.length, remaining))) > 0) {
                    fos.write(buffer, 0, read);
                    remaining -= read;
                }
            }
            System.out.println("Saved: received_" + fileName + " (" + fileSize + " bytes)");
        }
        serverSocket.close();
    }
}