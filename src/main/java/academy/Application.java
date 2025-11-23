package academy;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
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
            required = true,
            description = "")
    private static LocalDateTime from;

    @Option(
            names = {"--to"},
            required = true,
            description = "")
    private static LocalDateTime to;

    private static final FileResolver resolver = new FileResolver();
    private static final NginxLogParser nginxLogParser = new NginxLogParser();
    private static final StatisticsCollector collector = new StatisticsCollector();

    public static void main(String[] args) {
        int exitCode = new CommandLine(new Application()).execute(args);
        System.exit(exitCode);
    }

    @Override
    public void run() {
        Arguments arguments = new Arguments(paths, format, output, from, to);
        try {
            ArgumentsValidator.validate(arguments);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        LogFilter filter = new LogFilter(from, to);
        Map<String, List<String>> resolve = null;
        try {
            resolve = resolver.resolveMany(paths);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        System.out.println(resolve);
        Map<String, List<LogEntry>> logs = new HashMap<>();
        for (Map.Entry<String, List<String>> entry : resolve.entrySet()) {
            String source = entry.getKey();
            List<LogEntry> sourceLogs = new ArrayList<>();
            for (String line : entry.getValue()) {
                Optional<LogEntry> parsed = nginxLogParser.parse(line);
                if (parsed.isPresent()) {
                    LogEntry log = parsed.get();
                    if (filter.check(log)) sourceLogs.add(log);
                }
            }
            logs.put(source, sourceLogs);
            System.out.println(sourceLogs);
        }
        for (Map.Entry<String, List<LogEntry>> entry : logs.entrySet()) {
            for (LogEntry log : entry.getValue()) {
                collector.getStat(log, entry.getKey());
            }
        }
        Statistic statistic = collector.buildStatistic();
        switch (format) {
            case "markdown" -> {
                Formatter formatter = new MDFormatter();
                String report = formatter.format(statistic);
                try (BufferedWriter writer = new BufferedWriter(new FileWriter(output.toFile()))) {
                    writer.write(report);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
            case "json" -> {
                Formatter formatter = new JsonFormatter();
                String report = formatter.format(statistic);
                try (BufferedWriter writer = new BufferedWriter(new FileWriter(output.toFile()))) {
                    writer.write(report);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
            case "adoc" -> {
                Formatter formatter = new AdocFormatter();
                String report = formatter.format(statistic);
                try (BufferedWriter writer = new BufferedWriter(new FileWriter(output.toFile()))) {
                    writer.write(report);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
        }
    }
}
