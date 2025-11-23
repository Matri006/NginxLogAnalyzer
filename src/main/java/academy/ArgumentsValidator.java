package academy;

import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDateTime;

public class ArgumentsValidator {

    public static void validate(Arguments args) throws IOException {
        if (Files.exists(args.output())) {
            throw new IOException("Файл already exists " + args.output());
        }
        checkFormat(args.format());
        checkOutput(args.format(), String.valueOf(args.output()));
        checkDate(args.from(), args.to());
    }

    private static void checkFormat(String format) {
        if (format == null) throw new RuntimeException("формат не задан");
        if (!(format.equals("json") || format.equals("markdown") || format.equals("adoc")))
            throw new RuntimeException("Неподдерживаемый формат файла: " + format);
    }

    private static void checkOutput(String format, String filename) {
        switch (format) {
            case "json" -> {
                if (!filename.endsWith(".json")) throw new RuntimeException("файл должен иметь расширение .json");
            }
            case "markdown" -> {
                if (!filename.endsWith(".md")) throw new RuntimeException("файл должен иметь расширение .md");
            }
            case "adoc" -> {
                if (!filename.endsWith(".adoc")) throw new RuntimeException("файл должен иметь расширение .adoc");
            }
        }
    }

    private static void checkDate(LocalDateTime from, LocalDateTime to) {
        // if (from == null || to == null) throw new RuntimeException("дата должна быть задана");
        if (from != null && to != null && (from.isAfter(to) || to.isBefore(from)))
            throw new RuntimeException("даты заданы неверно");
    }
}
