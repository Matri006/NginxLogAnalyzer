package academy;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

public class ApplicationTest {
    @TempDir
    Path tempDir;

    private OffsetDateTime createOffsetDateTime(int year, int month, int day, int hour, int minute) {
        LocalDateTime localDateTime = LocalDateTime.of(year, month, day, hour, minute, 0);
        return localDateTime.atOffset(ZoneOffset.UTC);
    }

    @Test
    @DisplayName("Базовая проверка работоспособности программы")
    void happyPathTest() throws IOException {
        int exitCode = new CommandLine(new Application())
                .execute(
                        "-p",
                        "scripts/data/input/logs/part2.txt",
                        "-f",
                        "json",
                        "-o",
                        "scripts/data/output/application_test.json",
                        "--from=2025-01-01T00:00:00",
                        "--to=2025-01-01T23:59:59");
        assertEquals(exitCode, 0);
        assertTrue(Files.exists(Paths.get("scripts/data/output/application_test.json")));
        Files.deleteIfExists(Paths.get("scripts/data/output/application_test.json"));
    }
}
