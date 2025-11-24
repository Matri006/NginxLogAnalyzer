package academy;

import java.time.LocalDateTime;

public class LogFilter {
    private final LocalDateTime from;
    private final LocalDateTime to;

    LogFilter(LocalDateTime from, LocalDateTime to) {
        this.from = from;
        this.to = to;
    }

    public boolean check(LogEntry entry) {
        LocalDateTime time = entry.time().toLocalDateTime();
        if (from != null && time.isBefore(from)) return false;
        if (to != null && time.isAfter(to)) return false;
        return true;
    }
}
