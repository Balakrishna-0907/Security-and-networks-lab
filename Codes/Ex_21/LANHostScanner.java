// LANHostScanner.java
import java.net.*; // Import InetAddress, Inet4Address, NetworkInterface
import java.util.*; // Import List, ArrayList, Enumeration
import java.util.concurrent.*; // Import ExecutorService, Executors, Future

public class LANHostScanner {
    // Helper method to automatically detect the local IPv4 subnet prefix (e.g., "192.168.1.")
    public static String getLocalSubnetPrefix() throws Exception {
        Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
        while (interfaces.hasMoreElements()) {
            NetworkInterface nif = interfaces.nextElement();
            // Skip loopback and inactive interfaces
            if (!nif.isUp() || nif.isLoopback()) continue;
            Enumeration<InetAddress> addresses = nif.getInetAddresses();
            while (addresses.hasMoreElements()) {
                InetAddress addr = addresses.nextElement();
                // Select the first active site-local IPv4 address
                if (addr instanceof Inet4Address && addr.isSiteLocalAddress()) {
                    String ip = addr.getHostAddress();
                    // Return the network portion up to the last dot (e.g., "192.168.1.")
                    return ip.substring(0, ip.lastIndexOf('.') + 1);
                }
            }
        }
        // Fallback default subnet if no active LAN interface is detected
        return "192.168.1.";
    }

    public static void main(String[] args) throws Exception {
        String subnet = getLocalSubnetPrefix(); // Detect local /24 subnet prefix
        int timeoutMs = 300; // 300 ms timeout per host probe
        System.out.println("Scanning Local Subnet: " + subnet + "1 to " + subnet + "254 ...");

        // Create a pool of 50 worker threads for fast parallel scanning
        ExecutorService executor = Executors.newFixedThreadPool(50);
        // Map each target IP string to its asynchronous Future<Boolean> result
        Map<String, Future<Boolean>> futures = new LinkedHashMap<>();

        // Submit 254 concurrent reachability tasks (.1 through .254)
        for (int i = 1; i <= 254; i++) {
            final String hostIp = subnet + i;
            futures.put(hostIp, executor.submit(() -> {
                InetAddress inet = InetAddress.getByName(hostIp);
                return inet.isReachable(timeoutMs); // Probe host within 300 ms
            }));
        }

        List<String> activeHosts = new ArrayList<>();
        List<String> inactiveHosts = new ArrayList<>();
        // Collect results in ascending IP order
        for (Map.Entry<String, Future<Boolean>> entry : futures.entrySet()) {
            String ip = entry.getKey();
            if (entry.getValue().get()) {
                // Resolve hostname if available and add to active list
                String hostName = InetAddress.getByName(ip).getHostName();
                activeHosts.add(ip + " (" + hostName + ")");
            } else {
                inactiveHosts.add(ip);
            }
        }
        // Shut down the thread pool
        executor.shutdown();

        // Display Active Hosts
        System.out.println("\n=== ACTIVE LAN HOSTS (" + activeHosts.size() + ") ===");
        activeHosts.forEach(h -> System.out.println("[ONLINE] " + h));

        // Display Inactive Hosts summary and sample list
        System.out.println("\n=== INACTIVE / UNREACHABLE LAN HOSTS (" + inactiveHosts.size() + ") ===");
        System.out.println("Sample Inactive IPs: " + inactiveHosts.subList(0, Math.min(10, inactiveHosts.size())) + " ...");
    }
}