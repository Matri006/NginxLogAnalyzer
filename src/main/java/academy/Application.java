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
import picocli.CommandLine.ParameterException;

@Command(name = "NGINX log analyzer", version = "1.0", mixinStandardHelpOptions = true)
public class Application implements Runnable {
    @Option(
            names = {"--path", "-p"},
            required = true,
            description = "")
    private List<String> paths;

    @Option(
            names = {"--format", "-f"},
            required = true,
            description = "")
    private String format;

    @Option(
            names = {"--output", "-o"},
            required = true,
            description = "")
    private Path output;

    @Option(
            names = {"--from"},
            required = false,
            description = "")
    private LocalDateTime from;

    @Option(
            names = {"--to"},
            required = false,
            description = "")
    private LocalDateTime to;

    private final FileResolver resolver = new FileResolver();
    private final NginxLogParser nginxLogParser = new NginxLogParser();
    private final StatisticsCollector collector = new StatisticsCollector();

    public static void main(String[] args) {
        int exitCode = new CommandLine(new Application()).execute(args);
        System.exit(exitCode);
    }

    @Override
    public void run() {
        Arguments arguments = new Arguments(paths, format, output, from, to);
        try {
            ArgumentsValidator.validate(arguments);
        } catch (IOException | RuntimeException e) {
            throw new ParameterException(new CommandLine(this), e.getMessage());
        }
        collector.setFrom(from == null ? null : from.toLocalDate());
        collector.setTo(to == null ? null : to.toLocalDate());
        Map<String, List<String>> resolve = null;
        try {
            resolve = resolver.resolveMany(paths);
        } catch (IOException e) {
            throw new ParameterException(new CommandLine(this), e.getMessage());
        }
        Map<String, List<LogEntry>> logs = new HashMap<>();
        LogFilter filter = new LogFilter(from, to);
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
                if (filter.check(log)) {
                    collector.getStat(log, entry.getKey());
                }
            }
        }
        Statistic statistic = collector.buildStatistic();
        Formatter formatter;
        switch (format) {
            case "markdown" -> formatter = new MDFormatter();
            case "json" -> formatter = new JsonFormatter();
            case "adoc" -> formatter = new AdocFormatter();
            default -> throw new ParameterException(new CommandLine(this), "Неподдерживаемый формат: " + format);
        }
        String report = formatter.format(statistic);
        try (BufferedWriter writer = new BufferedWriter(Files.newBufferedWriter(output))) {
            writer.write(report);
        } catch (IOException e) {
            throw new ParameterException(new CommandLine(this), e.getMessage());
        }
    }
}
