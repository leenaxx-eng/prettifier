import java.time.*;
import java.time.format.*;
import java.util.regex.*;

public class DateTimeFormatterUtil {

    public static String formatDatesAndTimes(String text) {
        // D(ISO8601)
        Pattern datePattern = Pattern.compile("D\\(([^)]+)\\)");
        Matcher m = datePattern.matcher(text);
        StringBuffer sb = new StringBuffer();
        while (m.find()) {
            String val = m.group(1);
            try {
                OffsetDateTime dt = OffsetDateTime.parse(val);
                String formatted = dt.format(DateTimeFormatter.ofPattern("dd MMM yyyy"));
                m.appendReplacement(sb, formatted);
            } catch (DateTimeParseException e) {
                m.appendReplacement(sb, m.group(0));
            }
        }
        m.appendTail(sb);
        text = sb.toString();

        // T12(ISO8601)
        Pattern t12Pattern = Pattern.compile("T12\\(([^)]+)\\)");
        m = t12Pattern.matcher(text);
        sb = new StringBuffer();
        while (m.find()) {
            String val = m.group(1);
            try {
                OffsetDateTime dt = OffsetDateTime.parse(val);
                String offset = dt.getOffset().toString();
                if (offset.equals("Z")) offset = "+00:00";
                String formatted = dt.format(DateTimeFormatter.ofPattern("hh:mma")) + " (" + offset + ")";
                m.appendReplacement(sb, formatted);
            } catch (DateTimeParseException e) {
                m.appendReplacement(sb, m.group(0));
            }
        }
        m.appendTail(sb);
        text = sb.toString();

        // T24(ISO8601)
        Pattern t24Pattern = Pattern.compile("T24\\(([^)]+)\\)");
        m = t24Pattern.matcher(text);
        sb = new StringBuffer();
        while (m.find()) {
            String val = m.group(1);
            try {
                OffsetDateTime dt = OffsetDateTime.parse(val);
                String offset = dt.getOffset().toString();
                if (offset.equals("Z")) offset = "+00:00";
                String formatted = dt.format(DateTimeFormatter.ofPattern("HH:mm")) + " (" + offset + ")";
                m.appendReplacement(sb, formatted);
            } catch (DateTimeParseException e) {
                m.appendReplacement(sb, m.group(0));
            }
        }
        m.appendTail(sb);
        text = sb.toString();

        return text;
    }
}
