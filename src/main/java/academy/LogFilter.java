package academy;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;

public class LogFilter {
    private final OffsetDateTime fromUtc;
    private final OffsetDateTime toUtc;

    public LogFilter(LocalDateTime from, LocalDateTime to) {
        ZoneId localZone = ZoneId.systemDefault();

        this.fromUtc =
                from == null ? null : from.atZone(localZone).toOffsetDateTime().withOffsetSameInstant(ZoneOffset.UTC);

        this.toUtc = to == null ? null : to.atZone(localZone).toOffsetDateTime().withOffsetSameInstant(ZoneOffset.UTC);
    }

    public boolean check(LogEntry entry) {

        OffsetDateTime logTimeUtc = entry.time().withOffsetSameInstant(ZoneOffset.UTC);

        if (fromUtc != null && logTimeUtc.isBefore(fromUtc)) return false;
        if (toUtc != null && logTimeUtc.isAfter(toUtc)) return false;

        return true;
    }
}
