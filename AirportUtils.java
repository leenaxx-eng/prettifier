import java.io.*;
import java.util.*;
import java.util.regex.*;

public class AirportUtils {

    /**
     * Loads airport data from a CSV file and stores it in a Map
     * so that airports can be quickly found by their IATA or ICAO code.
     *
     * @param airportFile – CSV file containing airport information
     * @return a Map where the keys are airport codes (IATA and ICAO)
     *         and the values are Airport objects
     * @throws Exception – if the file is missing or incorrectly formatted
     */
    public static Map<String, Airport> loadAirportLookup(File airportFile) throws Exception {
        Map<String, Airport> map = new HashMap<>(); // Stores all airports by code
        BufferedReader br = new BufferedReader(new FileReader(airportFile));

        try {
            // Read the first line (the header)
            String header = br.readLine();
            if (header == null) throw new Exception("No header");

            // Split the header into columns and find the positions of required fields
            String[] columns = header.split(",");
            int nameIndex = -1, cityIndex = -1, iataIndex = -1, icaoIndex = -1;

            // Identify which column corresponds to each field
            for (int i = 0; i < columns.length; i++) {
                switch (columns[i].trim()) {
                    case "name" -> nameIndex = i;
                    case "municipality" -> cityIndex = i;
                    case "iata_code" -> iataIndex = i;
                    case "icao_code" -> icaoIndex = i;
                }
            }

            // If any required column is missing, throw an error
            if (nameIndex == -1 || cityIndex == -1 || iataIndex == -1 || icaoIndex == -1) {
                throw new Exception("Malformed header");
            }

            // Read each line (one airport per line)
            int rowNum = 1;
            String line;
            while ((line = br.readLine()) != null) {
                rowNum++;
                String[] parts = line.split(",");

                // Validate that all required fields are present
                if (parts.length < columns.length || parts[nameIndex].isEmpty() || parts[cityIndex].isEmpty()
                        || parts[iataIndex].isEmpty() || parts[icaoIndex].isEmpty()) {
                    throw new Exception("Malformed row at line " + rowNum);
                }

                // Create a new Airport object
                Airport airport = new Airport(
                        parts[nameIndex],  // airport name
                        parts[cityIndex],  // city/municipality
                        parts[iataIndex],  // IATA code
                        parts[icaoIndex]); // ICAO code

                // Add both IATA and ICAO codes as keys to the map
                map.put(airport.iata, airport);
                map.put(airport.icao, airport);
            }
        } finally {
            // Close the file to free system resources
            br.close();
        }
        return map;
    }

    /**
     * Replaces all airport codes found in a text (e.g. #LAX, ##EGLL)
     * with the corresponding airport names or city names.
     *
     * @param text – the input text which may contain airport codes
     * @param airportMap – a Map of airport data for lookups
     * @return the text with codes replaced by airport names (in green)
     */
    public static String replaceAirportCodes(String text, Map<String, Airport> airportMap) {
        // *##XXXX → replace ICAO code with city name
        text = replacePattern(text, "\\*##([A-Z0-9]+)", airportMap, true);

        // *#XXX → replace IATA code with city name
        text = replacePattern(text, "\\*#([A-Z0-9]+)", airportMap, true);

        // ##XXXX → replace ICAO code with airport full name
        text = replacePattern(text, "##([A-Z0-9]+)", airportMap, false);

        // #XXX → replace IATA code with airport full name
        text = replacePattern(text, "#([A-Z0-9]+)", airportMap, false);

        return text;
    }

    /**
     * Searches the text for all airport code patterns (IATA or ICAO)
     * and replaces them with the corresponding airport name or city.
     *
     * @param text – the text where replacements will occur
     * @param regex – the regex pattern to find airport codes (e.g. "#([A-Z0-9]+)")
     * @param map – a Map containing all airport data
     * @param city – true if the replacement should use the city name,
     *               false if it should use the full airport name
     * @return the updated text with codes replaced
     */
    private static String replacePattern(String text, String regex, Map<String, Airport> map, boolean city) {
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(text);
        StringBuffer sb = new StringBuffer();

        while (matcher.find()) {
            // Group 1 = the matched airport code (e.g. "LAX", "EGLL", "TLL")
            String code = matcher.group(1);
            Airport a = map.get(code);

            // If found in the map, replace with name or city (green & bold)
            // If not found, show the code in red to indicate an error
            String replacement = (a != null)
                    ? Colors.BOLD + Colors.GREEN + (city ? a.city : a.name) + Colors.RESET
                    : Colors.RED + matcher.group(0) + Colors.RESET;

            // Safely append the replacement text
            matcher.appendReplacement(sb, Matcher.quoteReplacement(replacement));
        }

        // Append the remaining part of the string
        matcher.appendTail(sb);
        return sb.toString();
    }
}
