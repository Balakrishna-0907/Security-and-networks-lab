// DNSLookupTool.java
import java.net.*; // Import InetAddress and UnknownHostException classes
import java.util.Scanner; // Import Scanner to capture user input from the console

public class DNSLookupTool {
    public static void main(String[] args) {
        // Initialize Scanner to read the target domain name or IP address from keyboard
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter Domain Name or IP Address: ");
        // Read the user input and remove leading/trailing whitespace
        String input = sc.nextLine().trim();
        try {
            // Perform DNS resolution to retrieve all IPv4 (A) and IPv6 (AAAA) records for the host
            InetAddress[] addresses = InetAddress.getAllByName(input);
            // Iterate through every resolved InetAddress record
            for (InetAddress addr : addresses) {
                // Print the hostname associated with this InetAddress instance
                System.out.println("Host Name     : " + addr.getHostName());
                // Perform a reverse DNS lookup (PTR) to retrieve the Fully Qualified Domain Name (FQDN)
                System.out.println("Canonical Name: " + addr.getCanonicalHostName());
                // Extract and print the raw textual IPv4 or IPv6 address
                System.out.println("IP Address    : " + addr.getHostAddress());
                // Test whether the resolved IP address is reachable within a 2000ms (2-second) timeout
                System.out.println("Reachable (2s): " + addr.isReachable(2000));
                System.out.println("----------------------------------------");
            }
        } catch (Exception e) {
            // Catch and display DNS lookup errors (eg., UnknownHostException when domain doesnt exist)
            System.err.println("DNS Resolution Failed: " + e.getMessage());
        } finally {
            // Close the Scanner resource to prevent resource leaks
            sc.close();
        }
    }
}
