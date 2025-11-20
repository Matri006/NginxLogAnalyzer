package academy;

import picocli.CommandLine;
import picocli.CommandLine.Command;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Command(name = "Application Example", version = "Example 1.0", mixinStandardHelpOptions = true)
public class Application implements Runnable {

    public static void main(String[] args) throws IOException {
        ArgumentsParser parser = new ArgumentsParser();
        FileResolver resolver = new FileResolver();
        NginxLogParser nginxLogParser = new NginxLogParser();
        StatisticsCollector collector = new StatisticsCollector();
        Arguments arguments;
        try{
            arguments = parser.parse(args);

        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
        Map<String, List<String>> resolve = resolver.resolveMany(arguments.getPaths());
        System.out.println(resolve);
        Map<String, List<LogEntry>> logs = new HashMap<>();
        for(Map.Entry<String, List<String>> entry: resolve.entrySet()){
            String source = entry.getKey();
            List<LogEntry> sourceLogs = new ArrayList<>();
            for(String line: entry.getValue()){
                System.out.println("Попытка парсинга: [" + line + "]");
                Optional<LogEntry> parsed = nginxLogParser.parse(line);
                System.out.println("Результат parse(): " + parsed);
                parsed.ifPresent(sourceLogs::add);
            }
            logs.put(source, sourceLogs);
            System.out.println(sourceLogs);
        }
        for(Map.Entry<String, List<LogEntry>> entry: logs.entrySet()){
            for(LogEntry log: entry.getValue()) {
                collector.getStat(log, entry.getKey());

            }
        }
        Statistic statistic = collector.buildStatistic();
        System.out.println(new MDFormatter().format(statistic));
        System.out.println(new JsonFormatter().format(statistic));
        int exitCode = new CommandLine(new Application()).execute(args);
        System.exit(exitCode);

    }

    @Override
    public void run() {
        // реализуйте логику по парсингу лог-файлов :)
    }
}
