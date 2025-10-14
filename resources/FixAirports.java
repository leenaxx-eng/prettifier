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
      
        String originalFile = "airport-lookup.csv";
        String fixedFile = "broken-airport-names.csv";
        String outputFile = "airport-lookup-fixed.csv";

        
        Map<String, String[]> fixedData = new HashMap<>();
        try (BufferedReader br = new BufferedReader(new FileReader(fixedFile))) {
            String line;
            String header = br.readLine(); 
            while ((line = br.readLine()) != null) {
               
                String[] parts = line.split(",", -1);
                if (parts.length > 3) { 
                    String iata = parts[3]; 
                    fixedData.put(iata, parts);
                }
            }
        }

       
        try (BufferedReader br = new BufferedReader(new FileReader(originalFile));
             BufferedWriter bw = new BufferedWriter(new FileWriter(outputFile))) {

            
            String header = br.readLine();
            bw.write(header);
            bw.newLine();

            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",", -1);
                if (parts.length > 3) {
                    String iata = parts[3];

                    if (fixedData.containsKey(iata)) {
                       
                        parts = fixedData.get(iata);
                    }
                }

             
                bw.write(String.join(",", parts));
                bw.newLine();
            }
        }

        System.out.println("Parandamine lõpetatud! Salvestatud: " + outputFile);
    }
}
