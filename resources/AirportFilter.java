import java.io.*;
import java.nio.file.*;

public class AirportFilter {
    public static void main(String[] args) {
        String inputFile = "airport-lookup.csv";
        String outputFile = "airport-lookup-errors.csv";

        // mustrid vigaste sümbolite jaoks
        String badChars = "�?";

        try (BufferedReader reader = Files.newBufferedReader(Paths.get(inputFile));
             PrintWriter writer = new PrintWriter(Files.newBufferedWriter(Paths.get(outputFile)))) {

            String header = reader.readLine();
            if (header != null) {
                writer.println(header); // kirjutame päise uude faili
            }

            String line;
            while ((line = reader.readLine()) != null) {
                // jagame CSV rea veergudeks (lihtsustatud, eeldab et jutumärke pole sees)
                String[] parts = line.split(",", -1);

                if (parts.length >= 3) { 
                    String name = parts[0];
                    String municipality = parts[2];

                    if (containsBadChars(name, badChars) || containsBadChars(municipality, badChars)) {
                        writer.println(line);
                    }
                }
            }

            System.out.println("Valmis. Vigased read kirjutati faili: " + outputFile);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static boolean containsBadChars(String text, String badChars) {
        for (char c : badChars.toCharArray()) {
            if (text.indexOf(c) >= 0) {
                return true;
            }
        }
        return false;
    }
}
