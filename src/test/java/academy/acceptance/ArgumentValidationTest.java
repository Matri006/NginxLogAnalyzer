package academy.acceptance;

import static org.junit.jupiter.api.Assertions.assertTrue;

import academy.Application;
import java.io.IOException;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import picocli.CommandLine;

public class ArgumentValidationTest {

    @Test
    @DisplayName("На вход передан несуществующий локальный файл")
    void test1() {
        int exitCode = new CommandLine(new Application())
                .execute(
                        "-p",
                        "scripts/data/input/nonexistent.txt",
                        "-f",
                        "json",
                        "-o",
                        "scripts/data/output/out.json",
                        "--from=2025-01-01T00:00:00",
                        "--to=2025-01-01T23:59:59");
        assertTrue(exitCode != 0, "Expected non-zero exit code for invalid input");
    }

    @Test
    @DisplayName("На вход передан несуществующий удаленный файл")
    void test2() {
        int exitCode = new CommandLine(new Application())
                .execute(
                        "-p",
                        "https://example.com/nonexistent.log",
                        "-f",
                        "json",
                        "-o",
                        "scripts/data/output/out.json",
                        "--from=2025-01-01T00:00:00",
                        "--to=2025-01-01T23:59:59");
        assertTrue(exitCode != 0, "Expected non-zero exit code for invalid input");
    }

    @ParameterizedTest
    @ValueSource(strings = ".docx")
    @DisplayName("На вход передан файл в неподдерживаемом формате")
    void test3(String extension) {
        String file = "scripts/data/input/logs/file" + extension;
        int exitCode = new CommandLine(new Application())
                .execute(
                        "-p",
                        file,
                        "-f",
                        "json",
                        "-o",
                        "scripts/data/output/out.json",
                        "--from=2025-01-01T00:00:00",
                        "--to=2025-01-01T23:59:59");
        assertTrue(exitCode != 0, "Expected non-zero exit code for unsupported format");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"2025.01.01 10:30", "today"})
    @DisplayName("На вход переданы невалидные параметры --from / --to - {0}")
    void test4(String from) {
        int exitCode = new CommandLine(new Application())
                .execute(
                        "-p",
                        "scripts/data/input/logs1.txt",
                        "-f",
                        "json",
                        "-o",
                        "scripts/data/output/out.json",
                        "--from=" + from,
                        "--to=2025-01-01T23:59:59");
        assertTrue(exitCode != 0, "Expected non-zero exit code for unsupported format");
    }

    @ParameterizedTest
    @ValueSource(strings = "txt")
    @DisplayName("Результаты запрошены в неподдерживаемом формате {0}")
    void test5(String format) {
        int exitCode = new CommandLine(new Application())
                .execute(
                        "-p",
                        "scripts/data/input/logs1.txt",
                        "-f",
                        format,
                        "-o",
                        "scripts/data/output/out.json",
                        "--from=2025-01-01T00:00:00",
                        "--to=2025-01-01T23:59:59");
        assertTrue(exitCode != 0, "Expected non-zero exit code for unsupported format");
    }

    @ParameterizedTest
    @MethodSource("test6ArgumentsSource")
    @DisplayName("По пути в аргументе --output указан файл с некоректным расширением")
    void test6(String format, String output) {
        int exitCode = new CommandLine(new Application())
                .execute(
                        "-p",
                        "scripts/data/input/logs1.txt",
                        "-f",
                        format,
                        "-o",
                        output,
                        "--from=2025-01-01T00:00:00",
                        "--to=2025-01-01T23:59:59");
        assertTrue(exitCode != 0, "Expected non-zero exit code for unsupported format");
    }

    @Test
    @DisplayName("По пути в аргументе --output уже существует файл")
    void test7() throws IOException {
        int exitCode = new CommandLine(new Application())
                .execute(
                        "-p",
                        "scripts/data/input/logs1.txt",
                        "-f",
                        "json",
                        "-o",
                        "scripts/data/output/existing.json",
                        "--from=2025-01-01T00:00:00",
                        "--to=2025-01-01T23:59:59");
        assertTrue(exitCode != 0, "Expected non-zero exit code for unsupported format");
    }

    @ParameterizedTest
    @ValueSource(strings = {"--path", "--output", "--format", "-p", "-o", "-f"})
    @DisplayName("На вход не передан обязательный параметр \"{0}\"")
    void test8(String argument) {
        int exitCode = new CommandLine(new Application())
                .execute(
                        "-p", "scripts/data/input/logs1.txt",
                        "-f", "json",
                        "-o", "scripts/data/output/out.json");
        assertTrue(exitCode != 0, "Expected non-zero exit code for unsupported format");
    }

    @ParameterizedTest
    @ValueSource(strings = {"--input", "--filter"})
    @DisplayName("На вход передан неподдерживаемый параметр \"{0}\"")
    void test9(String argument) {
        int exitCode = new CommandLine(new Application())
                .execute(
                        "-p",
                        "scripts/data/input/logs1.txt",
                        "-f",
                        "json",
                        "-o",
                        "scripts/data/output/out.json",
                        argument,
                        "value");
        assertTrue(exitCode != 0, "Expected non-zero exit code for unsupported format");
    }

    @Test
    @DisplayName("Значение параметра --from больше, чем значение параметра --to")
    void test10() {
        int exitCode = new CommandLine(new Application())
                .execute(
                        "-p",
                        "scripts/data/input/logs1.txt",
                        "-f",
                        "json",
                        "-o",
                        "scripts/data/output/out.json",
                        "--from=2025-01-02T00:00:00",
                        "--to=2025-01-01T23:59:59");
        assertTrue(exitCode != 0, "Expected non-zero exit code for unsupported format");
    }

    private static Stream<Arguments> test6ArgumentsSource() {
        return Stream.of(
                Arguments.of("markdown", "./results.txt"),
                Arguments.of("json", "./results.md"),
                Arguments.of("adoc", "./results.ad1"));
    }
}
