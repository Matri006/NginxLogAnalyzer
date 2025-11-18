package academy;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class NginxLogParser {

    private static final Logger log = LogManager.getLogger(NginxLogParser.class);
    private static final Pattern LOG_PATTERN = Pattern.compile(
        "^(?<ip>\\S+) - (?<user>\\S+) \\[(?<time>[^]]+)\\] " +
            "\"(?<request>[A-Z]+\\s+[^\\s]+\\s+[^\\s]+)\" " +
            "(?<status>\\d{3}) (?<bytes>\\d+|-) " +
            "\"(?<referer>[^\"]*)\" \"(?<agent>[^\"]*)\"$"
    );
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("dd/MMM/yyyy:HH:mm:ss Z");

    public Optional<LogEntry> parse(String line){
        Matcher matcher = LOG_PATTERN.matcher(line);

        if(!matcher.matches()){
            log.warn("Пропущена неверная строка: " + line);
            return Optional.empty();
        }
        try{
            String ip = matcher.group("ip");
            LocalDateTime time = LocalDateTime.parse(matcher.group("time"), TIME_FORMAT);
            String request = matcher.group("request");
            int status = Integer.parseInt(matcher.group("status"));
            String bytesS = matcher.group("bytes");
            long bytes = bytesS.equals("-") ? 0 : Long.parseLong(bytesS);
            String[] parts = request.split(" ");
            String method = parts[0];
            String resource = parts[1];
            String protocol = parts[2];
            return Optional.of(new LogEntry(ip, time, method, resource, protocol, status, bytes));
        } catch (Exception e){
            log.warn("Ошибка парсинга строки: " + line, e);
            return Optional.empty();
        }
    }


}
