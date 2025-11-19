package academy;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;

public record LogEntry(
    String ip,
    OffsetDateTime time,
    String method,
    String resource,
    String protocol,
    int status,
    long bytes

) {
}
