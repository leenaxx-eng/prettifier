import java.io.*;
import java.util.*;
import java.util.regex.*;

public class AirportUtils {

    public static Map<String, Airport> loadAirportLookup(File airportFile) throws Exception {
        Map<String, Airport> map = new HashMap<>();
        BufferedReader br = new BufferedReader(new FileReader(airportFile));

        try {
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

            int rowNum = 1;
            String line;
            while ((line = br.readLine()) != null) {
                rowNum++;
                String[] parts = line.split(",");

                if (parts.length < columns.length || parts[nameIndex].isEmpty() || parts[cityIndex].isEmpty()
                        || parts[iataIndex].isEmpty() || parts[icaoIndex].isEmpty()) {
                    throw new Exception("Malformed row at line " + rowNum);
                }

                Airport airport = new Airport(parts[nameIndex], parts[cityIndex], parts[iataIndex], parts[icaoIndex]);
                map.put(airport.iata, airport);
                map.put(airport.icao, airport);
            }
        } finally {
            br.close();
        }
        return map;
    }

    public static String replaceAirportCodes(String text, Map<String, Airport> airportMap) {
        text = replacePattern(text, "\\*##([A-Z0-9]+)", airportMap, true);
        text = replacePattern(text, "\\*#([A-Z0-9]+)", airportMap, true);
        text = replacePattern(text, "##([A-Z0-9]+)", airportMap, false);
        text = replacePattern(text, "#([A-Z0-9]+)", airportMap, false);
        return text;
    }

    private static String replacePattern(String text, String regex, Map<String, Airport> map, boolean city) {
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(text);
        StringBuffer sb = new StringBuffer();

        while (matcher.find()) {
            String code = matcher.group(1);
            Airport a = map.get(code);

            String replacement = (a != null)
                    ? Colors.BOLD + Colors.GREEN + (city ? a.city : a.name) + Colors.RESET
                    : Colors.RED + matcher.group(0) + Colors.RESET;

            matcher.appendReplacement(sb, Matcher.quoteReplacement(replacement));
        }

        matcher.appendTail(sb);
        return sb.toString();
    }
}
