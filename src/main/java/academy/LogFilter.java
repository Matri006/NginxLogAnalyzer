package academy;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class LogFilter {
    private final LocalDate from;
    private final LocalDate to;

    public LogFilter(LocalDateTime fromLocal, LocalDateTime toLocal) {
        this.from = fromLocal != null ? fromLocal.toLocalDate() : null;
        this.to = toLocal != null ? toLocal.toLocalDate() : null;
    }

    public boolean check(LogEntry entry) {
        LocalDate entryDate = entry.time().toLocalDate();

        if (from != null && entryDate.isBefore(from)) return false;
        if (to != null && entryDate.isAfter(to)) return false;
        return true;
    }
}
