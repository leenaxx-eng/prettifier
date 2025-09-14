import java.util.regex.*;

public class ItineraryProcessor {

    public static String process(String text, AirportLookup lookup) {
        // Normalize vertical whitespace
        text = text.replaceAll("[\\v\\f\\r]+", "\n");

        // Trim multiple blank lines to max 1
        text = text.replaceAll("(?m)\\n{3,}", "\n\n");

        // Replace IATA/ICAO codes with names
        Pattern iataPattern = Pattern.compile("\\*?#([A-Z]{3})");
        Pattern icaoPattern = Pattern.compile("\\*?##([A-Z]{4})");

        Matcher m = iataPattern.matcher(text);
        StringBuffer sb = new StringBuffer();
        while (m.find()) {
            String code = m.group(1);
            if (m.group(0).startsWith("*")) {
                m.appendReplacement(sb, lookup.lookupCityIATA(code));
            } else {
                m.appendReplacement(sb, lookup.lookupIATA(code));
            }
        }
        m.appendTail(sb);
        text = sb.toString();

        m = icaoPattern.matcher(text);
        sb = new StringBuffer();
        while (m.find()) {
            String code = m.group(1);
            if (m.group(0).startsWith("*")) {
                m.appendReplacement(sb, lookup.lookupCityICAO(code));
            } else {
                m.appendReplacement(sb, lookup.lookupICAO(code));
            }
        }
        m.appendTail(sb);
        text = sb.toString();

        // Replace dates and times
        text = DateTimeFormatterUtil.formatDatesAndTimes(text);

        return text;
    }
}
