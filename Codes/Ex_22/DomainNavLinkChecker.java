// DomainNavLinkChecker.java (JDK 8 Compatible)
import java.io.*; // Import BufferedReader, InputStreamReader, IOException
import java.net.*; // Import URL, HttpURLConnection, SocketTimeoutException
import java.nio.charset.StandardCharsets; // Import UTF-8 charset
import java.util.*; // Import Set, LinkedHashSet
import java.util.regex.*; // Import Pattern, Matcher for HTML anchor extraction

public class DomainNavLinkChecker {
    // Fetch HTML source of a webpage using JDK 8 HttpURLConnection
    public static String fetchHtml(String urlString, int timeoutMs) throws IOException {
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setRequestProperty("User-Agent", "Mozilla/5.0 (SecNetLab JDK8 LinkChecker)");
        conn.setConnectTimeout(timeoutMs);
        conn.setReadTimeout(timeoutMs);

        StringBuilder html = new StringBuilder();
        try (BufferedReader in = new BufferedReader(
                new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = in.readLine()) != null) {
                html.append(line).append("\n");
            }
        } finally {
            conn.disconnect();
        }
        return html.toString();
    }

    // Test HTTP reachability and detect connection/read timeouts
    public static void checkUrlStatus(String targetUrl, int timeoutMs) {
        try {
            HttpURLConnection conn = (HttpURLConnection) new URL(targetUrl).openConnection();
            conn.setRequestMethod("HEAD"); // Request headers only for fast verification
            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (SecNetLab JDK8 LinkChecker)");
            conn.setConnectTimeout(timeoutMs); // Max time for TCP + TLS handshake
            conn.setReadTimeout(timeoutMs); // Max time to wait for server response

            int statusCode = conn.getResponseCode();
            // Fallback to GET if server blocks HEAD requests (HTTP 405)
            if (statusCode == HttpURLConnection.HTTP_METHOD_NOT_ALLOWED) {
                conn.disconnect();
                conn = (HttpURLConnection) new URL(targetUrl).openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(timeoutMs);
                conn.setReadTimeout(timeoutMs);
                statusCode = conn.getResponseCode();
            }

            if (statusCode >= 200 && statusCode < 400) {
                System.out.println("REACHABLE (HTTP " + statusCode + ")");
            } else {
                System.out.println("UNREACHABLE / ERROR (HTTP " + statusCode + ")");
            }
            conn.disconnect();
        } catch (SocketTimeoutException e) {
            // Triggered when TCP/TLS handshake or HTTP read exceeds timeoutMs
            System.out.println("TIMED OUT (Exceeded " + timeoutMs + " ms)");
        } catch (Exception e) {
            System.out.println("FAILED (" + e.getClass().getSimpleName() + ": " + e.getMessage() + ")");
        }
    }

    public static void main(String[] args) throws Exception {
        String baseUrlString = "https://kanchiuniv.ac.in";
        URL baseUrl = new URL(baseUrlString);
        System.out.println("Fetching homepage from: " + baseUrlString + " ...");
        String htmlBody = fetchHtml(baseUrlString, 5000);

        // Regex pattern to extract href values from HTML <a> tags
        Pattern linkPattern = Pattern.compile("<a\\s+[^>]*href=[\"']([^\"'#]+)[\"']", Pattern.CASE_INSENSITIVE);
        Matcher matcher = linkPattern.matcher(htmlBody);

        // Preserve order and avoid duplicate navigation URLs
        Set<String> navLinks = new LinkedHashSet<>();
        while (matcher.find() && navLinks.size() < 5) {
            String rawHref = matcher.group(1).trim();
            if (rawHref.startsWith("mailto:") || rawHref.startsWith("tel:") || rawHref.startsWith("javascript:")) {
                continue;
            }
            try {
                // Resolve relative paths (e.g., "/about") against baseUrl using JDK 8 URL constructor
                URL resolvedUrl = new URL(baseUrl, rawHref);
                String fullUrl = resolvedUrl.toString();
                // Keep links belonging to kanchiuniv.ac.in and exclude the root homepage itself
                if (fullUrl.contains("kanchiuniv.ac.in") && !fullUrl.equals(baseUrlString) && !fullUrl.equals(baseUrlString + "/")) {
                    navLinks.add(fullUrl);
                }
            } catch (MalformedURLException ignored) {
                // Skip invalid URLs
            }
        }

        // Verify reachability of the 5 extracted navigation links
        System.out.println("\n=== Verifying Top " + navLinks.size() + " Navigation Links on kanchiuniv.ac.in ===");
        int count = 1;
        for (String link : navLinks) {
            System.out.print(count++ + ". " + link + " --> ");
            checkUrlStatus(link, 4000); // Probe each link with a 4000 ms timeout
        }
    }
}