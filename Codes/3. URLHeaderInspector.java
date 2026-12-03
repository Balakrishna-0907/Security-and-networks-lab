// URLHeaderInspector.java
import java.net.*; // Import URL and HttpURLConnection classes
import java.util.*; // Import Map and List interfaces for iterating over HTTP headers

public class URLHeaderInspector {
    public static void main(String[] args) throws Exception {
        // Construct a URL instance directly (standard JDK 8 approach)
        URL url = new URL("http://example.com");
        // Extract and print the individual structural components of the URL
        System.out.println("=== URL Component Breakdown ===");
        System.out.println("Protocol    : " + url.getProtocol()); // Application scheme (e.g., http)
        System.out.println("Host        : " + url.getHost()); // Target domain name or IP
        System.out.println("Explicit Port: " + url.getPort()); // Returns -1 if port is omitted in URL
        System.out.println("Default Port: " + url.getDefaultPort()); // Returns standard port (HTTP - 80)
        System.out.println("Path        : " + url.getPath()); // Resource path on the server
        System.out.println("Query       : " + url.getQuery()); // Query parameters after '?' (if any)

        // Open an HTTP connection to the parsed URL
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        // Configure the HTTP method to HEAD to fetch response headers without downloading the body
        conn.setRequestMethod("HEAD");
        // Set a 5-second connection timeout to prevent indefinite hanging
        conn.setConnectTimeout(5000);

        // Send the HTTP request and display the numeric HTTP status code (e.g., 200 OK)
        System.out.println("\nHTTP Response Code: " + conn.getResponseCode());
        System.out.println("=== HTTP Response Headers ===");
        // Retrieve all response headers as a Map and iterate through each header field
        for (Map.Entry<String, List<String>> header : conn.getHeaderFields().entrySet()) {
            System.out.println(header.getKey() + ": " + header.getValue());
        }
        // Close the underlying HTTP connection socket
        conn.disconnect();
    }
}
