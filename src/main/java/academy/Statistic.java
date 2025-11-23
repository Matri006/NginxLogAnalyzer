package academy;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public record Statistic(
        List<String> files,
        Long totalRequestCount,
        ResponseSizeStats responseSizeInBytes,
        Map<String, Long> resources,
        Map<Integer, Long> responseCodes,
        List<RequestPerDate> requestPerDate,
        List<String> protocols,
        LocalDate from,
        LocalDate to) {}
