package academy.acceptance;

import academy.Application;
import org.junit.jupiter.api.Test;
import picocli.CommandLine;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;


public class ArgumentValidatorTest {
    @Test
    public void validateArgs(){
        String[] args = {
            "--path", "logs.log",
            "--format", "markdown",
            "--output", "report.md",
            "--from", "2025-03-01T00:00",
            "--to", "2025-03-02T00:00"
        };
        Application app = new Application();
        CommandLine cmd = new CommandLine(app);
        cmd.parseArgs(args);
    }
}
