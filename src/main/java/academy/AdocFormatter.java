package academy;

import java.time.format.DateTimeFormatter;
import java.util.Map;

public class AdocFormatter implements Formatter {
    @Override
    public String format(Statistic statistic) {
        StringBuilder sb = new StringBuilder();
        sb.append("==== Общая информация\n\n");
        sb.append("|===\n");
        sb.append("| Метрика | Значение\n");
        String files = String.join(
                ", ", statistic.files().stream().map(f -> "`" + f + "`").toList());
        sb.append("| Файл(-ы) | ").append(files).append("\n");
        DateTimeFormatter df = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        sb.append("| Начальная дата | ")
                .append(statistic.from() != null ? statistic.from().format(df) : "-")
                .append("\n");
        sb.append("| Конечная дата | ")
                .append(statistic.to() != null ? statistic.to().format(df) : "-")
                .append("\n");
        sb.append("| Количество запросов | ")
                .append(formatNum(statistic.totalRequestCount()))
                .append("\n");
        sb.append("| Средний размер ответа | ")
                .append(formatBytes(statistic.responseSizeInBytes().average()))
                .append("\n");
        sb.append("| 95p размера ответа | ")
                .append(formatBytes(statistic.responseSizeInBytes().p95()))
                .append("\n");
        sb.append("|===\n\n");
        sb.append("==== Запрашиваемые ресурсы\n\n");
        sb.append("|===\n");
        sb.append("| Ресурс | Количество\n");
        statistic.resources().entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(10)
                .forEach(e -> sb.append("| ")
                        .append(e.getKey())
                        .append(" | ")
                        .append(formatNum(e.getValue()))
                        .append("\n"));
        sb.append("|===\n\n");
        sb.append("==== Коды ответа\n\n");
        sb.append("|===\n");
        sb.append("| Код | Имя | Количество\n");
        statistic.responseCodes().entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(e -> sb.append("| ")
                        .append(e.getKey())
                        .append(" | ")
                        .append(HttpUtils.getName(e.getKey()))
                        .append(" | ")
                        .append(formatNum(e.getValue()))
                        .append("\n"));
        sb.append("|===\n");
        return sb.toString();
    }

    private String formatNum(long n) {
        return String.format("%,d", n).replace(",", "_");
    }

    private String formatBytes(double d) {
        return formatNum(Math.round(d)) + "b";
    }
}
