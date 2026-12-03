// FileSenderClient.java
import java.io.*; // Import File, FileInputStream, DataOutputStream, IOException
import java.net.*; // Import Socket
import java.util.Scanner; // Import Scanner

public class FileSenderClient {
    public static void main(String[] args) throws IOException {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter file path to send: ");
        File file = new File(sc.nextLine());
        if (!file.exists()) {
            System.out.println("File not found.");
            return;
        }
        try (
            Socket socket = new Socket("127.0.0.1", 5001);
            DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
            FileInputStream fis = new FileInputStream(file)
        ) {
            dos.writeUTF(file.getName()); // Send filename header
            dos.writeLong(file.length()); // Send file size header
            byte[] buffer = new byte[4096];
            int read;
            while ((read = fis.read(buffer)) > 0) {
                dos.write(buffer, 0, read); // Stream raw file bytes
            }
            dos.flush();
            System.out.println("File transmitted successfully.");
        }
    }
}