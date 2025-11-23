package academy.acceptance;

import static org.junit.jupiter.api.Assertions.fail;
import static org.junit.jupiter.api.Assertions.*;

import academy.LogEntry;
import academy.Statistic;
import academy.StatisticsCollector;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;

public class StatsCalculationTest {
    private StatisticsCollector collector;
    @BeforeEach
    void setUp() {
        collector = new StatisticsCollector();
    }
    @Test
    @DisplayName("Расчет статистики на основании локального log-файла")
    void happyPathTest() {
        LogEntry log1 = new LogEntry(
            "192.168.1.1",
            createOffsetDateTime(2024, 1, 15, 10, 30),
            "GET",
            "/index.html",
            "HTTP/1.1",
            200,
            1500L
        );

        LogEntry log2 = new LogEntry(
            "192.168.1.2",
            createOffsetDateTime(2024, 1, 15, 11, 0),
            "POST",
            "/api/data",
            "HTTP/1.1",
            201,
            800L
        );

        LogEntry log3 = new LogEntry(
            "192.168.1.3",
            createOffsetDateTime(2024, 1, 16, 12, 0),
            "GET",
            "/index.html",
            "HTTP/2",
            404,
            200L
        );
        collector.getStat(log1, "file1.log");
        collector.getStat(log2, "file1.log");
        collector.getStat(log3, "file2.log");
        Statistic statistic = collector.buildStatistic();
        assertNotNull(statistic);
        assertEquals(List.of("file1.log", "file2.log"), statistic.files());
        assertEquals(3L, statistic.totalRequestCount());
        assertEquals(833.33, statistic.responseSizeInBytes().average(), 0.01);
        assertEquals(1500.0, statistic.responseSizeInBytes().max());
        assertEquals(1500.0, statistic.responseSizeInBytes().p95());
        assertEquals(2, statistic.resources().get("/index.html"));
        assertEquals(1, statistic.resources().get("/api/data"));
        assertEquals(1, statistic.responseCodes().get(200));
        assertEquals(1, statistic.responseCodes().get(201));
        assertEquals(1, statistic.responseCodes().get(404));
        assertEquals(List.of("HTTP/1.1", "HTTP/2"), statistic.protocols());
        assertNotNull(statistic.from());
        assertNotNull(statistic.to());
    }
    private OffsetDateTime createOffsetDateTime(int year, int month, int day, int hour, int minute) {
        LocalDateTime localDateTime = LocalDateTime.of(year, month, day, hour, minute, 0);
        return localDateTime.atOffset(ZoneOffset.UTC);
    }
}
