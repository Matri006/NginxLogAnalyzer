package academy;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class NginxLogParser {

    //private static final Logger log = LogManager.getLogger(NginxLogParser.class);
    private static final Pattern LOG_PATTERN = Pattern.compile(
        "(?<ip>\\S+) - - \\[(?<time>[^\\]]+)\\] " +
            "\"(?<method>\\S+) (?<resource>\\S+) (?<protocol>\\S+)\" " +
            "(?<status>\\d{3}) (?<size>\\d+|-)"
    );
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("dd/MMM/yyyy:HH:mm:ss Z", Locale.ENGLISH);
    public Optional<LogEntry> parse(String line){
        line = line.replace("\uFEFF", "").trim();
        Matcher matcher = LOG_PATTERN.matcher(line);
        if(!matcher.find()){
            //log.warn("Пропущена неверная строка: " + line);
            return Optional.empty();
        }
        try{
            String ip = matcher.group("ip");
            String timeStr = matcher.group("time");
            OffsetDateTime time = OffsetDateTime.parse(timeStr, TIME_FORMAT);
            String method = matcher.group("method");
            String resource = matcher.group("resource");
            String protocol = matcher.group("protocol");
            int status = Integer.parseInt(matcher.group("status"));
            String sizeStr = matcher.group("size");
            long bytes = "-".equals(sizeStr) ? 0L : Long.parseLong(sizeStr);
            return Optional.of(new LogEntry(ip, time, method, resource, protocol, status, bytes));
        } catch (Exception e){
            //log.warn("Ошибка парсинга строки: " + line, e);
            return Optional.empty();
        }
    }


}
