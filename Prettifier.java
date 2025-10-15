import java.io.*;
import java.util.Map;

public class Prettifier {

    public static void main(String[] args) {

       
        // If the user passes "-h", print usage instructions and exit
        if (args.length == 1 && args[0].equals("-h")) {
            printUsage();
            return;
        }

        // Require exactly 3 arguments: input file, output file, airport lookup file
        if (args.length != 3) {
            printUsage();
            return;
        }

        String inputPath = args[0];
        String outputPath = args[1];
        String airportLookupPath = args[2];

        
        // File existence checks
       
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

    
        // Load airport lookup data
        
        Map<String, Airport> airportMap;
        try {
            airportMap = AirportUtils.loadAirportLookup(airportFile);
        } catch (Exception e) {
            System.out.println(Colors.RED + "Airport lookup malformed" + Colors.RESET);
            return;
        }

        
        //  Read and clean input file
       
        StringBuilder inputText = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader(inputFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                // Split line by commas
                String[] parts = line.split(",");
                for (int i = 0; i < parts.length; i++) {
                    // Trim whitespace at start/end and collapse multiple spaces to single space
                    parts[i] = parts[i].trim().replaceAll("\\s+", " ");
                }
                // Recombine parts and append newline
                inputText.append(String.join(",", parts)).append("\n");
            }
        } catch (IOException e) {
            System.out.println(Colors.RED + "Error reading input file" + Colors.RESET);
            return;
        }

      
        //  Process text
     
        // Normalize whitespace (control characters, trailing spaces, etc.)
        String processedText = normalizeWhitespace(inputText.toString());
        // Replace airport codes with full names using the loaded airport map
        processedText = AirportUtils.replaceAirportCodes(processedText, airportMap);
        // Replace any date/time placeholders with formatted values
        processedText = DateTimeUtils.replaceDatesAndTimes(processedText);
        // Fix missing spaces after commas
        processedText = fixCommas(processedText);

        
        //  Write output to file
       
        // Strip ANSI colors for file output
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(outputPath))) {
            bw.write(stripAnsi(processedText));
        } catch (IOException e) {
            System.out.println(Colors.RED + "Error writing output file" + Colors.RESET);
        }

        //  Print processed text to console
       
        System.out.println(processedText);
    }

    // Print program usage instructions
    private static void printUsage() {
        System.out.println(Colors.CYAN + "itinerary usage:" + Colors.RESET);
        System.out.println("java Prettifier ./input.txt ./output.txt ./airport-lookup.csv");
    }



    /**
     * normalizeWhitespace:
     * - Converts control characters (\r, \f, \v, \n) to a single newline
     * - Limits consecutive empty lines to a maximum of 2
     * - Removes trailing spaces and tabs from each line
     * - Removes trailing empty lines at the end of the text
     */
    private static String normalizeWhitespace(String text) {
        if (text == null || text.isEmpty()) return "";

        // Replace control characters with newline
        text = text.replaceAll("[\\r\\f\\v]", "\n");
        text = text.replaceAll("\\\\r|\\\\f|\\\\v|\\\\n", "\n");

        // Limit consecutive newlines to a maximum of 2
        text = text.replaceAll("\\n{3,}", "\n\n");

        // Remove trailing spaces/tabs from each line
        StringBuilder sb = new StringBuilder();
        for (String line : text.split("\n")) {
            sb.append(line.replaceAll("[ \\t]+$", "")).append("\n");
        }

        // Remove any empty lines at the end
        return sb.toString().replaceAll("(\\n\\s*)+$", "");
    }

    /**
     * fixCommas:
     * - Ensures that there is a space after every comma if missing
     */
    private static String fixCommas(String text) {
        if (text == null) return "";
        return text.replaceAll(",(\\S)", ", $1");
    }

    /**
     * stripAnsi:
     * - Removes ANSI color codes from a string
     * - Useful for writing to files without color escape codes
     */
    private static String stripAnsi(String text) {
        if (text == null) return "";
        return text.replaceAll("\u001b\\[[;\\d]*m", "");
    }
}
