package academy;

import picocli.CommandLine;
import java.time.LocalDateTime;

public class ArgumentsParser {
    private static final Arguments arguments = new Arguments();
    private static final CommandLine cmd = new CommandLine(arguments);
    public Arguments parse(String[] args){
        try {
            cmd.parseArgs(args);
            validate(arguments);
            return arguments;
        } catch (RuntimeException e){
            throw new RuntimeException("Ошибка парсинга аргументов командной строки: " + e.getMessage());
        }
    }
    private static void validate(Arguments a){
        String f = a.getFormat().toLowerCase();
        if (!(f.equals("json") || f.equals("markdown") || f.equals("adoc"))) {
            throw new IllegalArgumentException("Unsupported format: " + a.getFormat());
        }
        String name = a.getOutput().getFileName().toString().toLowerCase();
        switch (f) {
            case "json" -> {
                if (!name.endsWith(".json")) throw new IllegalArgumentException("Файл должен иметь расширение .json");
            }
            case "markdown" -> {
                if (!name.endsWith(".md")) throw new IllegalArgumentException("Файл должен иметь расширение .md");
            }
            case "ados" -> {
                if (!name.endsWith(".ad")) throw new IllegalArgumentException("Файл должен иметь расширение .ad");
            }
        }
        LocalDateTime from = a.getFrom();
        LocalDateTime to = a.getTo();
        if(from != null && to != null && !from.isBefore(to)){
            throw new IllegalArgumentException("Дата from должна быть раньше даты to");
        }
    }
}
