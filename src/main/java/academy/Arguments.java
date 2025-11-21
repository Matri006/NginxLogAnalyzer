package academy;

import picocli.CommandLine;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;


public record Arguments (
    List<String> paths,
    String format,
    Path output,
    LocalDateTime from,
    LocalDateTime to
    )
{}
