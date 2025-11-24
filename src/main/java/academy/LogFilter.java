package academy;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

public class LogFilter {
    private final OffsetDateTime from;
    private final OffsetDateTime to;

    public LogFilter(java.time.LocalDateTime from, java.time.LocalDateTime to) {
        this.from = from == null ? null : from.atOffset(ZoneOffset.UTC);
        this.to = to == null ? null : to.atOffset(ZoneOffset.UTC);
    }

    public boolean check(LogEntry entry) {
        OffsetDateTime time = entry.time().withOffsetSameInstant(ZoneOffset.UTC);
        if (from != null && time.isBefore(from)) return false;
        if (to != null && time.isAfter(to)) return false;
        return true;
    }
}
