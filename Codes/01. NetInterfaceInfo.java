// NetInterfaceInfo.java
import java.net.*; // Import NetworkInterface, InetAddress, SocketException
import java.util.*; // Import Enumeration

public class NetInterfaceInfo {
    public static void main(String[] args) throws SocketException {
        // Retrieve an enumeration of all network interfaces on the Linux host
        Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
        while (interfaces.hasMoreElements()) {
            NetworkInterface nif = interfaces.nextElement();
            // Skip interfaces that are currently down/inactive
            if (!nif.isUp()) {
                continue;
            }
            System.out.println("Interface: " + nif.getName() + " (" + nif.getDisplayName() + ")");
            // Retrieve the 6-byte hardware MAC address if available (null for loopback)
            byte[] mac = nif.getHardwareAddress();
            if (mac != null) {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < mac.length; i++) {
                    // Format each byte as two uppercase hex digits separated by colons
                    sb.append(String.format("%02X%s", mac[i], (i < mac.length - 1) ? ":" : ""));
                }
                System.out.println("  MAC Address: " + sb);
            }
            // Enumerate and display all IPv4 and IPv6 addresses bound to this interface
            Enumeration<InetAddress> addresses = nif.getInetAddresses();
            while (addresses.hasMoreElements()) {
                InetAddress addr = addresses.nextElement();
                System.out.println("  IP Address: " + addr.getHostAddress());
            }
        }
    }
}
