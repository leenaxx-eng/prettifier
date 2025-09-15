import java.io.*;
import java.time.*;
import java.time.format.*;
import java.util.*;
import java.util.regex.*;

class Airport {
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

public class Prettifier {

    public static void main(String[] args) {
        if (args.length == 1 && args[0].equals("-h")) {
            printUsage();
            return;
        }

        if (args.length != 3) {
            printUsage();
            return;
        }

        String inputPath = args[0];
        String outputPath = args[1];
        String airportLookupPath = args[2];

        File inputFile = new File(inputPath);
        if (!inputFile.exists()) {
            System.out.println("Input not found");
            return;
        }

        File airportFile = new File(airportLookupPath);
        if (!airportFile.exists()) {
            System.out.println("Airport lookup not found");
            return;
        }

        Map<String, Airport> airportMap;
        try {
            airportMap = loadAirportLookup(airportFile);
        } catch (Exception e) {
            System.out.println("Airport lookup malformed");
            return;
        }

        StringBuilder inputText = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader(inputFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                inputText.append(line).append("\n");
            }
        } catch (IOException e) {
            System.out.println("Error reading input file");
            return;
        }

        String processedText = inputText.toString();
        processedText = replaceAirportCodes(processedText, airportMap);
        processedText = replaceDatesAndTimes(processedText);
        processedText = cleanWhitespace(processedText);

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(outputPath))) {
            bw.write(processedText);
        } catch (IOException e) {
            System.out.println("Error writing output file");
        }
    }

    private static void printUsage() {
        System.out.println("itinerary usage:");
        System.out.println("java Prettifier ./input.txt ./output.txt ./airport-lookup.csv");
    }

    private static Map<String, Airport> loadAirportLookup(File airportFile) throws Exception {
        Map<String, Airport> map = new HashMap<>();

        try (BufferedReader br = new BufferedReader(new FileReader(airportFile))) {
            String header = br.readLine();
            if (header == null) throw new Exception("No header");

            String[] columns = header.split(",");
            int nameIndex = -1, cityIndex = -1, iataIndex = -1, icaoIndex = -1;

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

            String line;
            int rowNum = 1;
            while ((line = br.readLine()) != null) {
                rowNum++;
                String[] parts = line.split(",");
                if (parts.length < columns.length ||
                    parts[nameIndex].isEmpty() ||
                    parts[cityIndex].isEmpty() ||
                    parts[iataIndex].isEmpty() ||
                    parts[icaoIndex].isEmpty()) {
                    throw new Exception("Malformed row at line " + rowNum);
                }
                Airport airport = new Airport(parts[nameIndex], parts[cityIndex], parts[iataIndex], parts[icaoIndex]);
                map.put(airport.iata, airport);
                map.put(airport.icao, airport);
            }
        }

        return map;
    }

    private static String replaceAirportCodes(String text, Map<String, Airport> airportMap) {
        // *#IATA → linn
        text = replacePattern(text, "\\*#([A-Z]{3})", airportMap, true);
        // *##ICAO → linn
        text = replacePattern(text, "\\*##([A-Z]{4})", airportMap, true);
        // #IATA → lennujaama nimi
        text = replacePattern(text, "#([A-Z]{3})", airportMap, false);
        // ##ICAO → lennujaama nimi
        text = replacePattern(text, "##([A-Z]{4})", airportMap, false);
        return text;
    }

    private static String replacePattern(String text, String regex, Map<String, Airport> map, boolean city) {
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(text);
        StringBuffer sb = new StringBuffer();
        while (matcher.find()) {
            String code = matcher.group(1);
            Airport a = map.get(code);
            String replacement = (a != null) ? (city ? a.city : a.name) : matcher.group(0);
            matcher.appendReplacement(sb, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    private static String replaceDatesAndTimes(String text) {
        // D(...)
        text = replaceDatePattern(text, "D\\(([^)]+)\\)", "dd MMM yyyy");

        // T12(...)
        text = replaceDatePattern(text, "T12\\(([^)]+)\\)", "hh:mma (XXX)");

        // T24(...)
        text = replaceDatePattern(text, "T24\\(([^)]+)\\)", "HH:mm (XXX)");

        return text;
    }

    private static String replaceDatePattern(String text, String regex, String pattern) {
        Pattern p = Pattern.compile(regex);
        Matcher m = p.matcher(text);
        StringBuffer sb = new StringBuffer();
        while (m.find()) {
            String dateStr = m.group(1);
            String replacement = m.group(0);
            try {
                ZonedDateTime zdt = ZonedDateTime.parse(dateStr);
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern, Locale.ENGLISH);
                replacement = zdt.format(formatter);
            } catch (Exception e) {
                // jäta muutmata
            }
            m.appendReplacement(sb, Matcher.quoteReplacement(replacement));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    private static String cleanWhitespace(String text) {
        text = text.replaceAll("\\v", "\n")
           .replace("\f", "\n")
           .replace("\r", "\n");

        text = text.replaceAll("(?m)\\n{3,}", "\n\n");
        return text;
    }
}
