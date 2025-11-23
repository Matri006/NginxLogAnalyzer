package academy.acceptance;

import static org.junit.jupiter.api.Assertions.*;

import academy.AdocFormatter;
import academy.Formatter;
import academy.JsonFormatter;
import academy.MDFormatter;
import academy.RequestPerDate;
import academy.ResponseSizeStats;
import academy.Statistic;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class StatsReportTest {
    private Statistic testStatistic;

    @BeforeEach
    void setUp() {
        testStatistic = new Statistic(
                List.of("access.log", "api.log"),
                100L,
                new ResponseSizeStats(1024.0, 2048.0, 1950.0),
                Map.of(
                        "/index.html", 50L,
                        "/api/data", 30L,
                        "/about", 20L),
                Map.of(
                        200, 80L,
                        404, 15L,
                        500, 5L),
                List.of(
                        new RequestPerDate("2024-01-15", "MONDAY", 40L, 40.0),
                        new RequestPerDate("2024-01-16", "TUESDAY", 35L, 35.0),
                        new RequestPerDate("2024-01-17", "WEDNESDAY", 25L, 25.0)),
                List.of("HTTP/1.1", "HTTP/2"),
                LocalDate.of(2024, 1, 15),
                LocalDate.of(2024, 1, 17));
    }

    @Test
    @DisplayName("Сохранение статистики в формате JSON")
    void jsonTest() {
        Formatter formatter = new JsonFormatter();
        String result = formatter.format(testStatistic);
        assertNotNull(result);
        assertFalse(result.trim().isEmpty());
        assertTrue(result.contains("\"files\""), "Должен содержать поле files");
        assertTrue(result.contains("\"totalRequestsCount\""), "Должен содержать поле totalRequestsCount");
        assertTrue(result.contains("\"responseSizeInBytes\""), "Должен содержать поле responseSizeInBytes");
        assertTrue(result.contains("\"resources\""), "Должен содержать поле resources");
        assertTrue(result.contains("\"responseCodes\""), "Должен содержать поле responseCodes");
        assertTrue(result.contains("access.log"), "Должен содержать access.log");
        assertTrue(result.contains("api.log"), "Должен содержать api.log");
        assertTrue(result.contains("100"), "Должен содержать 100 запросов");
    }

    @Test
    @DisplayName("Сохранение статистики в формате MARKDOWN")
    void markdownTest() {
        Formatter formatter = new MDFormatter();
        String result = formatter.format(testStatistic);
        assertNotNull(result);
        assertFalse(result.trim().isEmpty());
        assertTrue(result.contains("#### Общая информация"), "Должен содержать заголовок общей информации");
        assertTrue(result.contains("#### Запрашиваемые ресурсы"), "Должен содержать заголовок ресурсов");
        assertTrue(result.contains("#### Коды ответа"), "Должен содержать заголовок кодов ответа");
        assertTrue(result.contains("|        Метрика        |     Значение |"), "Должен содержать заголовок таблицы");
        assertTrue(
                result.contains("|:---------------------:|-------------:|"), "Должен содержать выравнивание таблицы");
        assertTrue(result.contains("access.log") || result.contains("api.log"), "Должен содержать имена файлов");
        assertTrue(result.contains("100") || result.contains("1_00"), "Должен содержать количество запросов");
    }

    @Test
    @DisplayName("Сохранение статистики в формате ADOC")
    void adocTest() {
        Formatter formatter = new AdocFormatter();
        String result = formatter.format(testStatistic);
        assertNotNull(result);
        assertFalse(result.trim().isEmpty());
        assertTrue(result.contains("==== Общая информация"), "Должен содержать заголовок общей информации");
        assertTrue(result.contains("==== Запрашиваемые ресурсы"), "Должен содержать заголовок ресурсов");
        assertTrue(result.contains("==== Коды ответа"), "Должен содержать заголовок кодов ответа");
        assertTrue(result.contains("|==="), "Должен содержать таблицы AsciiDoc");
        assertTrue(result.contains("access.log") || result.contains("api.log"), "Должен содержать имена файлов");
        assertTrue(result.contains("100") || result.contains("1_00"), "Должен содержать количество запросов");
    }
}
