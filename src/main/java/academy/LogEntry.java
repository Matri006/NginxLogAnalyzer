package academy;

import java.time.LocalDateTime;

public record LogEntry(
    String ip,
    LocalDateTime time,
    String method,
    String resource,
    String protocol,
    int status,
    long bytes

) {
}
