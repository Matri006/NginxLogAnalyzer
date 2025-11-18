package academy;

import picocli.CommandLine;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@CommandLine.Command(name = "log-analyzer", mixinStandardHelpOptions = true)
public class Arguments {
    @CommandLine.Option(names = {"--path", "-p"}, required = true, description = "")
    private List<String> paths;
    @CommandLine.Option(names ={"--format", "-f"}, required = true, description = "")
    private String format;
    @CommandLine.Option(names ={"--output", "-o"}, required = true, description = "")
    private Path output;
    @CommandLine.Option(names ={"--from"}, required = true, description = "")
    private LocalDateTime from;
    @CommandLine.Option(names ={"--to"}, required = true, description = "")
    private LocalDateTime to;
    public LocalDateTime from() {
        return from;
    }
    public List<String> getPaths() {
        return paths;
    }

    public String getFormat() {
        return format;
    }
    public Path getOutput() {
        return output;
    }
    public LocalDateTime getFrom() {
        return from;
    }
    public LocalDateTime getTo() {
        return to;
    }
    private LocalDateTime parseDate(String value) {
        if (value == null) return null;
        try {
            return LocalDateTime.parse(value);
        } catch (Exception e1) {
            try {
                return LocalDate.parse(value).atStartOfDay();
            } catch (Exception e2) {
                throw new IllegalArgumentException("Дата не  соответствует ISO8601: " + value);
            }
        }
    }

}
