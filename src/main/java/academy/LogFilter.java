package academy;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.chrono.ChronoLocalDate;

public class LogFilter {
    private final LocalDate from;
    private final LocalDate to;

    LogFilter(LocalDateTime from, LocalDateTime to){
        this.from = from == null ? null : from.toLocalDate();
        this.to   = to   == null ? null : to.toLocalDate();
    }

    public boolean check(LogEntry entry){
        LocalDate date = entry.time().toLocalDate();
        if(from != null && date.isBefore(from)) return false;
        if(to != null && date.isAfter(to)) return false;
        return true;
    }
}
