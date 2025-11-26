package academy;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class NginxLogParser {

    // private static final Logger log = LogManager.getLogger(NginxLogParser.class);
    private static final Pattern LOG_PATTERN = Pattern.compile("(?<ip>\\S+) - - \\[(?<time>[^\\]]+)\\] "
            + "\"(?<method>\\S+) (?<resource>\\S+) (?<protocol>\\S+)\" " + "(?<status>\\d{3}) (?<size>\\d+|-)");
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("d/MMM/yyyy:HH:mm:ss Z", Locale.ENGLISH);

    public Optional<LogEntry> parse(String line) {
        line = line.replace("\uFEFF", "").trim();
        if (line.contains("01/May/2015")) {
            System.out.println("PARSING 2015-05-01 LINE: " + line);
            System.out.println("LINE LENGTH: " + line.length());
            System.out.println("FIRST 10 CHARS: '" + line.substring(0, Math.min(10, line.length())) + "'");
        }
        Matcher matcher = LOG_PATTERN.matcher(line);
        if (!matcher.find()) {
            // log.warn("Пропущена неверная строка: " + line);
            return Optional.empty();
        }
        try {
            String ip = matcher.group("ip");
            String timeStr = matcher.group("time");
            OffsetDateTime time = OffsetDateTime.parse(timeStr, TIME_FORMAT).withOffsetSameInstant(ZoneOffset.UTC);
            String method = matcher.group("method");
            String resource = matcher.group("resource");
            String protocol = matcher.group("protocol");
            int status = Integer.parseInt(matcher.group("status"));
            String sizeStr = matcher.group("size");
            long bytes = "-".equals(sizeStr) ? 0L : Long.parseLong(sizeStr);
            return Optional.of(new LogEntry(ip, time, method, resource, protocol, status, bytes));
        } catch (Exception e) {
            // log.warn("Ошибка парсинга строки: " + line, e);
            return Optional.empty();
        }
    }
}
