import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.regex.*;

public class DateTimeUtils {

    // Replaces all dates and times in the text with customer-friendly formats and colors
    public static String replaceDatesAndTimes(String text) {

        // Replace full dates (D(...)) with "dd MMM yyyy" format (green)
        text = replaceDatePattern(text, "D\\(([^)]+)\\)", "dd MMM yyyy", Colors.GREEN);

        // Replace 12-hour times (T12(...)) with "hh:mma" format and offset (blue)
        text = replaceDatePattern(text, "T12\\(([^)]+)\\)", "hh:mma XXX", Colors.BLUE);

        // Replace 24-hour times (T24(...)) with "HH:mm" format and offset (blue)
        text = replaceDatePattern(text, "T24\\(([^)]+)\\)", "HH:mm XXX", Colors.BLUE);
        
        return text;
    }

    // Helper method to replace a specific date/time pattern
    private static String replaceDatePattern(String text, String regex, String pattern, String color) {
        Pattern p = Pattern.compile(regex);
        Matcher m = p.matcher(text);
        StringBuffer sb = new StringBuffer();

        while (m.find()) {
            String dateStr = m.group(1); // Extract the ISO date/time inside parentheses
            String replacement = m.group(0); // Default replacement is the original text

           
            try {
                ZonedDateTime zdt = ZonedDateTime.parse(dateStr); // Parse ISO date/time
                String formatted;

               
                // Format full date (D(...))
                if (pattern.equals("dd MMM yyyy")) {
                    formatted = color + zdt.format(DateTimeFormatter.ofPattern(pattern, Locale.ENGLISH)) + Colors.RESET;
                } 
               
                // Format 12-hour time (T12(...))
                else if (pattern.startsWith("hh")) {
                    String timePart = color + zdt.format(DateTimeFormatter.ofPattern("hh:mma", Locale.ENGLISH)) + Colors.RESET;
                    String offset = zdt.getOffset().getId();
                    if (offset.equals("Z")) offset = "+00:00"; // Handle Zulu time
                    formatted = timePart + " " + Colors.CYAN + "(" + offset + ")" + Colors.RESET;
                } 
                // Format 24-hour time (T24(...))
                else {
                  
                    String timePart = color + zdt.format(DateTimeFormatter.ofPattern("HH:mm", Locale.ENGLISH)) + Colors.RESET;
                    String offset = zdt.getOffset().getId();
                    if (offset.equals("Z")) offset = "+00:00"; // Handle Zulu time
                    formatted = timePart + " " + Colors.CYAN + "(" + offset + ")" + Colors.RESET;
                }

                replacement = formatted; // Use the formatted string as replacement
            } catch (Exception e) {
                // Ignore parse errors and leave original text
            }

            // Replace the matched pattern in the output string
            m.appendReplacement(sb, Matcher.quoteReplacement(replacement));
        }

        // Append any remaining text after the last match
        m.appendTail(sb);
        return sb.toString();
    }
}