package academy;

import java.time.format.DateTimeFormatter;
import java.util.Map;

public class MDFormatter implements Formatter {

    @Override
    public String format(Statistic s) {
        StringBuilder sb = new StringBuilder();
        sb.append("#### Общая информация\n\n");
        sb.append("|        Метрика        |     Значение |\n");
        sb.append("|:---------------------:|-------------:|\n");
        String files =
                String.join(", ", s.files().stream().map(f -> "`" + f + "`").toList());
        sb.append("|       Файл(-ы)        | ").append(files).append(" |\n");
        DateTimeFormatter df = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        sb.append("|    Начальная дата     | ")
                .append(s.from() != null ? s.from().format(df) : "-")
                .append(" |\n");
        sb.append("|     Конечная дата     | ")
                .append(s.to() != null ? s.to().format(df) : "-")
                .append(" |\n");
        sb.append("|  Количество запросов  | ")
                .append(formatNum(s.totalRequestCount()))
                .append(" |\n");
        sb.append("| Средний размер ответа | ")
                .append(formatBytes(s.responseSizeInBytes().average()))
                .append(" |\n");
        sb.append("|  95p размера ответа   | ")
                .append(formatBytes(s.responseSizeInBytes().p95()))
                .append(" |\n");
        sb.append("\n");
        sb.append("#### Запрашиваемые ресурсы\n\n");
        sb.append("|     Ресурс      | Количество |\n");
        sb.append("|:---------------:|-----------:|\n");
        s.resources().entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(10)
                .forEach(e -> sb.append("| ")
                        .append(e.getKey())
                        .append(" | ")
                        .append(formatNum(e.getValue()))
                        .append(" |\n"));
        sb.append("\n");
        sb.append("#### Коды ответа\n\n");
        sb.append("| Код |          Имя          | Количество |\n");
        sb.append("|:---:|:---------------------:|-----------:|\n");
        s.responseCodes().entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(e -> sb.append("| ")
                .append(e.getKey())
                .append(" | ")
                .append(HttpUtils.getName(e.getKey()))
                .append(" | ")
                .append(formatNum(e.getValue()))
                .append(" |\n"));

        return sb.toString();
    }

    private String formatNum(long n) {
        return String.format("%,d", n).replace(",", "_");
    }

    private String formatBytes(double d) {
        return formatNum(Math.round(d)) + "b";
    }
}
