import java.io.*;
import java.util.Map;

public class Prettifier {

    // ANSI värvid
    public static final String RESET = "\u001b[0m";
    public static final String RED = "\u001b[31m";
    public static final String GREEN = "\u001b[32m";
    public static final String BLUE = "\u001b[34m";
    public static final String CYAN = "\u001b[36m";
    public static final String BOLD = "\u001b[1m";

    public static void main(String[] args) {

        // Kui kasutaja küsib abi
        if (args.length == 1 && args[0].equals("-h")) {
            printUsage();
            return;
        }

        // Kontrolli argumendi arvu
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

        // Laadi airport andmed
        Map<String, Airport> airportMap;
        try {
            airportMap = AirportUtils.loadAirportLookup(airportFile);
        } catch (Exception e) {
            System.out.println(RED + "Airport lookup malformed" + RESET);
            return;
        }

        // Loe ja puhasta sisendfail
        StringBuilder inputText = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader(inputFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                for (int i = 0; i < parts.length; i++) {
                    parts[i] = parts[i].trim().replaceAll("\\s+", " ");
                }
                String cleanedLine = String.join(",", parts);
                inputText.append(cleanedLine).append("\n");
            }
        } catch (IOException e) {
            System.out.println(RED + "Error reading input file" + RESET);
            return;
        }

        // Teksti töötlemine
        String processedText = inputText.toString();

        // 1️⃣ Konverteeri kõik vertikaalsed whitespace märgid (\r, \f, \v, \n) uueks realõpuks
        processedText = replaceSpecialSymbolsWithNewlines(processedText);

        // 2️⃣ Asenda lennujaamad ja kuupäevad
        processedText = AirportUtils.replaceAirportCodes(processedText, airportMap);
        processedText = DateTimeUtils.replaceDatesAndTimes(processedText);

        // 3️⃣ Puhasta tühjad read ja space/tab
        processedText = cleanWhitespace(processedText);
        processedText = fixCommas(processedText);

        // Kirjuta faili (ANSI koodid eemaldatud)
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(outputPath))) {
            bw.write(stripAnsi(processedText));
        } catch (IOException e) {
            System.out.println(RED + "Error writing output file" + RESET);
        }

        // Trüki konsooli
        System.out.println(processedText);
    }

    private static void printUsage() {
        System.out.println(CYAN + "itinerary usage:" + RESET);
        System.out.println("java Prettifier ./input.txt ./output.txt ./airport-lookup.csv");
    }

    // =========================
    // Tekstiga seotud utiliitmeetodid
    // =========================

    private static String replaceSpecialSymbolsWithNewlines(String inputLine) {
        inputLine = inputLine.replaceAll("\\r", "\n");
        inputLine = inputLine.replaceAll("\\f", "\n");
        inputLine = inputLine.replaceAll("\\v", "\n");
        inputLine = inputLine.replaceAll("\\n", "\n");
        return inputLine;
    }

    private static String cleanWhitespace(String text) {
        if (text == null || text.isEmpty()) return "";

        // 1️⃣ Asenda control characters uueks realõpuks
        text = text.replaceAll("[\\r\\f\\v]", "\n");
        text = text.replaceAll("\\\\r|\\\\f|\\\\v|\\\\n", "\n");

        // 2️⃣ Piira järjestikuseid tühje ridu max kahele
      text = text.replaceAll("\\n{3,}", "\n\n");

        // 3️⃣ Eemalda tühikud ja tabid ridade lõpus
        String[] lines = text.split("\n");
        StringBuilder sb = new StringBuilder();
        for (String line : lines) {
            sb.append(line.replaceAll("[ \\t]+$", "")).append("\n");
        }

        // 4️⃣ Eemalda lõpus kõik tühjad read
        return sb.toString().replaceAll("(\\n\\s*)+$", "");
    }

    private static String fixCommas(String text) {
        if (text == null) return "";
        return text.replaceAll(",(\\S)", ", $1");
    }

    private static String stripAnsi(String text) {
        if (text == null) return "";
        return text.replaceAll("\u001b\\[[;\\d]*m", "");
    }
}
