// MultiClientTCPServer.java
import java.io.*; // Import BufferedReader, InputStreamReader, PrintWriter, IOException
import java.net.*; // Import ServerSocket, Socket

public class MultiClientTCPServer {
    public static void main(String[] args) throws IOException {
        ServerSocket serverSocket = new ServerSocket(5000); // Listen on TCP port 5000
        System.out.println("TCP Multi-Threaded Server started on port 5000...");
        while (true) {
            Socket clientSocket = serverSocket.accept(); // Accept incoming client connection
            System.out.println("New client connected: " + clientSocket.getInetAddress());
            // Spawn an independent thread to handle this client concurrently
            new Thread(new ClientHandler(clientSocket)).start();
        }
    }
}

class ClientHandler implements Runnable {
    private Socket socket;

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    public void run() {
        try (
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
        ) {
            String line;
            while ((line = in.readLine()) != null) {
                if ("BYE".equalsIgnoreCase(line.trim())) break; // Disconnect on "BYE"
                System.out.println("Received [" + socket.getPort() + "]: " + line);
                out.println("SERVER ECHO: " + line.toUpperCase()); // Echo uppercase reply
            }
        } catch (IOException e) {
            System.err.println("Client disconnected abruptly.");
        }
    }
}