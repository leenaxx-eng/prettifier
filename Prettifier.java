import java.io.*;
import java.util.Map;

public class Prettifier {

    public static void main(String[] args) {

        // ✈ Aesthetic startup message and loading effect
        System.out.print(Colors.CYAN + "✈ Prettifier started..." + Colors.RESET);
        simulateLoading("Processing itinerary");

        // If user provides -h, print usage instructions
        if (args.length == 1 && args[0].equals("-h")) {
            printUsage();
            return;
        }

        // Check that exactly 3 arguments are provided
        if (args.length != 3) {
            printUsage();
            return;
        }

        String inputPath = args[0];
        String outputPath = args[1];
        String airportLookupPath = args[2];

        // Check file existence
        File inputFile = new File(inputPath);
        if (!inputFile.exists()) {
            System.out.println(Colors.RED + "Input file not found" + Colors.RESET);
            return;
        }

        File airportFile = new File(airportLookupPath);
        if (!airportFile.exists()) {
            System.out.println(Colors.RED + "Airport lookup file not found" + Colors.RESET);
            return;
        }

        // Load airport data
        Map<String, Airport> airportMap;
        try {
            airportMap = AirportUtils.loadAirportLookup(airportFile);
        } catch (Exception e) {
            System.out.println(Colors.RED + "Airport lookup malformed" + Colors.RESET);
            return;
        }

        // Read input file
        StringBuilder inputText = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader(inputFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                for (int i = 0; i < parts.length; i++) {
                    parts[i] = parts[i].trim().replaceAll("\\s+", " ");
                }
                inputText.append(String.join(",", parts)).append("\n");
            }
        } catch (IOException e) {
            System.out.println(Colors.RED + "Error reading input file" + Colors.RESET);
            return;
        }

        // Process text
        String processedText = normalizeWhitespace(inputText.toString());
        processedText = AirportUtils.replaceAirportCodes(processedText, airportMap);
        processedText = DateTimeUtils.replaceDatesAndTimes(processedText);
        processedText = fixCommas(processedText);

        // Write output file
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(outputPath))) {
            bw.write(stripAnsi(processedText));
        } catch (IOException e) {
            System.out.println(Colors.RED + "Error writing output file" + Colors.RESET);
            return;
        }

        // Print processed text to console
        System.out.println(processedText);

        // Final message
        System.out.println(Colors.GREEN + "🎉 Done! Output written to " + Colors.BOLD + outputPath + Colors.RESET);
    }

    // Print usage instructions
    private static void printUsage() {
        System.out.println(Colors.CYAN + "itinerary usage:" + Colors.RESET);
        System.out.println("java Prettifier ./input.txt ./output.txt ./airport-lookup.csv");
    }

    // Normalize whitespace
    private static String normalizeWhitespace(String text) {
        if (text == null || text.isEmpty()) return "";
        text = text.replaceAll("[\\r\\f\\v]", "\n");
        text = text.replaceAll("\\\\r|\\\\f|\\\\v|\\\\n", "\n");
        text = text.replaceAll("\\n{3,}", "\n\n");
        StringBuilder sb = new StringBuilder();
        for (String line : text.split("\n")) {
            sb.append(line.replaceAll("[ \\t]+$", "")).append("\n");
        }
        return sb.toString().replaceAll("(\\n\\s*)+$", "");
    }

    // Add a space after commas if missing
    private static String fixCommas(String text) {
        if (text == null) return "";
        return text.replaceAll(",(\\S)", ", $1");
    }

    // Remove ANSI color codes for file output
    private static String stripAnsi(String text) {
        if (text == null) return "";
        return text.replaceAll("\u001b\\[[;\\d]*m", "");
    }

    // 🔄 Simple loading effect
    private static void simulateLoading(String message) {
        String[] frames = {"|", "/", "-", "\\"};
        System.out.print("\n" + Colors.YELLOW + message + " " + Colors.RESET);
        for (int i = 0; i < 8; i++) { // 8 frames ≈ 2 seconds
            System.out.print("\r" + Colors.YELLOW + message + " " + frames[i % frames.length] + Colors.RESET);
            try {
                Thread.sleep(250); // 0.25 sec per frame
            } catch (InterruptedException ignored) {}
        }
        System.out.print("\r" + Colors.GREEN + message + " done! ✅" + Colors.RESET + "\n");
    }
}
