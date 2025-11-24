package academy;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;

public class LogFilter {
    private final OffsetDateTime from;
    private final OffsetDateTime to;

    public LogFilter(LocalDateTime fromLocal, LocalDateTime toLocal) {
        ZoneId zone = ZoneId.systemDefault();
        this.from = fromLocal == null
                ? null
                : fromLocal.atZone(zone).toOffsetDateTime().withOffsetSameInstant(ZoneOffset.UTC);
        this.to =
                toLocal == null ? null : toLocal.atZone(zone).toOffsetDateTime().withOffsetSameInstant(ZoneOffset.UTC);
    }

    public boolean check(LogEntry entry) {
        if (from != null && entry.time().isBefore(from)) return false;
        if (to != null && entry.time().isAfter(to)) return false;
        return true;
    }
}
