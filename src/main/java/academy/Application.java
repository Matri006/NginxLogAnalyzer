package academy;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(name = "NGINX log analyzer", version = "1.0", mixinStandardHelpOptions = true)
public class Application implements Runnable {
    @Option(
            names = {"--path", "-p"},
            required = true,
            description = "")
    private static List<String> paths;

    @Option(
            names = {"--format", "-f"},
            required = true,
            description = "")
    private static String format;

    @Option(
            names = {"--output", "-o"},
            required = true,
            description = "")
    private static Path output;

    @Option(
            names = {"--from"},
            required = false,
            description = "")
    private static LocalDateTime from;

    @Option(
            names = {"--to"},
            required = false,
            description = "")
    private static LocalDateTime to;

    private static final FileResolver resolver = new FileResolver();
    private static final NginxLogParser nginxLogParser = new NginxLogParser();
    private static final StatisticsCollector collector = new StatisticsCollector();

    public static void main(String[] args) {
        try {
            int exitCode = new CommandLine(new Application()).execute(args);
            System.exit(exitCode);
        } catch (Exception e) {
            System.err.println("Error " + e.getMessage());
            System.exit(2);
        }
    }

    @Override
    public void run() {
        try {
            Arguments arguments = new Arguments(paths, format, output, from, to);
            ArgumentsValidator.validate(arguments);
            LogFilter filter = new LogFilter(from, to);
            Map<String, List<String>> resolve = null;
            resolve = resolver.resolveMany(paths);
            Map<String, List<LogEntry>> logs = new HashMap<>();
            for (Map.Entry<String, List<String>> entry : resolve.entrySet()) {
                String source = entry.getKey();
                List<LogEntry> sourceLogs = new ArrayList<>();
                for (String line : entry.getValue()) {
                    Optional<LogEntry> parsed = nginxLogParser.parse(line);
                    if (parsed.isPresent()) {
                        LogEntry log = parsed.orElseThrow();
                        if (filter.check(log)) sourceLogs.add(log);
                    }
                }
                logs.put(source, sourceLogs);
            }
            for (Map.Entry<String, List<LogEntry>> entry : logs.entrySet()) {
                for (LogEntry log : entry.getValue()) {
                    collector.getStat(log, entry.getKey());
                }
            }
            Statistic statistic = collector.buildStatistic();
            Formatter formatter;
            String report = null;
            switch (format) {
                case "markdown" -> {
                    formatter = new MDFormatter();
                    report = formatter.format(statistic);
                    write(report);
                }
                case "json" -> {
                    formatter = new JsonFormatter();
                    report = formatter.format(statistic);
                    write(report);
                }
                case "adoc" -> {
                    formatter = new AdocFormatter();
                    report = formatter.format(statistic);
                    write(report);
                }
                default -> throw new IllegalArgumentException("Неподдерживаемый формат: " + format);
            }
        } catch (IOException e) {
            System.err.println("IO ошибка: " + e.getMessage());
            throw new RuntimeException(e);
        } catch (RuntimeException e) {
            System.err.println("Ошибка валидации: " + e.getMessage());
            throw e;
        } catch (Exception e) {
            System.err.println(e.getMessage());
            throw new RuntimeException(e);
        }
    }

    private void write(String report) {
        try (BufferedWriter writer = new BufferedWriter(Files.newBufferedWriter(output))) {
            writer.write(report);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
