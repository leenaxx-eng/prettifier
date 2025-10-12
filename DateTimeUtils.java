import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.regex.*;

public class DateTimeUtils {

    public static String replaceDatesAndTimes(String text) {
        text = replaceDatePattern(text, "D\\(([^)]+)\\)", "dd MMM yyyy", Colors.GREEN);
        text = replaceDatePattern(text, "T12\\(([^)]+)\\)", "hh:mma XXX", Colors.BLUE);
        text = replaceDatePattern(text, "T24\\(([^)]+)\\)", "HH:mm XXX", Colors.BLUE);
        return text;
    }

    private static String replaceDatePattern(String text, String regex, String pattern, String color) {
        Pattern p = Pattern.compile(regex);
        Matcher m = p.matcher(text);
        StringBuffer sb = new StringBuffer();

        while (m.find()) {
            String dateStr = m.group(1);
            String replacement = m.group(0);

            try {
                ZonedDateTime zdt = ZonedDateTime.parse(dateStr);
                String formatted;

                if (pattern.equals("dd MMM yyyy")) {
                    formatted = color + zdt.format(DateTimeFormatter.ofPattern(pattern, Locale.ENGLISH)) + Colors.RESET;
                } else if (pattern.startsWith("hh")) {
                    String timePart = color + zdt.format(DateTimeFormatter.ofPattern("hh:mma", Locale.ENGLISH)) + Colors.RESET;
                    String offset = zdt.getOffset().getId();
                    if (offset.equals("Z")) offset = "+00:00";
                    formatted = timePart + " " + Colors.CYAN + "(" + offset + ")" + Colors.RESET;
                } else {
                    String timePart = color + zdt.format(DateTimeFormatter.ofPattern("HH:mm", Locale.ENGLISH)) + Colors.RESET;
                    String offset = zdt.getOffset().getId();
                    if (offset.equals("Z")) offset = "+00:00";
                    formatted = timePart + " " + Colors.CYAN + "(" + offset + ")" + Colors.RESET;
                }

                replacement = formatted;
            } catch (Exception e) {
                // Ignore parse errors
            }

            m.appendReplacement(sb, Matcher.quoteReplacement(replacement));
        }

        m.appendTail(sb);
        return sb.toString();
    }
}
