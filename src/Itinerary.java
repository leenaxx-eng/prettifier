import java.io.File;
import java.io.IOException;

public class Itinerary {
    public static void main(String[] args) {
        if (args.length == 1 && args[0].equals("-h")) {
            System.out.println("itinerary usage:");
            System.out.println("$ java Itinerary ./input.txt ./output.txt ./airportlookup.csv");
            return;
        }

        if (args.length != 3) {
            System.out.println("itinerary usage:");
            System.out.println("$ java Itinerary ./input.txt ./output.txt ./airportlookup.csv");
            return;
        }

        String inputPath = args[0];
        String outputPath = args[1];
        String airportCsvPath = args[2];

        File inputFile = new File(inputPath);
        if (!inputFile.exists()) {
            System.out.println("Input not found");
            return;
        }
public class DateTimeFormatterUtil {
    
}

        File airportFile = new File(airportCsvPath);
        if (!airportFile.exists()) {
            System.out.println("Airport lookup not found");
            return;
        }

        try {
            AirportLookup lookup = new AirportLookup(airportCsvPath);
            String content = FileUtil.readFile(inputPath);
            String processed = ItineraryProcessor.process(content, lookup);
            FileUtil.writeFile(outputPath, processed);
        } catch (AirportLookup.MalformedAirportDataException e) {
            System.out.println("Airport lookup malformed");
        } catch (IOException e) {
            System.out.println("Error reading or writing file");
        }
    }
}
