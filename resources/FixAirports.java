import java.io.*;
import java.util.*;

/**
 * FixAirports parandab originaalse airport-lookup.csv faili, asendades
 * vigased nimed ja andmed failist broken-airport-names.csv.
 *
 * Originaalfail: airport-lookup.csv
 * Parandatud fail: broken-airport-names.csv
 * Tulemusfail: airport-lookup-fixed.csv
 */
public class FixAirports {

    public static void main(String[] args) throws IOException {
        // Failide nimed
        String originalFile = "airport-lookup.csv";
        String fixedFile = "broken-airport-names.csv";
        String outputFile = "airport-lookup-fixed.csv";

        // Loe parandatud andmed Map-i (võtmena IATA kood)
        Map<String, String[]> fixedData = new HashMap<>();
        try (BufferedReader br = new BufferedReader(new FileReader(fixedFile))) {
            String line;
            String header = br.readLine(); // eeldame, et esimene rida on päis
            while ((line = br.readLine()) != null) {
                // Split kasutab -1, et tühjad lahtrid säiliksid
                String[] parts = line.split(",", -1);
                if (parts.length > 3) { // Kontrollime, et veerud olemas
                    String iata = parts[3]; // IATA kood 4. veerg
                    fixedData.put(iata, parts);
                }
            }
        }

        // Loe originaalfail ja kirjuta parandatud ridadega uus fail
        try (BufferedReader br = new BufferedReader(new FileReader(originalFile));
             BufferedWriter bw = new BufferedWriter(new FileWriter(outputFile))) {

            // Loe päis ja kirjuta kohe uude faili
            String header = br.readLine();
            bw.write(header);
            bw.newLine();

            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",", -1);
                if (parts.length > 3) {
                    String iata = parts[3];

                    if (fixedData.containsKey(iata)) {
                        // Asenda kogu rida parandatud reaga
                        parts = fixedData.get(iata);
                    }
                }

                // Kirjuta rida faili
                bw.write(String.join(",", parts));
                bw.newLine();
            }
        }

        System.out.println("Parandamine lõpetatud! Salvestatud: " + outputFile);
    }
}
