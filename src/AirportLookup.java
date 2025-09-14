import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class AirportLookup {

    public Map<String, String> iataMap = new HashMap<>();
    public Map<String, String> icaoMap = new HashMap<>();

    // Erind vigase CSV korral
    public static class MalformedAirportDataException extends Exception {}

    public AirportLookup(String csvPath) throws IOException, MalformedAirportDataException {
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(csvPath), StandardCharsets.UTF_8))) {

            String header = br.readLine();
            if (header == null) throw new MalformedAirportDataException();

            String line;
            while ((line = br.readLine()) != null) {
                // Eemalda võimalikud UTF-8 BOM märgid rida alguses
                line = line.replace("\uFEFF", "");

                // Jagame veergudeks, säilitades tühjad lahtrid
                String[] cols = line.split(",", -1);
                if (cols.length < 6) throw new MalformedAirportDataException();

                // Kontrollime, et ühtegi lahtrit ei oleks tühi
                boolean hasEmpty = false;
                for (String c : cols) {
                    if (c.trim().isEmpty()) hasEmpty = true;
                }
                if (hasEmpty) throw new MalformedAirportDataException();

                String name = cols[0].trim();
                String municipality = cols[2].trim();
                String icao = cols[3].trim();
                String iata = cols[4].trim();

                if (!iata.isEmpty()) iataMap.put(iata, name + " (" + municipality + ")");
                if (!icao.isEmpty()) icaoMap.put(icao, name + " (" + municipality + ")");
            }
        }
    }

    public String lookupIATA(String code) {
        return iataMap.getOrDefault(code, code);
    }

    public String lookupICAO(String code) {
        return icaoMap.getOrDefault(code, code);
    }

    public String lookupCityIATA(String code) {
        String val = iataMap.get(code);
        if (val == null) return code;
        return val.split("\\(")[1].replace(")", ""); // ainult linn
    }

    public String lookupCityICAO(String code) {
        String val = icaoMap.get(code);
        if (val == null) return code;
        return val.split("\\(")[1].replace(")", "");
    }
}