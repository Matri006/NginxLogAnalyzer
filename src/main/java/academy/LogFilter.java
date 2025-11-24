package academy;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

public class LogFilter {
    private final LocalDateTime from;
    private final LocalDateTime to;

    LogFilter(LocalDateTime from, LocalDateTime to) {
        this.from = from;
        this.to = to;
    }

    public boolean check(LogEntry entry) {
        if (from != null && entry.time().toInstant().isBefore(from.toInstant(ZoneOffset.UTC))) return false;
        if (to != null && entry.time().toInstant().isAfter(to.toInstant(ZoneOffset.UTC))) return false;
        return true;
    }
}
