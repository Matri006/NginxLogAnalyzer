package academy;

public record RequestPerDate(
    String date,
    String weekday,
    long totalRequestsCount,
    double totalRequestsPercentage
) {
}
