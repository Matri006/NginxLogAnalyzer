package academy;

import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.util.List;
import picocli.CommandLine;

public class ArgumentsValidator {

    public static void validate(Arguments args) throws IOException {
        if (Files.exists(args.output())) {
            throw new CommandLine.ParameterException(
                    new CommandLine(new Application()), "Файл already exists " + args.output());
        }
        checkFormat(args.format());
        checkOutput(args.format(), String.valueOf(args.output()));
        checkDate(args.from(), args.to());
        checkInputFile(args.paths());
    }

    private static void checkFormat(String format) {
        if (format == null)
            throw new CommandLine.ParameterException(new CommandLine(new Application()), "формат не задан");
        if (!(format.equals("json") || format.equals("markdown") || format.equals("adoc")))
            throw new CommandLine.ParameterException(
                    new CommandLine(new Application()), "Неподдерживаемый формат файла: " + format);
    }

    private static void checkOutput(String format, String filename) {
        if (!(filename.endsWith(".json") || filename.endsWith(".md") || filename.endsWith(".adoc")))
            throw new CommandLine.ParameterException(
                    new CommandLine(new Application()), "файл доллжен иметь расширение .json or .md or .adoc");
        switch (format) {
            case "json" -> {
                if (!filename.endsWith(".json"))
                    throw new CommandLine.ParameterException(
                            new CommandLine(new Application()), "файл должен иметь расширение .json");
            }
            case "markdown" -> {
                if (!filename.endsWith(".md"))
                    throw new CommandLine.ParameterException(
                            new CommandLine(new Application()), "файл должен иметь расширение .md");
            }
            case "adoc" -> {
                if (!filename.endsWith(".adoc"))
                    throw new CommandLine.ParameterException(
                            new CommandLine(new Application()), "файл должен иметь расширение .adoc");
            }
        }
    }

    private static void checkDate(LocalDateTime from, LocalDateTime to) {
        if (from != null && to != null && (from.isAfter(to) || to.isBefore(from)))
            throw new CommandLine.ParameterException(new CommandLine(new Application()), "даты заданы неверно");
    }

    private static void checkInputFile(List<String> filenames) {
        for (String filename : filenames) {
            if (!(filename.endsWith(".log") || filename.endsWith(".txt")))
                throw new CommandLine.ParameterException(
                        new CommandLine(new Application()), "неподдерживаемый формат файла логов");
        }
    }
}
