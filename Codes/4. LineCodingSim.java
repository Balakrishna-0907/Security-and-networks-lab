// LineCodingSim.java
import java.util.Scanner; // Import Scanner to capture binary bit stream input from keyboard

public class LineCodingSim {
    public static void main(String[] args) {
        // Initialize Scanner to read user input from the Linux terminal
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter binary bit stream (e.g., 1011001): ");
        // Read the input line and remove leading or trailing spaces
        String bits = sc.nextLine().trim();

        // StringBuilders to store the simulated voltage level sequences for both schemes
        StringBuilder nrzL = new StringBuilder();
        StringBuilder manchester = new StringBuilder();

        // Process each binary digit in the input stream sequentially
        for (char bit : bits.toCharArray()) {
            if (bit == '1') {
                // NRZ-L represents binary '1' with a constant high voltage (+V) for the full bit duration
                nrzL.append("[+V] ");
                // IEEE 802.3 Manchester represents binary '1' with a mid-bit low-to-high transition (-V to +V)
                manchester.append("[-V->+V] ");
            } else if (bit == '0') {
                // NRZ-L represents binary '0' with a constant low voltage (-V) for the full bit duration
                nrzL.append("[-V] ");
                // IEEE 802.3 Manchester represents binary '0' with a mid-bit high-to-low transition (+V to -V)
                manchester.append("[+V->-V] ");
            } else {
                // Reject non-binary characters to ensure valid physical-layer simulation
                System.err.println("Invalid character detected: '" + bit + "'. Enter only 0s and 1s.");
                sc.close();
                return;
            }
        }

        // Display the original binary data alongside the encoded voltage transitions
        System.out.println("\n=== Digital Line Coding Output ===");
        System.out.println("Input Bits : " + bits);
        System.out.println("NRZ-L      : " + nrzL);
        System.out.println("Manchester : " + manchester);
        // Close the Scanner resource
        sc.close();
    }
}
