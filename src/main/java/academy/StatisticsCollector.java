package academy;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class StatisticsCollector {
    private final Set<String> files = new HashSet<>();
    private long totalRequests = 0;
    private final List<Long> responseSizes = new ArrayList<>();
    private final Map<String, Long> resources = new HashMap<>();
    private final Map<Integer, Long> responseCodes = new HashMap<>();
    private final Map<String, Long> requestsPerDate = new HashMap<>();
    private final Set<String> uniqueProtocols = new HashSet<>();

    private LocalDate from = null;
    private LocalDate to = null;

    public void getStat(LogEntry log, String source) {
        LocalDate entryDate = log.time().toLocalDate();
        if (from != null && entryDate.isBefore(from)) return;
        if (to != null && entryDate.isAfter(to)) return;
        Path sourcePath = Path.of(source);
        Path fileNamePath = sourcePath.getFileName();
        String fileName = (fileNamePath != null) ? fileNamePath.toString() : source;
        files.add(fileName);
        totalRequests++;
        responseSizes.add(log.bytes());
        resources.merge(log.resource(), 1L, Long::sum);
        responseCodes.merge(log.status(), 1L, Long::sum);
        LocalDate date = log.time().toLocalDate();
        requestsPerDate.merge(date.toString(), 1L, Long::sum);
        uniqueProtocols.add(log.protocol());
    }

    public Statistic buildStatistic() {
        double avg = round2(
                responseSizes.stream().mapToDouble(Long::doubleValue).average().orElse(0.0));
        double max = responseSizes.stream().mapToLong(v -> v).max().orElse(0);
        double p95 = round2(percentile95(responseSizes));
        double total = totalRequests;
        List<RequestPerDate> dateStats = requestsPerDate.entrySet().stream()
                .map(e -> new RequestPerDate(
                        e.getKey(),
                        LocalDate.parse(e.getKey())
                                .getDayOfWeek()
                                .getDisplayName(java.time.format.TextStyle.FULL, java.util.Locale.ENGLISH),
                        e.getValue(),
                        round2(e.getValue() * 100.0 / total)))
                .sorted(Comparator.comparing(RequestPerDate::date))
                .toList();
        return new Statistic(
                files.stream().sorted().toList(),
                totalRequests,
                new ResponseSizeStats(avg, max, p95),
                Map.copyOf(resources),
                Map.copyOf(responseCodes),
                dateStats,
                uniqueProtocols.stream().sorted().toList(),
                from,
                to);
    }

    private double percentile95(List<Long> responseSizes) {
        if (responseSizes.isEmpty()) return 0;
        List<Long> copy = new ArrayList<>(responseSizes);
        Collections.sort(copy);
        int n = copy.size();
        double index = 0.95 * (n - 1);
        int lowerIndex = (int) Math.floor(index);
        int upperIndex = (int) Math.ceil(index);
        if (lowerIndex == upperIndex) {
            return copy.get(lowerIndex);
        } else {
            double lowerValue = copy.get(lowerIndex);
            double upperValue = copy.get(upperIndex);
            double fraction = index - lowerIndex;
            return lowerValue + fraction * (upperValue - lowerValue);
        }
    }

    public void setFrom(LocalDate from) {
        this.from = from;
    }

    public void setTo(LocalDate to) {
        this.to = to;
    }

    private static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
