package academy;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;

public class LogFilter {
    private final OffsetDateTime from;
    private final OffsetDateTime to;

    public LogFilter(LocalDateTime fromLocal, LocalDateTime toLocal) {
        ZoneId zone = ZoneId.systemDefault();
        this.from = fromLocal == null ? null : fromLocal.atZone(zone).toOffsetDateTime();
        this.to = toLocal == null ? null : toLocal.atZone(zone).toOffsetDateTime();
    }

    public boolean check(LogEntry entry) {
        OffsetDateTime t = entry.time();
        if (from != null && t.isBefore(from)) return false;
        if (to != null && t.isAfter(to)) return false;
        return true;
    }
}
