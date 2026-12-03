// IPv4SubnetCalc.java
import java.net.InetAddress; // Import InetAddress for IP byte conversion

public class IPv4SubnetCalc {
    // Convert a 32-bit integer back into dotted-decimal IPv4 format (A.B.C.D)
    public static String intToIp(int ip) {
        return ((ip >> 24) & 0xFF) + "." +
               ((ip >> 16) & 0xFF) + "." +
               ((ip >> 8) & 0xFF) + "." +
               (ip & 0xFF);
    }

    public static void main(String[] args) throws Exception {
        String ipStr = "192.168.10.45"; // Input IPv4 host address
        int prefix = 26; // CIDR prefix length (/26)

        // Convert 4 octets into a single 32-bit integer
        byte[] bytes = InetAddress.getByName(ipStr).getAddress();
        int ip = ((bytes[0] & 0xFF) << 24) |
                 ((bytes[1] & 0xFF) << 16) |
                 ((bytes[2] & 0xFF) << 8) |
                 (bytes[3] & 0xFF);

        int mask = 0xFFFFFFFF << (32 - prefix); // Generate 32-bit subnet mask
        int network = ip & mask; // Bitwise AND isolates network prefix
        int broadcast = network | ~mask; // Bitwise OR with inverted mask sets host bits to 1
        int usableHosts = (int) Math.pow(2, 32 - prefix) - 2; // Subtract network & broadcast IPs

        // Print complete CIDR subnet calculation results
        System.out.println("IP / CIDR        : " + ipStr + "/" + prefix);
        System.out.println("Subnet Mask      : " + intToIp(mask));
        System.out.println("Network Address  : " + intToIp(network));
        System.out.println("Broadcast Address: " + intToIp(broadcast));
        System.out.println("Usable Host Range: " + intToIp(network + 1) + " - " + intToIp(broadcast - 1));
        System.out.println("Total Usable IPs : " + usableHosts);
    }
}