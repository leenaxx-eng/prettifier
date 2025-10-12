import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Prettifier {

    // ANSI color codes for console output
    public static final String RESET = "\u001b[0m";
    public static final String RED = "\u001b[31m";
    public static final String GREEN = "\u001b[32m";
    public static final String BLUE = "\u001b[34m";
    public static final String CYAN = "\u001b[36m";
    public static final String BOLD = "\u001b[1m";

    // Inner class to hold airport information
    private static class Airport {
        String name;
        String city;
        String iata;
        String icao;

        public Airport(String name, String city, String iata, String icao) {
            this.name = name;
            this.city = city;
            this.iata = iata;
            this.icao = icao;
        }
    }

    public static void main(String[] args) {

        // If user asks for help
        if (args.length == 1 && args[0].equals("-h")) {
            printUsage();
            return;
        }

        // Check correct argument count
        if (args.length != 3) {
            printUsage();
            return;
        }

        String inputPath = args[0];
        String outputPath = args[1];
        String airportLookupPath = args[2];

        File inputFile = new File(inputPath);
        if (!inputFile.exists()) {
            System.out.println(RED + "Input not found" + RESET);
            return;
        }

        File airportFile = new File(airportLookupPath);
        if (!airportFile.exists()) {
            System.out.println(RED + "Airport lookup not found" + RESET);
            return;
        }

        // Load airport data into a map
        Map<String, Airport> airportMap;
        try {
            airportMap = loadAirportLookup(airportFile);
        } catch (Exception e) {
            System.out.println(RED + "Airport lookup malformed" + RESET);
            return;
        }

        // Read and clean input file
        StringBuilder inputText = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader(inputFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                for (int i = 0; i < parts.length; i++) {
                    // Trim extra spaces and normalize whitespace
                    parts[i] = parts[i].trim().replaceAll("\\s+", " ");
                }
                String cleanedLine = String.join(",", parts);
                inputText.append(cleanedLine).append("\n");
            }
        } catch (IOException e) {
            System.out.println(RED + "Error reading input file" + RESET);
            return;
        }

        // Process text transformations
        String processedText = inputText.toString();
        processedText = replaceAirportCodes(processedText, airportMap);
        processedText = replaceDatesAndTimes(processedText);
        processedText = cleanWhitespace(processedText);
        processedText = fixCommas(processedText); // fix spacing after commas

        // Write processed text to output file (without ANSI colors)
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(outputPath))) {
            bw.write(stripAnsi(processedText));
        } catch (IOException e) {
            System.out.println(RED + "Error writing output file" + RESET);
        }

        // Print formatted text to console
        System.out.println(processedText);
    }

    // Display usage instructions
    private static void printUsage() {
        System.out.println(CYAN + "itinerary usage:" + RESET);
        System.out.println("java Prettifier ./input.txt ./output.txt ./airport-lookup.csv");
    }

    // Load airport data from CSV file into a map
    private static Map<String, Airport> loadAirportLookup(File airportFile) throws Exception {
        Map<String, Airport> map = new HashMap<>();
        BufferedReader br = new BufferedReader(new FileReader(airportFile));

        try {
            String header = br.readLine();
            if (header == null) throw new Exception("No header");

            String[] columns = header.split(",");
            int nameIndex = -1, cityIndex = -1, iataIndex = -1, icaoIndex = -1;

            // Identify column indexes
            for (int i = 0; i < columns.length; i++) {
                switch (columns[i].trim()) {
                    case "name" -> nameIndex = i;
                    case "municipality" -> cityIndex = i;
                    case "iata_code" -> iataIndex = i;
                    case "icao_code" -> icaoIndex = i;
                }
            }

            if (nameIndex == -1 || cityIndex == -1 || iataIndex == -1 || icaoIndex == -1) {
                throw new Exception("Malformed header");
            }

            // Read each airport row
            int rowNum = 1;
            String line;
            while ((line = br.readLine()) != null) {
                rowNum++;
                String[] parts = line.split(",");

                // Validate data
                if (parts.length < columns.length || parts[nameIndex].isEmpty() || parts[cityIndex].isEmpty()
                        || parts[iataIndex].isEmpty() || parts[icaoIndex].isEmpty()) {
                    throw new Exception("Malformed row at line " + rowNum);
                }

                // Create airport object and store by both IATA and ICAO
                Airport airport = new Airport(parts[nameIndex], parts[cityIndex], parts[iataIndex], parts[icaoIndex]);
                map.put(airport.iata, airport);
                map.put(airport.icao, airport);
            }

        } finally {
            br.close();
        }
        return map;
    }

    // Replace airport codes in text using the lookup map
    private static String replaceAirportCodes(String text, Map<String, Airport> airportMap) {
        text = replacePattern(text, "\\*##([A-Z0-9]+)", airportMap, true);
        text = replacePattern(text, "\\*#([A-Z0-9]+)", airportMap, true);
        text = replacePattern(text, "##([A-Z0-9]+)", airportMap, false);
        text = replacePattern(text, "#([A-Z0-9]+)", airportMap, false);
        return text;
    }

    // Helper for replacing codes with airport info
    private static String replacePattern(String text, String regex, Map<String, Airport> map, boolean city) {
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(text);
        StringBuffer sb = new StringBuffer();

        while (matcher.find()) {
            String code = matcher.group(1);
            Airport a = map.get(code);

            // Replace with formatted airport name/city if found, otherwise mark in red
            String replacement = (a != null)
                    ? BOLD + GREEN + (city ? a.city : a.name) + RESET
                    : RED + matcher.group(0) + RESET;

            matcher.appendReplacement(sb, Matcher.quoteReplacement(replacement));
        }

        matcher.appendTail(sb);
        return sb.toString();
    }

    // Replace date/time patterns with formatted, colored output
    private static String replaceDatesAndTimes(String text) {
        text = replaceDatePattern(text, "D\\(([^)]+)\\)", "dd MMM yyyy", GREEN);
        text = replaceDatePattern(text, "T12\\(([^)]+)\\)", "hh:mma XXX", BLUE);
        text = replaceDatePattern(text, "T24\\(([^)]+)\\)", "HH:mm XXX", BLUE);
        return text;
    }

    // Helper for formatting and coloring date/time
    private static String replaceDatePattern(String text, String regex, String pattern, String color) {
        Pattern p = Pattern.compile(regex);
        Matcher m = p.matcher(text);
        StringBuffer sb = new StringBuffer();

        while (m.find()) {
            String dateStr = m.group(1);
            String replacement = m.group(0);

            try {
                ZonedDateTime zdt = ZonedDateTime.parse(dateStr);
                String formatted;

                if (pattern.equals("dd MMM yyyy")) {
                    formatted = color + zdt.format(DateTimeFormatter.ofPattern(pattern, Locale.ENGLISH)) + RESET;
                } else if (pattern.startsWith("hh")) {
                    String timePart = color + zdt.format(DateTimeFormatter.ofPattern("hh:mma", Locale.ENGLISH)) + RESET;
                    String offset = zdt.getOffset().getId();
                    if (offset.equals("Z")) offset = "+00:00";
                    formatted = timePart + " " + CYAN + "(" + offset + ")" + RESET;
                } else {
                    String timePart = color + zdt.format(DateTimeFormatter.ofPattern("HH:mm", Locale.ENGLISH)) + RESET;
                    String offset = zdt.getOffset().getId();
                    if (offset.equals("Z")) offset = "+00:00";
                    formatted = timePart + " " + CYAN + "(" + offset + ")" + RESET;
                }

                replacement = formatted;
            } catch (Exception e) {
                // Ignore parse errors
            }

            m.appendReplacement(sb, Matcher.quoteReplacement(replacement));
        }

        m.appendTail(sb);
        return sb.toString();
    }

    // Cleans up line breaks and excessive whitespace
    private static String cleanWhitespace(String text) {
        text = text.replaceAll("[\\v\\f\\r]", "\n");
        text = text.replaceAll("\\\\v", "\n")
                   .replaceAll("\\\\f", "\n")
                   .replaceAll("\\\\r", "\n");
        text = text.replaceAll("(?m)\\n{3,}", "\n\n");
        text = text.replaceAll("\\n+$", "\n");
        return text;
    }

    // Remove ANSI color codes from text
    private static String stripAnsi(String input) {
        return input.replaceAll("\u001b\\[[;\\d]*m", "");
    }

    // Add space after commas if missing
    private static String fixCommas(String text) {
        return text.replaceAll(",(\\S)", ", $1");
    }
}
