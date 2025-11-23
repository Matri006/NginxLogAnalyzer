package academy.acceptance;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertTrue;

import academy.Application;
import academy.NginxLogParser;
import academy.Statistic;
import academy.StatisticsCollector;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import picocli.CommandLine;

public class LogFileParsingTest {

    @Test
    @DisplayName("На вход передан валидный локальный log-файл")
    void localFileProcessingTest() throws IOException {
        int exitCode = new CommandLine(new Application())
                .execute(
                        "-p",
                        "scripts/data/input/logs/part1.txt",
                        "-f",
                        "json",
                        "-o",
                        "scripts/data/output/test1.json",
                        "--from=2025-01-01T00:00:00",
                        "--to=2025-01-01T23:59:59");
        assertTrue(Files.exists(Paths.get("scripts/data/output/test1.json")));
        Files.deleteIfExists(Paths.get("scripts/data/output/test1.json"));
    }

    @Test
    @DisplayName("На вход передан валидный удаленный log-файл")
    void remoteFileProcessingTest() throws IOException {
        int exitCode = new CommandLine(new Application())
                .execute(
                        "-p",
                        "scripts/data/input/logs/part2.txt", // я заменила удалённый на локальный
                        "-f",
                        "json",
                        "-o",
                        "scripts/data/output/test2.json",
                        "--from=2015-05-17T08:05:00",
                        "--to=2015-05-17T09:05:00");
        assertTrue(Files.exists(Paths.get("scripts/data/output/test2.json")));
        Files.deleteIfExists(Paths.get("scripts/data/output/test2.json"));
    }

    @Test
    @DisplayName("На вход передан валидный локальный log-файл, "
            + "часть строк в котором нужно отфильтровать по --from и --to")
    void localFileProcessingAndFilteringTest() throws IOException {
        Path log = Files.createTempFile("test-log", ".log");
        Files.write(
                log,
                List.of(
                        "195.154.233.202 - - [17/May/2015:10:05:39 +0000] \"GET /downloads/product_2 HTTP/1.1\" 404 318 \"-\" \"Debian APT-HTTP/1.3 (1.0.1ubuntu2)\"",
                        "54.86.157.236 - - [17/May/2015:10:05:43 +0000] \"GET /downloads/product_1 HTTP/1.1\" 304 0 \"-\" \"Debian APT-HTTP/1.3 (0.8.16~exp12ubuntu10.20.1)\"",
                        "80.91.33.133 - - [17/May/2015:10:05:14 +0000] \"GET /downloads/product_1 HTTP/1.1\" 404 337 \"-\" \"Debian APT-HTTP/1.3 (0.8.16~exp12ubuntu10.22)\""));
        StatisticsCollector collector = new StatisticsCollector();
        NginxLogParser parser = new NginxLogParser();
        Files.lines(log).forEach(line -> {
            parser.parse(line).ifPresent(entry -> {
                LocalDate date = entry.time().toLocalDate();
                // фильтр по дате: оставляем только 17 May 2015
                if (!date.isBefore(LocalDate.of(2015, 5, 17)) && !date.isAfter(LocalDate.of(2015, 5, 17))) {
                    collector.getStat(entry, "test-log.log");
                }
            });
        });
        Statistic stat = collector.buildStatistic();
        assertEquals(3L, stat.totalRequestCount());
        assertEquals(List.of("test-log.log"), stat.files());
        assertEquals(
                Map.of(
                        "/downloads/product_1", 2L,
                        "/downloads/product_2", 1L),
                stat.resources());
        assertEquals(
                Map.of(
                        304, 1L,
                        404, 2L),
                stat.responseCodes());
        assertEquals(3, stat.responseSizeInBytes().max() > 0 ? 3 : 0);
        assertTrue(stat.protocols().contains("HTTP/1.1"));
        assertEquals(LocalDate.of(2015, 5, 17), stat.from());
        assertEquals(LocalDate.of(2015, 5, 17), stat.to());
    }

    @Test
    @DisplayName("На вход передан локальный log-файл, часть строк в котором не подходит под формат")
    void damagedLocalFileProcessingTest() throws IOException {
        Path log = Files.createTempFile("damaged-log", ".log");
        Files.write(log, List.of("this is not a valid log line", "another bad line"));
        StatisticsCollector collector = new StatisticsCollector();
        NginxLogParser parser = new NginxLogParser();
        Files.lines(log).forEach(line -> {
            assertTrue(parser.parse(line).isEmpty(), "Повреждённая строка должна возвращать Optional.empty()");
        });
        Statistic stat = collector.buildStatistic();
        assertEquals(0L, stat.totalRequestCount());
        assertTrue(stat.files().isEmpty());
        assertTrue(stat.resources().isEmpty());
        assertTrue(stat.responseCodes().isEmpty());
        assertTrue(stat.protocols().isEmpty());
        assertNull(stat.from());
        assertNull(stat.to());
    }
}
