package academy;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;

public class LogFilter {
    private final OffsetDateTime from;
    private final OffsetDateTime to;

    LogFilter(LocalDateTime from, LocalDateTime to) {
        this.from = from == null ? null : from.atOffset(OffsetDateTime.now().getOffset());
        this.to = to == null ? null : to.atOffset(OffsetDateTime.now().getOffset());
    }

    public boolean check(LogEntry entry) {
        OffsetDateTime time = entry.time();
        if (from != null && time.isBefore(from)) return false;
        if (to != null && time.isAfter(to)) return false;
        return true;
    }
}
